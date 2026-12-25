package edu.university.dlms.service;

import edu.university.dlms.domain.entity.Author;
import edu.university.dlms.domain.entity.Book;
import edu.university.dlms.domain.entity.BookCopy;
import edu.university.dlms.domain.entity.Category;
import edu.university.dlms.domain.enums.BookCondition;
import edu.university.dlms.domain.enums.CopyStatus;
import edu.university.dlms.domain.enums.ReservationStatus;
import edu.university.dlms.dto.CatalogueDtos.*;
import edu.university.dlms.exception.ApiException;
import edu.university.dlms.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CatalogueService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final ReservationRepository reservationRepository;

    public CatalogueService(BookRepository bookRepository,
                            BookCopyRepository bookCopyRepository,
                            AuthorRepository authorRepository,
                            CategoryRepository categoryRepository,
                            ReservationRepository reservationRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public Page<BookSummaryDto> searchBooks(String q, Long categoryId, String language, boolean availableOnly, Pageable pageable) {
        Page<Book> page = bookRepository.searchBooks(q, categoryId, language, availableOnly, pageable);
        if (page.isEmpty()) {
            return Page.empty(pageable);
        }
        List<Long> ids = page.getContent().stream().map(Book::getId).toList();
        Map<Long, Book> detailedById = bookRepository.findByIdIn(ids).stream()
                .collect(Collectors.toMap(Book::getId, Function.identity()));

        List<BookSummaryDto> content = ids.stream()
                .map(detailedById::get)
                .filter(Objects::nonNull)
                .map(this::toSummaryDto)
                .toList();
        return new PageImpl<>(content, pageable, page.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<BookSummaryDto> getNewArrivals() {
        Instant cutoff = Instant.now().minus(30, ChronoUnit.DAYS);
        return bookRepository.findTop12ByCreatedAtAfterOrderByCreatedAtDesc(cutoff)
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    public List<String> getLanguages() {
        return bookRepository.findDistinctLanguages();
    }

    @Transactional(readOnly = true)
    public BookDetailDto getBookDetail(Long id) {
        Book book = bookRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Book not found"));
        List<BookCopyDto> copies = book.getCopies().stream()
                .sorted(Comparator.comparing(BookCopy::getAccessionNo))
                .map(this::toCopyDto)
                .toList();
        long total = copies.size();
        long available = copies.stream().filter(c -> c.status() == CopyStatus.AVAILABLE).count();
        long waiting = reservationRepository.findByStatusInOrderByReservedAtAsc(
                List.of(ReservationStatus.WAITING, ReservationStatus.HELD))
                .stream()
                .filter(r -> r.getBook().getId().equals(id))
                .count();

        return new BookDetailDto(
                book.getId(), book.getIsbn(), book.getTitle(), book.getEdition(),
                book.getPublisher(), book.getPublicationYear(), book.getLanguage(),
                book.getShelfLocation(), book.getCoverUrl(), book.getDescription(),
                book.getCreatedAt(),
                book.getAuthors().stream().sorted(Comparator.comparing(Author::getName)).map(a -> new AuthorDto(a.getId(), a.getName(), a.getBiography())).toList(),
                book.getCategories().stream().sorted(Comparator.comparing(Category::getName)).map(c -> new CategoryDto(c.getId(), c.getName(), c.getDescription())).toList(),
                copies, total, available, waiting
        );
    }

    @Transactional
    public BookDetailDto createBook(BookRequest request) {
        if (bookRepository.existsByIsbn(request.isbn().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "A book with this ISBN already exists");
        }
        Book book = new Book();
        applyBookRequest(book, request);
        Book saved = bookRepository.save(book);
        return getBookDetail(saved.getId());
    }

    @Transactional
    public BookDetailDto updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Book not found"));
        Optional<Book> existingIsbn = bookRepository.findByIsbn(request.isbn().trim());
        if (existingIsbn.isPresent() && !existingIsbn.get().getId().equals(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Another book already uses this ISBN");
        }
        applyBookRequest(book, request);
        bookRepository.save(book);
        return getBookDetail(id);
    }

    @Transactional
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Book not found"));
        if (bookCopyRepository.existsByBookIdAndStatus(id, CopyStatus.ON_LOAN)) {
            throw new ApiException(HttpStatus.CONFLICT, "Title has copies on loan");
        }
        bookRepository.delete(book);
    }

    @Transactional
    public BookCopyDto addCopy(Long bookId, AddCopyRequest request) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Book not found"));
        String accNo = request.accessionNo().trim().toUpperCase();
        if (bookCopyRepository.existsByAccessionNoIgnoreCase(accNo)) {
            throw new ApiException(HttpStatus.CONFLICT, "Accession number already exists: " + accNo);
        }
        BookCopy copy = new BookCopy();
        copy.setBook(book);
        copy.setAccessionNo(accNo);
        copy.setBookCondition(request.bookCondition() != null ? request.bookCondition() : BookCondition.GOOD);
        copy.setStatus(copy.getBookCondition() == BookCondition.DAMAGED ? CopyStatus.DAMAGED : CopyStatus.AVAILABLE);
        copy.setAcquiredOn(request.acquiredOn() != null ? request.acquiredOn() : LocalDate.now());
        return toCopyDto(bookCopyRepository.save(copy));
    }

    @Transactional
    public BookCopyDto updateCopy(String accessionNo, UpdateCopyRequest request) {
        BookCopy copy = bookCopyRepository.findByAccessionNoIgnoreCase(accessionNo.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Copy not found: " + accessionNo));
        if (request.bookCondition() != null) {
            copy.setBookCondition(request.bookCondition());
        }
        if (request.status() != null) {
            if (copy.getStatus() == CopyStatus.ON_LOAN && request.status() == CopyStatus.AVAILABLE) {
                throw new ApiException(HttpStatus.CONFLICT, "Use the circulation return endpoint to return an active loan");
            }
            copy.setStatus(request.status());
        }
        return toCopyDto(bookCopyRepository.save(copy));
    }

    // Authors CRUD
    public List<AuthorDto> listAuthors(String name) {
        List<Author> authors = (name == null || name.isBlank())
                ? authorRepository.findByNameContainingIgnoreCaseOrderByNameAsc("")
                : authorRepository.findByNameContainingIgnoreCaseOrderByNameAsc(name.trim());
        return authors.stream().map(a -> new AuthorDto(a.getId(), a.getName(), a.getBiography())).toList();
    }

    @Transactional
    public AuthorDto createAuthor(AuthorRequest request) {
        Author author = new Author();
        author.setName(request.name().trim());
        author.setBiography(request.biography());
        Author saved = authorRepository.save(author);
        return new AuthorDto(saved.getId(), saved.getName(), saved.getBiography());
    }

    @Transactional
    public AuthorDto updateAuthor(Long id, AuthorRequest request) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Author not found"));
        author.setName(request.name().trim());
        author.setBiography(request.biography());
        Author saved = authorRepository.save(author);
        return new AuthorDto(saved.getId(), saved.getName(), saved.getBiography());
    }

    @Transactional
    public void deleteAuthor(Long id) {
        if (!authorRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Author not found");
        }
        authorRepository.deleteById(id);
    }

    // Categories CRUD
    public List<CategoryDto> listCategories() {
        return categoryRepository.findAll().stream()
                .sorted(Comparator.comparing(Category::getName))
                .map(c -> new CategoryDto(c.getId(), c.getName(), c.getDescription()))
                .toList();
    }

    @Transactional
    public CategoryDto createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "Category already exists");
        }
        Category category = new Category();
        category.setName(request.name().trim());
        category.setDescription(request.description());
        Category saved = categoryRepository.save(category);
        return new CategoryDto(saved.getId(), saved.getName(), saved.getDescription());
    }

    @Transactional
    public CategoryDto updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
        category.setName(request.name().trim());
        category.setDescription(request.description());
        Category saved = categoryRepository.save(category);
        return new CategoryDto(saved.getId(), saved.getName(), saved.getDescription());
    }

    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Category not found");
        }
        categoryRepository.deleteById(id);
    }

    private void applyBookRequest(Book book, BookRequest request) {
        book.setIsbn(request.isbn().trim());
        book.setTitle(request.title().trim());
        book.setEdition(request.edition());
        book.setPublisher(request.publisher().trim());
        book.setPublicationYear(request.publicationYear());
        book.setLanguage(request.language().trim());
        book.setShelfLocation(request.shelfLocation().trim());
        book.setCoverUrl(request.coverUrl());
        book.setDescription(request.description());

        Set<Author> authors = new HashSet<>(authorRepository.findAllById(request.authorIds()));
        if (authors.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "At least one valid author is required");
        }
        Set<Category> categories = new HashSet<>(categoryRepository.findAllById(request.categoryIds()));
        if (categories.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "At least one valid category is required");
        }
        book.setAuthors(authors);
        book.setCategories(categories);
    }

    private BookSummaryDto toSummaryDto(Book book) {
        long total = book.getCopies().size();
        long available = book.getCopies().stream().filter(c -> c.getStatus() == CopyStatus.AVAILABLE).count();
        return new BookSummaryDto(
                book.getId(), book.getIsbn(), book.getTitle(), book.getEdition(),
                book.getPublisher(), book.getPublicationYear(), book.getLanguage(),
                book.getShelfLocation(), book.getCoverUrl(), book.getDescription(),
                book.getCreatedAt(),
                book.getAuthors().stream().sorted(Comparator.comparing(Author::getName)).map(a -> new AuthorDto(a.getId(), a.getName(), a.getBiography())).toList(),
                book.getCategories().stream().sorted(Comparator.comparing(Category::getName)).map(c -> new CategoryDto(c.getId(), c.getName(), c.getDescription())).toList(),
                total, available
        );
    }

    private BookCopyDto toCopyDto(BookCopy c) {
        return new BookCopyDto(c.getId(), c.getBook().getId(), c.getAccessionNo(), c.getStatus(), c.getBookCondition(), c.getAcquiredOn());
    }
}
