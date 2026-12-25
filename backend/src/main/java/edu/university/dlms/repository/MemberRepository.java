package edu.university.dlms.repository;

import edu.university.dlms.domain.entity.Member;
import edu.university.dlms.domain.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByEmailIgnoreCase(String email);
    Optional<Member> findByCollegeIdIgnoreCase(String collegeId);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByCollegeIdIgnoreCase(String collegeId);
    long countByRole(Role role);
    long countByActiveFalse();

    @Query("""
        SELECT m FROM Member m
        WHERE (:q IS NULL OR :q = '' OR LOWER(m.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(m.collegeId) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(m.email) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(m.department) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:role IS NULL OR m.role = :role)
          AND (:active IS NULL OR m.active = :active)
        """)
    Page<Member> searchMembers(@Param("q") String q, @Param("role") Role role, @Param("active") Boolean active, Pageable pageable);
}
