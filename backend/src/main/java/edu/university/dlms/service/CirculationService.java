package edu.university.dlms.service;

import edu.university.dlms.domain.entity.*;
import edu.university.dlms.domain.enums.*;
import edu.university.dlms.dto.CirculationDtos.*;
import edu.university.dlms.exception.ApiException;
import edu.university.dlms.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CirculationService {

    private static final BigDecimal MAX_ALLOWED_UNPAID_FINES = new BigDecimal("100.00");

    private final LoanRepository loanRepository;
    private final BookCopyRepository bookCopyRepository;
    private final MemberRepository memberRepository;
    private final LoanPolicyRepository loanPolicyRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final FineCalculator fineCalculator;
    private final BigDecimal lostReplacementCharge;
    private final int reservationHoldDays;

    public CirculationService(LoanRepository loanRepository,
                              BookCopyRepository bookCopyRepository,
                              MemberRepository memberRepository,
                              LoanPolicyRepository loanPolicyRepository,
                              FineRepository fineRepository,
                              ReservationRepository reservationRepository,
                              FineCalculator fineCalculator,
                              @Value("${app.library.lost-replacement-charge:500.00}") BigDecimal lostReplacementCharge,
                              @Value("${app.library.reservation-hold-days:2}") int reservationHoldDays) {
        this.loanRepository = loanRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.memberRepository = memberRepository;
        this.loanPolicyRepository = loanPolicyRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.fineCalculator = fineCalculator;
        this.lostReplacementCharge = lostReplacementCharge;
        this.reservationHoldDays = reservationHoldDays;
    }

    @Transactional
    public LoanDto issueCopy(IssueRequest request) {
        Member member = memberRepository.findByCollegeIdIgnoreCase(request.collegeId().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Member not found: " + request.collegeId()));
        if (!member.isActive()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Member account is inactive or pending approval");
        }

        BookCopy copy = bookCopyRepository.findByAccessionNoIgnoreCase(request.accessionNo().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Book copy not found: " + request.accessionNo()));

        LoanPolicy policy = loanPolicyRepository.findById(member.getMemberType())
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Loan policy not configured"));

        long activeCount = loanRepository.countByMemberIdAndStatus(member.getId(), LoanStatus.ACTIVE);
        if (activeCount >= policy.getMaxBooks()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Loan limit of " + policy.getMaxBooks() + " reached");
        }

        BigDecimal unpaidFines = fineRepository.sumUnpaidFinesByMemberId(member.getId());
        if (unpaidFines.compareTo(MAX_ALLOWED_UNPAID_FINES) > 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Member has unpaid fines exceeding Rs 100");
        }

        if (copy.getStatus() == CopyStatus.RESERVED) {
            Optional<Reservation> heldForMember = reservationRepository
                    .findFirstByMemberIdAndBookIdAndStatusOrderByReservedAtAsc(
                            member.getId(), copy.getBook().getId(), ReservationStatus.HELD);
            if (heldForMember.isEmpty()) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Copy is reserved for another member");
            }
            Reservation res = heldForMember.get();
            res.setStatus(ReservationStatus.FULFILLED);
            reservationRepository.save(res);
        } else if (copy.getStatus() != CopyStatus.AVAILABLE) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Copy is not available (status: " + copy.getStatus() + ")");
        }

        LocalDate today = LocalDate.now();
        Loan loan = new Loan();
        loan.setMember(member);
        loan.setCopy(copy);
        loan.setIssueDate(today);
        loan.setDueDate(today.plusDays(policy.getLoanDays()));
        loan.setRenewCount(0);
        loan.setStatus(LoanStatus.ACTIVE);

        copy.setStatus(CopyStatus.ON_LOAN);
        bookCopyRepository.save(copy);

        return toLoanDto(loanRepository.save(loan));
    }

    @Transactional
    public LoanDto returnLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Loan not found"));
        return processReturn(loan);
    }

    @Transactional
    public LoanDto returnByAccessionNo(String accessionNo) {
        Loan loan = loanRepository.findByCopyAccessionNoIgnoreCaseAndStatus(accessionNo.trim(), LoanStatus.ACTIVE)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No active loan found for accession number: " + accessionNo));
        return processReturn(loan);
    }

    private LoanDto processReturn(Loan loan) {
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "Loan is already closed");
        }

        LocalDate today = LocalDate.now();
        loan.setReturnDate(today);
        loan.setStatus(LoanStatus.RETURNED);

        LoanPolicy policy = loanPolicyRepository.findById(loan.getMember().getMemberType())
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Loan policy not configured"));

        BigDecimal fineAmount = fineCalculator.calculateOverdueFine(loan.getDueDate(), today, policy.getFinePerDay());
        if (fineAmount.compareTo(BigDecimal.ZERO) > 0) {
            Fine fine = new Fine();
            fine.setLoan(loan);
            fine.setAmount(fineAmount);
            long days = fineCalculator.calculateDaysOverdue(loan.getDueDate(), today);
            fine.setReason("Overdue by " + days + " day" + (days == 1 ? "" : "s"));
            fine.setPaid(false);
            fineRepository.save(fine);
            loan.setFine(fine);
        }

        BookCopy copy = loan.getCopy();
        Optional<Reservation> nextWaiting = reservationRepository
                .findFirstByBookIdAndStatusOrderByReservedAtAsc(copy.getBook().getId(), ReservationStatus.WAITING);

        if (nextWaiting.isPresent()) {
            Reservation reservation = nextWaiting.get();
            reservation.setStatus(ReservationStatus.HELD);
            reservation.setHoldUntil(today.plusDays(reservationHoldDays));
            reservationRepository.save(reservation);
            copy.setStatus(CopyStatus.RESERVED);
        } else {
            copy.setStatus(CopyStatus.AVAILABLE);
        }

        bookCopyRepository.save(copy);
        return toLoanDto(loanRepository.save(loan));
    }

    @Transactional
    public LoanDto renewLoan(Long loanId, Long requesterMemberId, boolean isStaff) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Loan not found"));

        if (!isStaff && !loan.getMember().getId().equals(requesterMemberId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only renew your own loans");
        }
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "Only active loans can be renewed");
        }

        LoanPolicy policy = loanPolicyRepository.findById(loan.getMember().getMemberType())
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Loan policy not configured"));

        if (loan.getRenewCount() >= policy.getMaxRenewals()) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Maximum renewal limit of " + policy.getMaxRenewals() + " reached");
        }

        boolean hasReservation = reservationRepository.existsByBookIdAndStatusIn(
                loan.getCopy().getBook().getId(),
                List.of(ReservationStatus.WAITING, ReservationStatus.HELD));
        if (hasReservation) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Cannot renew: another member has reserved this title");
        }

        loan.setDueDate(loan.getDueDate().plusDays(policy.getLoanDays()));
        loan.setRenewCount(loan.getRenewCount() + 1);
        return toLoanDto(loanRepository.save(loan));
    }

    @Transactional
    public LoanDto markLost(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Loan not found"));
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "Only active loans can be marked lost");
        }

        loan.setStatus(LoanStatus.LOST);
        loan.setReturnDate(LocalDate.now());

        BookCopy copy = loan.getCopy();
        copy.setStatus(CopyStatus.LOST);
        copy.setBookCondition(BookCondition.LOST);
        bookCopyRepository.save(copy);

        Fine fine = new Fine();
        fine.setLoan(loan);
        fine.setAmount(lostReplacementCharge);
        fine.setReason("Lost book replacement charge");
        fine.setPaid(false);
        fineRepository.save(fine);
        loan.setFine(fine);

        return toLoanDto(loanRepository.save(loan));
    }

    @Transactional(readOnly = true)
    public List<LoanDto> getMemberLoans(Long memberId, LoanStatus status) {
        List<Loan> loans = (status != null)
                ? loanRepository.findByMemberIdAndStatusOrderByDueDateAsc(memberId, status)
                : loanRepository.findByMemberIdOrderByIssueDateDescIdDesc(memberId);
        return loans.stream().map(this::toLoanDto).toList();
    }

    @Transactional(readOnly = true)
    public Page<LoanDto> getActiveLoans(Pageable pageable) {
        return loanRepository.findActiveLoans(pageable).map(this::toLoanDto);
    }

    @Transactional(readOnly = true)
    public Page<LoanDto> getLoanHistory(Pageable pageable) {
        return loanRepository.findAllByOrderByIssueDateDescIdDesc(pageable).map(this::toLoanDto);
    }

    public LoanDto toLoanDto(Loan loan) {
        LocalDate refDate = loan.getReturnDate() != null ? loan.getReturnDate() : LocalDate.now();
        long daysOverdue = loan.getStatus() == LoanStatus.ACTIVE
                ? fineCalculator.calculateDaysOverdue(loan.getDueDate(), LocalDate.now())
                : fineCalculator.calculateDaysOverdue(loan.getDueDate(), refDate);
        boolean overdue = loan.getStatus() == LoanStatus.ACTIVE && LocalDate.now().isAfter(loan.getDueDate());

        FineDto fineDto = null;
        if (loan.getFine() != null) {
            Fine f = loan.getFine();
            fineDto = new FineDto(
                    f.getId(), loan.getId(), loan.getCopy().getAccessionNo(),
                    loan.getCopy().getBook().getTitle(), loan.getMember().getName(),
                    loan.getMember().getCollegeId(), f.getAmount(), f.getReason(),
                    f.isPaid(), f.getReceiptNo(), f.getPaidAt()
            );
        }

        return new LoanDto(
                loan.getId(),
                loan.getMember().getId(),
                loan.getMember().getCollegeId(),
                loan.getMember().getName(),
                loan.getMember().getMemberType(),
                loan.getCopy().getId(),
                loan.getCopy().getAccessionNo(),
                loan.getCopy().getBook().getId(),
                loan.getCopy().getBook().getTitle(),
                loan.getCopy().getBook().getIsbn(),
                loan.getIssueDate(),
                loan.getDueDate(),
                loan.getReturnDate(),
                loan.getRenewCount(),
                loan.getStatus(),
                overdue,
                daysOverdue,
                fineDto
        );
    }
}
