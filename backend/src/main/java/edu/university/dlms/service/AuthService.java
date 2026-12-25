package edu.university.dlms.service;

import edu.university.dlms.domain.entity.Member;
import edu.university.dlms.domain.enums.Role;
import edu.university.dlms.dto.AuthDtos.*;
import edu.university.dlms.exception.ApiException;
import edu.university.dlms.repository.MemberRepository;
import edu.university.dlms.security.JwtService;
import edu.university.dlms.security.MemberPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(MemberRepository memberRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserProfileDto register(RegisterRequest request) {
        if (memberRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        if (memberRepository.existsByCollegeIdIgnoreCase(request.collegeId())) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this college ID already exists");
        }

        Member member = new Member();
        member.setCollegeId(request.collegeId().trim().toUpperCase());
        member.setName(request.name().trim());
        member.setEmail(request.email().trim().toLowerCase());
        member.setDepartment(request.department().trim());
        member.setMemberType(request.memberType());
        member.setRole(Role.MEMBER);
        member.setPasswordHash(passwordEncoder.encode(request.password()));
        member.setActive(false); // Requires librarian approval per FR-1.1

        Member saved = memberRepository.save(member);
        return toProfile(saved);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password())
        );
        MemberPrincipal principal = (MemberPrincipal) auth.getPrincipal();
        String token = jwtService.generateToken(principal);
        UserProfileDto profile = new UserProfileDto(
                principal.getId(),
                principal.getCollegeId(),
                principal.getName(),
                principal.getEmail(),
                principal.getRole(),
                principal.getMemberType(),
                principal.getDepartment(),
                principal.isEnabled()
        );
        return new AuthResponse(token, profile);
    }

    public UserProfileDto getProfile(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Member not found"));
        return toProfile(member);
    }

    @Transactional
    public void changePassword(Long memberId, ChangePasswordRequest request) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Member not found"));
        if (!passwordEncoder.matches(request.currentPassword(), member.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        member.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        memberRepository.save(member);
    }

    public static UserProfileDto toProfile(Member m) {
        return new UserProfileDto(
                m.getId(), m.getCollegeId(), m.getName(), m.getEmail(),
                m.getRole(), m.getMemberType(), m.getDepartment(), m.isActive()
        );
    }
}
