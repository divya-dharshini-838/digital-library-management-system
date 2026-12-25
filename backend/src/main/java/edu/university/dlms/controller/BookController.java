package edu.university.dlms.controller;

import edu.university.dlms.dto.CatalogueDtos.*;
import edu.university.dlms.service.CatalogueService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class BookController {

    private final CatalogueService catalogueService;

    public BookController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping("/books")
    public Page<BookSummaryDto> searchBooks(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String language,
            @RequestParam(defaultValue = "false") boolean availableOnly,
            @PageableDefault(size = 10, sort = "title", direction = Sort.Direction.ASC) Pageable pageable) {
        return catalogueService.searchBooks(q, categoryId, language, availableOnly, pageable);
    }

    @GetMapping("/books/new-arrivals")
    public List<BookSummaryDto> getNewArrivals() {
        return catalogueService.getNewArrivals();
    }

    @GetMapping("/books/languages")
    public List<String> getLanguages() {
        return catalogueService.getLanguages();
    }

    @GetMapping("/books/{id}")
    public BookDetailDto getBookDetail(@PathVariable Long id) {
        return catalogueService.getBookDetail(id);
    }

    @PostMapping("/books")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<BookDetailDto> createBook(@Valid @RequestBody BookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogueService.createBook(request));
    }

    @PutMapping("/books/{id}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public BookDetailDto updateBook(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return catalogueService.updateBook(id, request);
    }

    @DeleteMapping("/books/{id}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        catalogueService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/books/{id}/copies")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<BookCopyDto> addCopy(@PathVariable Long id, @Valid @RequestBody AddCopyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogueService.addCopy(id, request));
    }

    @PatchMapping("/copies/{accessionNo}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public BookCopyDto updateCopy(@PathVariable String accessionNo, @Valid @RequestBody UpdateCopyRequest request) {
        return catalogueService.updateCopy(accessionNo, request);
    }
}
