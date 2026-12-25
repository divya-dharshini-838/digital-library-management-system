package edu.university.dlms.repository;

import edu.university.dlms.domain.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);
    Optional<Book> findByIsbn(String isbn);

    @EntityGraph(attributePaths = {"authors", "categories", "copies"})
    Optional<Book> findWithDetailsById(Long id);

    @Query(value = """
        SELECT DISTINCT b FROM Book b
        LEFT JOIN b.authors a
        LEFT JOIN b.categories c
        WHERE (:q IS NULL OR :q = '' OR
               LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(b.isbn) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(a.name) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(b.publisher) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:categoryId IS NULL OR c.id = :categoryId)
          AND (:language IS NULL OR :language = '' OR LOWER(b.language) = LOWER(:language))
          AND (:availableOnly = false OR EXISTS (
               SELECT 1 FROM BookCopy bc WHERE bc.book = b AND bc.status = edu.university.dlms.domain.enums.CopyStatus.AVAILABLE
          ))
        """,
        countQuery = """
        SELECT COUNT(DISTINCT b.id) FROM Book b
        LEFT JOIN b.authors a
        LEFT JOIN b.categories c
        WHERE (:q IS NULL OR :q = '' OR
               LOWER(b.title) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(b.isbn) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(a.name) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(b.publisher) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:categoryId IS NULL OR c.id = :categoryId)
          AND (:language IS NULL OR :language = '' OR LOWER(b.language) = LOWER(:language))
          AND (:availableOnly = false OR EXISTS (
               SELECT 1 FROM BookCopy bc WHERE bc.book = b AND bc.status = edu.university.dlms.domain.enums.CopyStatus.AVAILABLE
          ))
        """)
    Page<Book> searchBooks(@Param("q") String q,
                           @Param("categoryId") Long categoryId,
                           @Param("language") String language,
                           @Param("availableOnly") boolean availableOnly,
                           Pageable pageable);

    @EntityGraph(attributePaths = {"authors", "categories", "copies"})
    List<Book> findTop12ByCreatedAtAfterOrderByCreatedAtDesc(Instant cutoff);

    @EntityGraph(attributePaths = {"authors", "categories", "copies"})
    List<Book> findByIdIn(List<Long> ids);

    @Query("SELECT DISTINCT b.language FROM Book b ORDER BY b.language ASC")
    List<String> findDistinctLanguages();
}
