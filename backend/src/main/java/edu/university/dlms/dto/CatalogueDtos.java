package edu.university.dlms.dto;

import edu.university.dlms.domain.enums.BookCondition;
import edu.university.dlms.domain.enums.CopyStatus;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class CatalogueDtos {
    private CatalogueDtos() {}

    public record AuthorDto(Long id, String name, String biography) {}

    public record AuthorRequest(
            @NotBlank(message = "Author name is required") String name,
            String biography
    ) {}

    public record CategoryDto(Long id, String name, String description) {}

    public record CategoryRequest(
            @NotBlank(message = "Category name is required") String name,
            String description
    ) {}

    public record BookCopyDto(
            Long id,
            Long bookId,
            String accessionNo,
            CopyStatus status,
            BookCondition bookCondition,
            LocalDate acquiredOn
    ) {}

    public record AddCopyRequest(
            @NotBlank(message = "Accession number is required") String accessionNo,
            BookCondition bookCondition,
            LocalDate acquiredOn
    ) {}

    public record UpdateCopyRequest(
            CopyStatus status,
            BookCondition bookCondition
    ) {}

    public record BookSummaryDto(
            Long id,
            String isbn,
            String title,
            String edition,
            String publisher,
            Integer publicationYear,
            String language,
            String shelfLocation,
            String coverUrl,
            String description,
            Instant createdAt,
            List<AuthorDto> authors,
            List<CategoryDto> categories,
            long totalCopies,
            long availableCopies
    ) {}

    public record BookDetailDto(
            Long id,
            String isbn,
            String title,
            String edition,
            String publisher,
            Integer publicationYear,
            String language,
            String shelfLocation,
            String coverUrl,
            String description,
            Instant createdAt,
            List<AuthorDto> authors,
            List<CategoryDto> categories,
            List<BookCopyDto> copies,
            long totalCopies,
            long availableCopies,
            long waitingReservations
    ) {}

    public record BookRequest(
            @NotBlank(message = "ISBN-13 is required")
            @Pattern(regexp = "^(?:97[89]\\d{10}|\\d{9}[\\dXx])$", message = "ISBN must be a valid 10 or 13 digit ISBN")
            String isbn,
            @NotBlank(message = "Title is required") String title,
            String edition,
            @NotBlank(message = "Publisher is required") String publisher,
            @NotNull(message = "Publication year is required")
            @Min(value = 1450, message = "Publication year must be valid")
            @Max(value = 2100, message = "Publication year must be valid")
            Integer publicationYear,
            @NotBlank(message = "Language is required") String language,
            @NotBlank(message = "Shelf location is required") String shelfLocation,
            String coverUrl,
            String description,
            @NotEmpty(message = "Select at least one author") List<Long> authorIds,
            @NotEmpty(message = "Select at least one category") List<Long> categoryIds
    ) {}
}
