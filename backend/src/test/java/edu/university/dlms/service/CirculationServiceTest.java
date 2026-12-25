package edu.university.dlms.service;

import edu.university.dlms.domain.entity.*;
import edu.university.dlms.domain.enums.*;
import edu.university.dlms.dto.CirculationDtos.IssueRequest;
import edu.university.dlms.dto.CirculationDtos.LoanDto;
import edu.university.dlms.exception.ApiException;
import edu.university.dlms.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CirculationServiceTest {

    @Mock private LoanRepository loanRepository;
    @Mock private BookCopyRepository bookCopyRepository;
    @Mock private MemberRepository memberRepository;
    @Mock private LoanPolicyRepository loanPolicyRepository;
    @Mock private FineRepository fineRepository;
    @Mock private ReservationRepository reservationRepository;

    private CirculationService circulationService;
    private Member student;
    private Book book;
    private BookCopy copy;
    private LoanPolicy studentPolicy;

    @BeforeEach
    void setUp() {
        circulationService = new CirculationService(
                loanRepository, bookCopyRepository, memberRepository,
                loanPolicyRepository, fineRepository, reservationRepository,
                new FineCalculator(), new BigDecimal("500.00"), 2);

        student = new Member();
        student.setId(1L);
        student.setCollegeId("STU-001");
        student.setName("Test Student");
        student.setMemberType(MemberType.STUDENT);
        student.setRole(Role.MEMBER);
        student.setActive(true);

        book = new Book();
        book.setId(10L);
        book.setTitle("Operating System Concepts");
        book.setIsbn("9781119800361");

        copy = new BookCopy();
        copy.setId(100L);
        copy.setBook(book);
        copy.setAccessionNo("ACC-001001");
        copy.setStatus(CopyStatus.AVAILABLE);

        studentPolicy = new LoanPolicy(MemberType.STUDENT, 14, 3, new BigDecimal("2.00"), 1);
    }

    @Test
    void issueBlockedWhenLoanLimitReached() {
        when(memberRepository.findByCollegeIdIgnoreCase("STU-001")).thenReturn(Optional.of(student));
        when(bookCopyRepository.findByAccessionNoIgnoreCase("ACC-001001")).thenReturn(Optional.of(copy));
        when(loanPolicyRepository.findById(MemberType.STUDENT)).thenReturn(Optional.of(studentPolicy));
        when(loanRepository.countByMemberIdAndStatus(1L, LoanStatus.ACTIVE)).thenReturn(3L);

        assertThatThrownBy(() -> circulationService.issueCopy(new IssueRequest("ACC-001001", "STU-001")))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> {
                    ApiException apiEx = (ApiException) ex;
                    assertThat(apiEx.getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
                    assertThat(apiEx.getMessage()).contains("Loan limit of 3 reached");
                });
    }

    @Test
    void issueBlockedWhenUnpaidFinesExceedLimit() {
        when(memberRepository.findByCollegeIdIgnoreCase("STU-001")).thenReturn(Optional.of(student));
        when(bookCopyRepository.findByAccessionNoIgnoreCase("ACC-001001")).thenReturn(Optional.of(copy));
        when(loanPolicyRepository.findById(MemberType.STUDENT)).thenReturn(Optional.of(studentPolicy));
        when(loanRepository.countByMemberIdAndStatus(1L, LoanStatus.ACTIVE)).thenReturn(1L);
        when(fineRepository.sumUnpaidFinesByMemberId(1L)).thenReturn(new BigDecimal("120.00"));

        assertThatThrownBy(() -> circulationService.issueCopy(new IssueRequest("ACC-001001", "STU-001")))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("unpaid fines");
    }

    @Test
    void returnWithWaitingReservationHoldsCopyForTwoDays() {
        Loan loan = new Loan();
        loan.setId(50L);
        loan.setMember(student);
        loan.setCopy(copy);
        loan.setIssueDate(LocalDate.now().minusDays(10));
        loan.setDueDate(LocalDate.now().plusDays(4));
        loan.setStatus(LoanStatus.ACTIVE);
        copy.setStatus(CopyStatus.ON_LOAN);

        Reservation waiting = new Reservation();
        waiting.setId(77L);
        waiting.setBook(book);
        waiting.setMember(student);
        waiting.setStatus(ReservationStatus.WAITING);

        when(loanRepository.findById(50L)).thenReturn(Optional.of(loan));
        when(loanPolicyRepository.findById(MemberType.STUDENT)).thenReturn(Optional.of(studentPolicy));
        when(reservationRepository.findFirstByBookIdAndStatusOrderByReservedAtAsc(10L, ReservationStatus.WAITING))
                .thenReturn(Optional.of(waiting));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanDto result = circulationService.returnLoan(50L);

        assertThat(result.status()).isEqualTo(LoanStatus.RETURNED);
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.RESERVED);
        assertThat(waiting.getStatus()).isEqualTo(ReservationStatus.HELD);
        assertThat(waiting.getHoldUntil()).isEqualTo(LocalDate.now().plusDays(2));
    }

    @Test
    void renewBlockedWhenReservationExists() {
        Loan loan = new Loan();
        loan.setId(50L);
        loan.setMember(student);
        loan.setCopy(copy);
        loan.setIssueDate(LocalDate.now().minusDays(5));
        loan.setDueDate(LocalDate.now().plusDays(9));
        loan.setStatus(LoanStatus.ACTIVE);

        when(loanRepository.findById(50L)).thenReturn(Optional.of(loan));
        when(loanPolicyRepository.findById(MemberType.STUDENT)).thenReturn(Optional.of(studentPolicy));
        when(reservationRepository.existsByBookIdAndStatusIn(eq(10L), anyList())).thenReturn(true);

        assertThatThrownBy(() -> circulationService.renewLoan(50L, 1L, false))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("reserved");
    }
}
