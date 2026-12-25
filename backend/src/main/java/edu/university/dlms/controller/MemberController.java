package edu.university.dlms.controller;

import edu.university.dlms.domain.enums.MemberType;
import edu.university.dlms.domain.enums.Role;
import edu.university.dlms.dto.MemberDtos.*;
import edu.university.dlms.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/members")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public Page<MemberDto> searchMembers(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20) Pageable pageable) {
        return memberService.searchMembers(q, role, active, pageable);
    }

    @PostMapping("/members/librarians")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MemberDto> createLibrarian(@Valid @RequestBody CreateLibrarianRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.createLibrarian(request));
    }

    @PatchMapping("/members/{id}/status")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public MemberDto updateMemberStatus(@PathVariable Long id, @RequestBody UpdateMemberStatusRequest request) {
        return memberService.updateMemberStatus(id, request.active());
    }

    @GetMapping("/policies")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN', 'MEMBER')")
    public List<LoanPolicyDto> getPolicies() {
        return memberService.getPolicies();
    }

    @PutMapping("/policies/{memberType}")
    @PreAuthorize("hasRole('ADMIN')")
    public LoanPolicyDto updatePolicy(@PathVariable MemberType memberType,
                                      @Valid @RequestBody UpdateLoanPolicyRequest request) {
        return memberService.updatePolicy(memberType, request);
    }
}
