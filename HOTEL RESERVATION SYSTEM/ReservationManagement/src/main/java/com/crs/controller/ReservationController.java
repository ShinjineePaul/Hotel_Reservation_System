package com.crs.controller;

import com.crs.feign.CustomerClient;
import com.crs.model.dto.EditReservationRequestDto;
import com.crs.model.dto.ReservationDto;
import com.crs.model.dto.ReserveRoomRequestDto;
import com.crs.model.entity.Reservation;
import com.crs.model.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reservation")
@RequiredArgsConstructor
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private CustomerClient customerClient;

    // --------------------------
    // CUSTOMER methods
    // --------------------------

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/book")
    public ResponseEntity<Reservation> reserveRoom(
            @RequestBody ReserveRoomRequestDto request,
            @RequestHeader("Authorization") String token) {

        validateTokenAsCustomer(token);
        return ResponseEntity.ok(reservationService.reserveRoom(request, token));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PutMapping("/edit/{id}")
    public ResponseEntity<Reservation> editReservation(
            @PathVariable("id") Integer reservationId,
            @RequestBody EditReservationRequestDto dto,
            @RequestHeader("Authorization") String token) {

        validateTokenAsCustomer(token);
        return ResponseEntity.ok(reservationService.editReservation(reservationId, dto));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @DeleteMapping("/cancel/{reservationId}")
    public ResponseEntity<String> cancelReservation(
            @PathVariable Integer reservationId,
            @RequestHeader("Authorization") String token) {

        validateTokenAsCustomer(token);
        reservationService.cancelReservation(reservationId);
        return ResponseEntity.ok("Reservation cancelled successfully");
    }

    @GetMapping("/all")
    public ResponseEntity<List<Reservation>> getAllReservations(
            @RequestHeader("Authorization") String token) {
        // Optionally validate admin token here if needed
        List<Reservation> reservations = reservationService.getAllReservations();
        return ResponseEntity.ok(reservations);
    }

    @GetMapping("/customer/{customerId}/status/{status}")
    public ResponseEntity<List<Reservation>> getByCustomerIdAndStatus(
            @PathVariable Integer customerId,
            @PathVariable Reservation.Status status,
            @RequestHeader("Authorization") String token) {

        validateTokenAsCustomer(token);
        List<Reservation> filteredReservations = reservationService.getReservationsByCustomerIdAndStatus(customerId, status);
        return ResponseEntity.ok(filteredReservations);
    }

    // --------------------------
    // Public or Mixed Access
    // --------------------------

    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @GetMapping("/{reservationId}")
    public ResponseEntity<?> getReservationById(
            @PathVariable Integer reservationId,
            @RequestHeader("Authorization") String token) {

        // optional: check for CUSTOMER or ADMIN if needed manually
        return ResponseEntity.ok(reservationService.getReservationById(reservationId));
    }

    @GetMapping("/available/{reservationId}")
    public ResponseEntity<Boolean> isRoomAvailable(@PathVariable Integer reservationId, @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(reservationService.isRoomAvailable(reservationId));
    }
    
    @GetMapping("/searchByHotelAndDate")
    public ResponseEntity<List<ReservationDto>> searchReservationsByHotelAndDate(
            @RequestParam Integer hotelId,
            @RequestParam LocalDate date, @RequestHeader("Authorization") String token) {

        List<ReservationDto> reservations = reservationService.getReservationsByHotelAndDate(hotelId, date);
        return ResponseEntity.ok(reservations);
    }

    @PostMapping("/updateStatus/{reservationId}")
    public ResponseEntity<String> updateReservationStatusBasedOnPayment(@PathVariable Integer reservationId,
                                                                        @RequestHeader("Authorization") String token) {
        reservationService.updateReservationStatusBasedOnPayment(reservationId);
        return ResponseEntity.ok("Reservation status updated based on payment status");
    }

    /*@PostMapping("/updateCompletedReservations")
    public ResponseEntity<String> updateCompletedReservations() {
        reservationService.updateCompletedReservations();
        return ResponseEntity.ok("Completed reservations updated successfully");
    }*/

    // --------------------------
    // Token Validator
    // --------------------------
    
    private void validateTokenAsCustomer(String token) {
        String bearerToken = token.startsWith("Bearer ") ? token : "Bearer " + token;
        boolean isCustomer = customerClient.isCustomer(bearerToken);
        if (!isCustomer) {
            throw new RuntimeException("Unauthorized: Invalid Customer Token");
        }
    }
}