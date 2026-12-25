package edu.university.dlms.service;

import edu.university.dlms.domain.entity.Loan;
import edu.university.dlms.domain.entity.LoanPolicy;
import edu.university.dlms.domain.entity.Member;
import edu.university.dlms.domain.enums.CopyStatus;
import edu.university.dlms.domain.enums.LoanStatus;
import edu.university.dlms.domain.enums.MemberType;
import edu.university.dlms.domain.enums.ReservationStatus;
import edu.university.dlms.dto.CirculationDtos.*;
import edu.university.dlms.exception.ApiException;
import edu.university.dlms.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    private final FineRepository fineRepository;
    private final LoanPolicyRepository loanPolicyRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final CategoryRepository categoryRepository;
    private final ReservationRepository reservationRepository;
    private final FineCalculator fineCalculator;

    public ReportService(LoanRepository loanRepository,
                         MemberRepository memberRepository,
                         FineRepository fineRepository,
                         LoanPolicyRepository loanPolicyRepository,
                         BookRepository bookRepository,
                         BookCopyRepository bookCopyRepository,
                         CategoryRepository categoryRepository,
                         ReservationRepository reservationRepository,
                         FineCalculator fineCalculator) {
        this.loanRepository = loanRepository;
        this.memberRepository = memberRepository;
        this.fineRepository = fineRepository;
        this.loanPolicyRepository = loanPolicyRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.categoryRepository = categoryRepository;
        this.reservationRepository = reservationRepository;
        this.fineCalculator = fineCalculator;
    }

    @Transactional(readOnly = true)
    public Page<OverdueReportDto> getOverdueReport(Pageable pageable) {
        LocalDate today = LocalDate.now();
        Map<MemberType, BigDecimal> rateMap = loanPolicyRepository.findAll().stream()
                .collect(Collectors.toMap(LoanPolicy::getMemberType, LoanPolicy::getFinePerDay));

        return loanRepository.findOverdueLoans(today, pageable).map(loan -> {
            long days = fineCalculator.calculateDaysOverdue(loan.getDueDate(), today);
            BigDecimal rate = rateMap.getOrDefault(loan.getMember().getMemberType(), new BigDecimal("2.00"));
            BigDecimal estFine = fineCalculator.calculateOverdueFine(loan.getDueDate(), today, rate);
            return new OverdueReportDto(
                    loan.getId(),
                    loan.getMember().getCollegeId(),
                    loan.getMember().getName(),
                    loan.getMember().getDepartment(),
                    loan.getCopy().getBook().getTitle(),
                    loan.getCopy().getAccessionNo(),
                    loan.getDueDate(),
                    days,
                    estFine
            );
        });
    }

    @Transactional(readOnly = true)
    public NoDuesDto getNoDuesStatus(String collegeId) {
        Member member = memberRepository.findByCollegeIdIgnoreCase(collegeId.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Member not found: " + collegeId));
        long activeLoans = loanRepository.countByMemberIdAndStatus(member.getId(), LoanStatus.ACTIVE);
        long unpaidCount = fineRepository.countByLoanMemberIdAndPaidFalse(member.getId());
        BigDecimal unpaidTotal = fineRepository.sumUnpaidFinesByMemberId(member.getId());
        boolean cleared = activeLoans == 0 && unpaidCount == 0;

        return new NoDuesDto(
                member.getCollegeId(),
                member.getName(),
                member.getDepartment(),
                member.getMemberType(),
                activeLoans,
                unpaidCount,
                unpaidTotal,
                cleared,
                Instant.now()
        );
    }

    @Transactional(readOnly = true)
    public List<MostBorrowedDto> getMostBorrowedTitles(LocalDate from, LocalDate to, int limit) {
        LocalDate start = from != null ? from : LocalDate.now().minusMonths(6);
        LocalDate end = to != null ? to : LocalDate.now();
        return loanRepository.findMostBorrowedBooks(start, end, PageRequest.of(0, limit))
                .stream()
                .map(row -> new MostBorrowedDto(
                        (Long) row[0],
                        (String) row[1],
                        (String) row[2],
                        (Long) row[3]
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public DashboardAnalyticsDto getDashboardAnalytics() {
        long totalBooks = bookRepository.count();
        long totalCopies = bookCopyRepository.count();
        long availableCopies = bookCopyRepository.countByStatus(CopyStatus.AVAILABLE);
        long onLoanCopies = bookCopyRepository.countByStatus(CopyStatus.ON_LOAN);
        long reservedCopies = bookCopyRepository.countByStatus(CopyStatus.RESERVED);
        long activeLoans = loanRepository.countByStatus(LoanStatus.ACTIVE);
        long overdueLoans = loanRepository.countOverdueLoans(LocalDate.now());
        long activeReservations = reservationRepository.countByStatusIn(List.of(ReservationStatus.WAITING, ReservationStatus.HELD));
        long totalMembers = memberRepository.count();
        long pendingApprovals = memberRepository.countByActiveFalse();
        BigDecimal unpaidFinesTotal = fineRepository.sumAllUnpaidFines();
        BigDecimal collectedFinesTotal = fineRepository.sumAllCollectedFines();

        Map<String, Long> booksByCategory = new LinkedHashMap<>();
        categoryRepository.findAll().forEach(cat -> booksByCategory.put(cat.getName(), 0L));
        bookRepository.findAll().forEach(book ->
                book.getCategories().forEach(cat ->
                        booksByCategory.merge(cat.getName(), 1L, Long::sum)
                )
        );

        Map<String, Long> copiesByStatus = new LinkedHashMap<>();
        for (CopyStatus st : CopyStatus.values()) {
            copiesByStatus.put(st.name(), bookCopyRepository.countByStatus(st));
        }

        List<MostBorrowedDto> topBorrowed = getMostBorrowedTitles(LocalDate.now().minusYears(1), LocalDate.now(), 5);

        return new DashboardAnalyticsDto(
                totalBooks, totalCopies, availableCopies, onLoanCopies, reservedCopies,
                activeLoans, overdueLoans, activeReservations, totalMembers, pendingApprovals,
                unpaidFinesTotal, collectedFinesTotal, booksByCategory, copiesByStatus, topBorrowed
        );
    }
}
