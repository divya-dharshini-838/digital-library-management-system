package edu.university.dlms.security;

import edu.university.dlms.domain.entity.Member;
import edu.university.dlms.domain.enums.MemberType;
import edu.university.dlms.domain.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class MemberPrincipal implements UserDetails {

    private final Long id;
    private final String collegeId;
    private final String name;
    private final String email;
    private final String password;
    private final Role role;
    private final MemberType memberType;
    private final String department;
    private final boolean active;

    public MemberPrincipal(Member member) {
        this.id = member.getId();
        this.collegeId = member.getCollegeId();
        this.name = member.getName();
        this.email = member.getEmail();
        this.password = member.getPasswordHash();
        this.role = member.getRole();
        this.memberType = member.getMemberType();
        this.department = member.getDepartment();
        this.active = member.isActive();
    }

    public Long getId() { return id; }
    public String getCollegeId() { return collegeId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public MemberType getMemberType() { return memberType; }
    public String getDepartment() { return department; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return email; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return active; }
}
