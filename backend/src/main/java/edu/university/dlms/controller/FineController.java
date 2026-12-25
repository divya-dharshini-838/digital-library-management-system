package edu.university.dlms.controller;

import edu.university.dlms.dto.CirculationDtos.FineDto;
import edu.university.dlms.dto.CirculationDtos.PayFineRequest;
import edu.university.dlms.security.MemberPrincipal;
import edu.university.dlms.service.FineService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class FineController {

    private final FineService fineService;

    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    @GetMapping("/members/me/fines")
    public List<FineDto> myFines(@AuthenticationPrincipal MemberPrincipal principal) {
        return fineService.getMemberFines(principal.getId());
    }

    @GetMapping("/fines/unpaid")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public List<FineDto> unpaidFines() {
        return fineService.getAllUnpaidFines();
    }

    @PostMapping("/fines/{id}/payment")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public FineDto payFine(@PathVariable Long id, @Valid @RequestBody PayFineRequest request) {
        return fineService.payFine(id, request.receiptNo());
    }
}
