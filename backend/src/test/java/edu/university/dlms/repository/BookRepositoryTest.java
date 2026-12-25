package edu.university.dlms.repository;

import edu.university.dlms.domain.entity.Book;
import edu.university.dlms.domain.enums.CopyStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Test
    void searchBooksByKeywordAndCategoryReturnsSeededResults() {
        Page<Book> results = bookRepository.searchBooks("Operating", 1L, null, false, PageRequest.of(0, 10));
        assertThat(results.getTotalElements()).isGreaterThanOrEqualTo(1);
        assertThat(results.getContent().get(0).getTitle()).contains("Operating System Concepts");
    }

    @Test
    void countAvailableCopiesReturnsAccurateCount() {
        long available = bookCopyRepository.countByBookIdAndStatus(1L, CopyStatus.AVAILABLE);
        assertThat(available).isEqualTo(3L);
        assertThat(bookCopyRepository.existsByAccessionNoIgnoreCase("ACC-001001")).isTrue();
    }
}
