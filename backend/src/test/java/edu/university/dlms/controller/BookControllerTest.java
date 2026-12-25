package edu.university.dlms.controller;

import edu.university.dlms.security.CustomUserDetailsService;
import edu.university.dlms.security.JwtService;
import edu.university.dlms.security.SecurityConfig;
import edu.university.dlms.service.CatalogueService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@Import(SecurityConfig.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CatalogueService catalogueService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "LIBRARIAN")
    void createBookWithInvalidIsbnReturns400WithFieldError() throws Exception {
        String invalidJson = """
                {
                  "isbn": "INVALID-ISBN",
                  "title": "Test Book",
                  "publisher": "Wiley",
                  "publicationYear": 2024,
                  "language": "English",
                  "shelfLocation": "CS-01",
                  "authorIds": [1],
                  "categoryIds": [1]
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.isbn").exists());
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void memberCallingCreateBookReturns403() throws Exception {
        String validJson = """
                {
                  "isbn": "9781119800361",
                  "title": "Test Book",
                  "publisher": "Wiley",
                  "publicationYear": 2024,
                  "language": "English",
                  "shelfLocation": "CS-01",
                  "authorIds": [1],
                  "categoryIds": [1]
                }
                """;

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void searchBooksHonoursPagination() throws Exception {
        when(catalogueService.searchBooks(any(), any(), any(), anyBoolean(), any()))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/api/v1/books?q=operating&page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }
}
