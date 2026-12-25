package edu.university.dlms.service;

import edu.university.dlms.domain.entity.LoanPolicy;
import edu.university.dlms.domain.entity.Member;
import edu.university.dlms.domain.enums.MemberType;
import edu.university.dlms.domain.enums.Role;
import edu.university.dlms.dto.MemberDtos.*;
import edu.university.dlms.exception.ApiException;
import edu.university.dlms.repository.LoanPolicyRepository;
import edu.university.dlms.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final LoanPolicyRepository loanPolicyRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberRepository memberRepository,
                         LoanPolicyRepository loanPolicyRepository,
                         PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.loanPolicyRepository = loanPolicyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<MemberDto> searchMembers(String q, Role role, Boolean active, Pageable pageable) {
        return memberRepository.searchMembers(q, role, active, pageable).map(this::toDto);
    }

    @Transactional
    public MemberDto createLibrarian(CreateLibrarianRequest request) {
        if (memberRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        if (memberRepository.existsByCollegeIdIgnoreCase(request.collegeId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Employee ID is already registered");
        }
        Member librarian = new Member();
        librarian.setCollegeId(request.collegeId().trim().toUpperCase());
        librarian.setName(request.name().trim());
        librarian.setEmail(request.email().trim().toLowerCase());
        librarian.setDepartment(request.department().trim());
        librarian.setRole(Role.LIBRARIAN);
        librarian.setMemberType(MemberType.FACULTY);
        librarian.setPasswordHash(passwordEncoder.encode(request.password()));
        librarian.setActive(true);
        return toDto(memberRepository.save(librarian));
    }

    @Transactional
    public MemberDto updateMemberStatus(Long id, boolean active) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Member not found"));
        member.setActive(active);
        return toDto(memberRepository.save(member));
    }

    public List<LoanPolicyDto> getPolicies() {
        return loanPolicyRepository.findAll().stream()
                .map(p -> new LoanPolicyDto(p.getMemberType(), p.getLoanDays(), p.getMaxBooks(), p.getFinePerDay(), p.getMaxRenewals()))
                .toList();
    }

    @Transactional
    public LoanPolicyDto updatePolicy(MemberType memberType, UpdateLoanPolicyRequest request) {
        LoanPolicy policy = loanPolicyRepository.findById(memberType)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Loan policy not found"));
        policy.setLoanDays(request.loanDays());
        policy.setMaxBooks(request.maxBooks());
        policy.setFinePerDay(request.finePerDay());
        policy.setMaxRenewals(request.maxRenewals());
        LoanPolicy saved = loanPolicyRepository.save(policy);
        return new LoanPolicyDto(saved.getMemberType(), saved.getLoanDays(), saved.getMaxBooks(), saved.getFinePerDay(), saved.getMaxRenewals());
    }

    private MemberDto toDto(Member m) {
        return new MemberDto(
                m.getId(), m.getCollegeId(), m.getName(), m.getEmail(),
                m.getRole(), m.getMemberType(), m.getDepartment(),
                m.isActive(), m.getCreatedAt()
        );
    }
}
