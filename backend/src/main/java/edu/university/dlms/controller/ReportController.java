package edu.university.dlms.controller;

import edu.university.dlms.domain.enums.Role;
import edu.university.dlms.dto.CirculationDtos.*;
import edu.university.dlms.exception.ApiException;
import edu.university.dlms.security.MemberPrincipal;
import edu.university.dlms.service.ReportService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reports/overdue")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public Page<OverdueReportDto> overdueReport(@PageableDefault(size = 50) Pageable pageable) {
        return reportService.getOverdueReport(pageable);
    }

    @GetMapping("/members/{collegeId}/no-dues")
    public NoDuesDto noDuesStatus(@PathVariable String collegeId,
                                  @AuthenticationPrincipal MemberPrincipal principal) {
        boolean isStaff = principal.getRole() == Role.LIBRARIAN || principal.getRole() == Role.ADMIN;
        if (!isStaff && !principal.getCollegeId().equalsIgnoreCase(collegeId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only view your own no-dues clearance");
        }
        return reportService.getNoDuesStatus(collegeId);
    }

    @GetMapping("/reports/most-borrowed")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public List<MostBorrowedDto> mostBorrowed(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "10") int limit) {
        return reportService.getMostBorrowedTitles(from, to, limit);
    }

    @GetMapping("/reports/analytics")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public DashboardAnalyticsDto analytics() {
        return reportService.getDashboardAnalytics();
    }
}
