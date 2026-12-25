package edu.university.dlms.domain.entity;

import edu.university.dlms.domain.enums.BookCondition;
import edu.university.dlms.domain.enums.CopyStatus;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "book_copy")
public class BookCopy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(name = "accession_no", nullable = false, unique = true, length = 50)
    private String accessionNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CopyStatus status = CopyStatus.AVAILABLE;

    @Enumerated(EnumType.STRING)
    @Column(name = "book_condition", nullable = false, length = 30)
    private BookCondition bookCondition = BookCondition.GOOD;

    @Column(name = "acquired_on", nullable = false)
    private LocalDate acquiredOn = LocalDate.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public String getAccessionNo() { return accessionNo; }
    public void setAccessionNo(String accessionNo) { this.accessionNo = accessionNo; }
    public CopyStatus getStatus() { return status; }
    public void setStatus(CopyStatus status) { this.status = status; }
    public BookCondition getBookCondition() { return bookCondition; }
    public void setBookCondition(BookCondition bookCondition) { this.bookCondition = bookCondition; }
    public LocalDate getAcquiredOn() { return acquiredOn; }
    public void setAcquiredOn(LocalDate acquiredOn) { this.acquiredOn = acquiredOn; }
}
