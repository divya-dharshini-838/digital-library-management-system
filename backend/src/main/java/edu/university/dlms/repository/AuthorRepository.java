package edu.university.dlms.repository;

import edu.university.dlms.domain.entity.Author;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    List<Author> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
    Page<Author> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
