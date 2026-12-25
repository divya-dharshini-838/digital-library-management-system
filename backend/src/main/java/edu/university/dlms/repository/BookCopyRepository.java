package edu.university.dlms.repository;

import edu.university.dlms.domain.entity.BookCopy;
import edu.university.dlms.domain.enums.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    Optional<BookCopy> findByAccessionNoIgnoreCase(String accessionNo);
    boolean existsByAccessionNoIgnoreCase(String accessionNo);
    List<BookCopy> findByBookIdOrderByAccessionNoAsc(Long bookId);
    long countByBookId(Long bookId);
    long countByBookIdAndStatus(Long bookId, CopyStatus status);
    boolean existsByBookIdAndStatus(Long bookId, CopyStatus status);
    long countByStatus(CopyStatus status);

    @Query("SELECT bc.book.id, COUNT(bc), SUM(CASE WHEN bc.status = edu.university.dlms.domain.enums.CopyStatus.AVAILABLE THEN 1 ELSE 0 END) " +
           "FROM BookCopy bc WHERE bc.book.id IN :bookIds GROUP BY bc.book.id")
    List<Object[]> countTotalAndAvailableByBookIds(@Param("bookIds") List<Long> bookIds);
}
