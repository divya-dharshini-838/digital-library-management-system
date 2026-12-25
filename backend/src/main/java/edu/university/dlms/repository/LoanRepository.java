package edu.university.dlms.repository;

import edu.university.dlms.domain.entity.Loan;
import edu.university.dlms.domain.enums.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    long countByMemberIdAndStatus(Long memberId, LoanStatus status);
    long countByStatus(LoanStatus status);

    @EntityGraph(attributePaths = {"member", "copy", "copy.book", "fine"})
    Optional<Loan> findByCopyAccessionNoIgnoreCaseAndStatus(String accessionNo, LoanStatus status);

    @EntityGraph(attributePaths = {"member", "copy", "copy.book", "fine"})
    List<Loan> findByMemberIdOrderByIssueDateDescIdDesc(Long memberId);

    @EntityGraph(attributePaths = {"member", "copy", "copy.book", "fine"})
    List<Loan> findByMemberIdAndStatusOrderByDueDateAsc(Long memberId, LoanStatus status);

    @EntityGraph(attributePaths = {"member", "copy", "copy.book", "fine"})
    @Query("SELECT l FROM Loan l WHERE l.status = edu.university.dlms.domain.enums.LoanStatus.ACTIVE ORDER BY l.dueDate ASC")
    Page<Loan> findActiveLoans(Pageable pageable);

    @EntityGraph(attributePaths = {"member", "copy", "copy.book", "fine"})
    @Query("SELECT l FROM Loan l WHERE l.status = edu.university.dlms.domain.enums.LoanStatus.ACTIVE AND l.dueDate < :today ORDER BY l.dueDate ASC")
    Page<Loan> findOverdueLoans(@Param("today") LocalDate today, Pageable pageable);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.status = edu.university.dlms.domain.enums.LoanStatus.ACTIVE AND l.dueDate < :today")
    long countOverdueLoans(@Param("today") LocalDate today);

    @Query("SELECT l.copy.book.id, l.copy.book.title, l.copy.book.isbn, COUNT(l) as borrowCount " +
           "FROM Loan l WHERE l.issueDate BETWEEN :fromDate AND :toDate " +
           "GROUP BY l.copy.book.id, l.copy.book.title, l.copy.book.isbn " +
           "ORDER BY borrowCount DESC")
    List<Object[]> findMostBorrowedBooks(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate, Pageable pageable);

    @EntityGraph(attributePaths = {"member", "copy", "copy.book", "fine"})
    Page<Loan> findAllByOrderByIssueDateDescIdDesc(Pageable pageable);
}
