package edu.university.dlms.repository;

import edu.university.dlms.domain.entity.LoanPolicy;
import edu.university.dlms.domain.enums.MemberType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanPolicyRepository extends JpaRepository<LoanPolicy, MemberType> {
}
