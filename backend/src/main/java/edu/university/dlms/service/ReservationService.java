package edu.university.dlms.service;

import edu.university.dlms.domain.entity.Book;
import edu.university.dlms.domain.entity.Member;
import edu.university.dlms.domain.entity.Reservation;
import edu.university.dlms.domain.enums.CopyStatus;
import edu.university.dlms.domain.enums.ReservationStatus;
import edu.university.dlms.dto.CirculationDtos.ReservationDto;
import edu.university.dlms.exception.ApiException;
import edu.university.dlms.repository.BookCopyRepository;
import edu.university.dlms.repository.BookRepository;
import edu.university.dlms.repository.MemberRepository;
import edu.university.dlms.repository.ReservationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final MemberRepository memberRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              BookRepository bookRepository,
                              BookCopyRepository bookCopyRepository,
                              MemberRepository memberRepository) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public ReservationDto reserveBook(Long memberId, Long bookId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Member not found"));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Book not found"));

        long available = bookCopyRepository.countByBookIdAndStatus(bookId, CopyStatus.AVAILABLE);
        if (available > 0) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "Copies are currently available; please borrow directly from the circulation desk");
        }

        boolean alreadyReserved = reservationRepository.existsByMemberIdAndBookIdAndStatusIn(
                memberId, bookId, List.of(ReservationStatus.WAITING, ReservationStatus.HELD));
        if (alreadyReserved) {
            throw new ApiException(HttpStatus.CONFLICT, "You already have an active reservation for this title");
        }

        Reservation reservation = new Reservation();
        reservation.setMember(member);
        reservation.setBook(book);
        reservation.setStatus(ReservationStatus.WAITING);
        return toDto(reservationRepository.save(reservation));
    }

    @Transactional
    public void cancelReservation(Long reservationId, Long requesterMemberId, boolean isStaff) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Reservation not found"));

        if (!isStaff && !reservation.getMember().getId().equals(requesterMemberId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only cancel your own reservations");
        }
        if (reservation.getStatus() != ReservationStatus.WAITING && reservation.getStatus() != ReservationStatus.HELD) {
            throw new ApiException(HttpStatus.CONFLICT, "Reservation is already " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> getMemberReservations(Long memberId) {
        return reservationRepository.findByMemberIdOrderByReservedAtDesc(memberId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> getActiveQueue() {
        return reservationRepository.findByStatusInOrderByReservedAtAsc(
                List.of(ReservationStatus.HELD, ReservationStatus.WAITING))
                .stream().map(this::toDto).toList();
    }

    private ReservationDto toDto(Reservation r) {
        return new ReservationDto(
                r.getId(),
                r.getMember().getId(),
                r.getMember().getCollegeId(),
                r.getMember().getName(),
                r.getBook().getId(),
                r.getBook().getTitle(),
                r.getBook().getIsbn(),
                r.getReservedAt(),
                r.getStatus(),
                r.getHoldUntil()
        );
    }
}
