package edu.university.dlms.controller;

import edu.university.dlms.domain.enums.Role;
import edu.university.dlms.dto.CirculationDtos.ReservationDto;
import edu.university.dlms.security.MemberPrincipal;
import edu.university.dlms.service.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/books/{id}/reservations")
    public ResponseEntity<ReservationDto> reserveBook(@PathVariable Long id,
                                                      @AuthenticationPrincipal MemberPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.reserveBook(principal.getId(), id));
    }

    @DeleteMapping("/reservations/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id,
                                                  @AuthenticationPrincipal MemberPrincipal principal) {
        boolean isStaff = principal.getRole() == Role.LIBRARIAN || principal.getRole() == Role.ADMIN;
        reservationService.cancelReservation(id, principal.getId(), isStaff);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/members/me/reservations")
    public List<ReservationDto> myReservations(@AuthenticationPrincipal MemberPrincipal principal) {
        return reservationService.getMemberReservations(principal.getId());
    }

    @GetMapping("/reservations")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    public List<ReservationDto> activeQueue() {
        return reservationService.getActiveQueue();
    }
}
