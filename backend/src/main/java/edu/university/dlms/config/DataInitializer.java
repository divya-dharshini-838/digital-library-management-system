package edu.university.dlms.config;

import edu.university.dlms.domain.entity.*;
import edu.university.dlms.domain.enums.*;
import edu.university.dlms.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final BookCopyRepository bookCopyRepository;
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(MemberRepository memberRepository,
                           BookCopyRepository bookCopyRepository,
                           BookRepository bookRepository,
                           LoanRepository loanRepository,
                           FineRepository fineRepository,
                           ReservationRepository reservationRepository,
                           PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (memberRepository.count() > 0) {
            return;
        }

        Member admin = createMember("ADM-001", "Dr. Eleanor Vance", "admin@university.edu",
                "Library Administration", Role.ADMIN, MemberType.FACULTY, "Admin@123", true);
        createMember("LIB-001", "Arthur Pendelton", "librarian@university.edu",
                "Central Library", Role.LIBRARIAN, MemberType.FACULTY, "Librarian@123", true);
        Member student1 = createMember("STU-2024-042", "Aarav Sharma", "student@university.edu",
                "Computer Science & Engineering", Role.MEMBER, MemberType.STUDENT, "Student@123", true);
        Member student2 = createMember("STU-2024-108", "Maya Lin", "maya.lin@university.edu",
                "Electrical Engineering", Role.MEMBER, MemberType.STUDENT, "Student@123", true);
        createMember("STU-2025-019", "Rohan Kulkarni", "rohan.k@university.edu",
                "Mechanical Engineering", Role.MEMBER, MemberType.STUDENT, "Student@123", false);
        Member faculty1 = createMember("FAC-104", "Prof. Vikramaditya Rao", "faculty@university.edu",
                "Computer Science & Engineering", Role.MEMBER, MemberType.FACULTY, "Faculty@123", true);

        // Seed realistic active, overdue, and returned loans for immediate dashboard & report richness
        LocalDate today = LocalDate.now();
        seedLoan(student1, "ACC-001001", today.minusDays(5), today.plusDays(9), null, LoanStatus.ACTIVE, CopyStatus.ON_LOAN, null);
        seedLoan(student1, "ACC-001004", today.minusDays(18), today.minusDays(4), null, LoanStatus.ACTIVE, CopyStatus.ON_LOAN, null);
        seedLoan(student2, "ACC-001007", today.minusDays(20), today.minusDays(6), null, LoanStatus.ACTIVE, CopyStatus.ON_LOAN, null);
        seedLoan(faculty1, "ACC-001011", today.minusDays(10), today.plusDays(20), null, LoanStatus.ACTIVE, CopyStatus.ON_LOAN, null);
        seedLoan(student1, "ACC-001013", today.minusDays(25), today.minusDays(11), today.minusDays(8), LoanStatus.RETURNED, CopyStatus.AVAILABLE, new BigDecimal("6.00"));

        // Seed a book with all copies out + waiting reservation (Book 10: Design Patterns has 1 copy ACC-001021)
        seedLoan(faculty1, "ACC-001021", today.minusDays(3), today.plusDays(27), null, LoanStatus.ACTIVE, CopyStatus.ON_LOAN, null);
        bookRepository.findById(10L).ifPresent(book -> {
            Reservation res = new Reservation();
            res.setMember(student1);
            res.setBook(book);
            res.setStatus(ReservationStatus.WAITING);
            reservationRepository.save(res);
        });
    }

    private Member createMember(String collegeId, String name, String email, String dept,
                                Role role, MemberType type, String rawPassword, boolean active) {
        Member m = new Member();
        m.setCollegeId(collegeId);
        m.setName(name);
        m.setEmail(email);
        m.setDepartment(dept);
        m.setRole(role);
        m.setMemberType(type);
        m.setPasswordHash(passwordEncoder.encode(rawPassword));
        m.setActive(active);
        return memberRepository.save(m);
    }

    private void seedLoan(Member member, String accessionNo, LocalDate issueDate, LocalDate dueDate,
                          LocalDate returnDate, LoanStatus status, CopyStatus copyStatus, BigDecimal unpaidFine) {
        bookCopyRepository.findByAccessionNoIgnoreCase(accessionNo).ifPresent(copy -> {
            copy.setStatus(copyStatus);
            bookCopyRepository.save(copy);

            Loan loan = new Loan();
            loan.setMember(member);
            loan.setCopy(copy);
            loan.setIssueDate(issueDate);
            loan.setDueDate(dueDate);
            loan.setReturnDate(returnDate);
            loan.setStatus(status);
            Loan savedLoan = loanRepository.save(loan);

            if (unpaidFine != null && unpaidFine.compareTo(BigDecimal.ZERO) > 0) {
                Fine fine = new Fine();
                fine.setLoan(savedLoan);
                fine.setAmount(unpaidFine);
                fine.setReason("Overdue return fine");
                fine.setPaid(false);
                fineRepository.save(fine);
            }
        });
    }
}
