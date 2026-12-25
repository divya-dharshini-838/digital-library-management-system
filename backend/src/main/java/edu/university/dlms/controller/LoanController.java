package edu.university.dlms.controller;

import edu.university.dlms.domain.enums.LoanStatus;
import edu.university.dlms.domain.enums.Role;
import edu.university.dlms.dto.CirculationDtos.IssueRequest;
import edu.university.dlms.dto.CirculationDtos.LoanDto;
import edu.university.dlms.security.MemberPrincipal;
import edu.university.dlms.service.CirculationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class LoanController {

    private final CirculationService circulationService;

    public LoanController(CirculationService circulationService) {
        this.circulationService = circulationService;
    }

    @PostMapping("/loans")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public ResponseEntity<LoanDto> issueCopy(@Valid @RequestBody IssueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(circulationService.issueCopy(request));
    }

    @PostMapping("/loans/{id}/return")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public LoanDto returnLoan(@PathVariable Long id) {
        return circulationService.returnLoan(id);
    }

    @PostMapping("/loans/return-by-accession")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public LoanDto returnByAccession(@RequestBody Map<String, String> payload) {
        String accessionNo = payload.getOrDefault("accessionNo", "");
        return circulationService.returnByAccessionNo(accessionNo);
    }

    @PostMapping("/loans/{id}/renew")
    public LoanDto renewLoan(@PathVariable Long id, @AuthenticationPrincipal MemberPrincipal principal) {
        boolean isStaff = principal.getRole() == Role.LIBRARIAN || principal.getRole() == Role.ADMIN;
        return circulationService.renewLoan(id, principal.getId(), isStaff);
    }

    @PostMapping("/loans/{id}/lost")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public LoanDto markLost(@PathVariable Long id) {
        return circulationService.markLost(id);
    }

    @GetMapping("/loans/active")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public Page<LoanDto> getActiveLoans(@PageableDefault(size = 20) Pageable pageable) {
        return circulationService.getActiveLoans(pageable);
    }

    @GetMapping("/loans/history")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public Page<LoanDto> getLoanHistory(@PageableDefault(size = 20) Pageable pageable) {
        return circulationService.getLoanHistory(pageable);
    }

    @GetMapping("/members/me/loans")
    public List<LoanDto> getMyLoans(@AuthenticationPrincipal MemberPrincipal principal,
                                    @RequestParam(required = false) LoanStatus status) {
        return circulationService.getMemberLoans(principal.getId(), status);
    }
}
