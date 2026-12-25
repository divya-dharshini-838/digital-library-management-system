package edu.university.dlms.controller;

import edu.university.dlms.dto.CatalogueDtos.*;
import edu.university.dlms.service.CatalogueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class MasterDataController {

    private final CatalogueService catalogueService;

    public MasterDataController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping("/authors")
    public List<AuthorDto> listAuthors(@RequestParam(required = false) String name) {
        return catalogueService.listAuthors(name);
    }

    @PostMapping("/authors")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<AuthorDto> createAuthor(@Valid @RequestBody AuthorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogueService.createAuthor(request));
    }

    @PutMapping("/authors/{id}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public AuthorDto updateAuthor(@PathVariable Long id, @Valid @RequestBody AuthorRequest request) {
        return catalogueService.updateAuthor(id, request);
    }

    @DeleteMapping("/authors/{id}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<Void> deleteAuthor(@PathVariable Long id) {
        catalogueService.deleteAuthor(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categories")
    public List<CategoryDto> listCategories() {
        return catalogueService.listCategories();
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogueService.createCategory(request));
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public CategoryDto updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return catalogueService.updateCategory(id, request);
    }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        catalogueService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
