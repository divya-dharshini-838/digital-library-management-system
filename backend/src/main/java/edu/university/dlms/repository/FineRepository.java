package edu.university.dlms.repository;

import edu.university.dlms.domain.entity.Fine;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface FineRepository extends JpaRepository<Fine, Long> {

    @EntityGraph(attributePaths = {"loan", "loan.member", "loan.copy", "loan.copy.book"})
    List<Fine> findByLoanMemberIdOrderByIdDesc(Long memberId);

    @EntityGraph(attributePaths = {"loan", "loan.member", "loan.copy", "loan.copy.book"})
    List<Fine> findByPaidFalseOrderByIdDesc();

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.loan.member.id = :memberId AND f.paid = false")
    BigDecimal sumUnpaidFinesByMemberId(@Param("memberId") Long memberId);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.paid = false")
    BigDecimal sumAllUnpaidFines();

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.paid = true")
    BigDecimal sumAllCollectedFines();

    long countByLoanMemberIdAndPaidFalse(Long memberId);
}
