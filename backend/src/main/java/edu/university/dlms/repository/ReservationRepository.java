package edu.university.dlms.repository;

import edu.university.dlms.domain.entity.Reservation;
import edu.university.dlms.domain.enums.ReservationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByBookIdAndStatusIn(Long bookId, List<ReservationStatus> statuses);

    boolean existsByMemberIdAndBookIdAndStatusIn(Long memberId, Long bookId, List<ReservationStatus> statuses);

    Optional<Reservation> findFirstByBookIdAndStatusOrderByReservedAtAsc(Long bookId, ReservationStatus status);

    Optional<Reservation> findFirstByMemberIdAndBookIdAndStatusOrderByReservedAtAsc(Long memberId, Long bookId, ReservationStatus status);

    @EntityGraph(attributePaths = {"book", "member"})
    List<Reservation> findByMemberIdOrderByReservedAtDesc(Long memberId);

    @EntityGraph(attributePaths = {"book", "member"})
    List<Reservation> findByStatusInOrderByReservedAtAsc(List<ReservationStatus> statuses);

    long countByStatusIn(List<ReservationStatus> statuses);
}
