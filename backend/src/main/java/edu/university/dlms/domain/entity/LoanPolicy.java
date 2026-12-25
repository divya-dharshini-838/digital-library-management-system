package edu.university.dlms.domain.entity;

import edu.university.dlms.domain.enums.MemberType;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "loan_policy")
public class LoanPolicy {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "member_type", length = 30)
    private MemberType memberType;

    @Column(name = "loan_days", nullable = false)
    private Integer loanDays;

    @Column(name = "max_books", nullable = false)
    private Integer maxBooks;

    @Column(name = "fine_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal finePerDay;

    @Column(name = "max_renewals", nullable = false)
    private Integer maxRenewals;

    public LoanPolicy() {}

    public LoanPolicy(MemberType memberType, Integer loanDays, Integer maxBooks, BigDecimal finePerDay, Integer maxRenewals) {
        this.memberType = memberType;
        this.loanDays = loanDays;
        this.maxBooks = maxBooks;
        this.finePerDay = finePerDay;
        this.maxRenewals = maxRenewals;
    }

    public MemberType getMemberType() { return memberType; }
    public void setMemberType(MemberType memberType) { this.memberType = memberType; }
    public Integer getLoanDays() { return loanDays; }
    public void setLoanDays(Integer loanDays) { this.loanDays = loanDays; }
    public Integer getMaxBooks() { return maxBooks; }
    public void setMaxBooks(Integer maxBooks) { this.maxBooks = maxBooks; }
    public BigDecimal getFinePerDay() { return finePerDay; }
    public void setFinePerDay(BigDecimal finePerDay) { this.finePerDay = finePerDay; }
    public Integer getMaxRenewals() { return maxRenewals; }
    public void setMaxRenewals(Integer maxRenewals) { this.maxRenewals = maxRenewals; }
}
