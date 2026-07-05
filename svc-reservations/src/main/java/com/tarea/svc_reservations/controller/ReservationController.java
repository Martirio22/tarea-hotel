package com.tarea.svc_reservations.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tarea.svc_reservations.dto.ReservationRequest;
import com.tarea.svc_reservations.dto.ReservationResponse;
import com.tarea.svc_reservations.service.ReservationService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
@Slf4j
@Validated
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request) {

        log.info("POST /api/v1/reservations - Creating reservation for guest email: {}",
                request.getGuestEmail());

        ReservationResponse createdReservation = reservationService.createReservation(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdReservation);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        log.info("GET /api/v1/reservations/{} - Getting reservation by id", id);

        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    @GetMapping("/guest/{email}")
    public ResponseEntity<List<ReservationResponse>> getReservationsByEmail(
            @PathVariable
            @Email(message = "Email must be valid")
            String email) {

        log.info("GET /api/v1/reservations/guest/{} - Getting reservations by email", email);

        return ResponseEntity.ok(reservationService.getReservationsByEmail(email));
    }

    @PatchMapping("/{id}/checkout")
    public ResponseEntity<ReservationResponse> checkout(@PathVariable Long id) {
        log.info("PATCH /api/v1/reservations/{}/checkout - Checking out reservation", id);

        return ResponseEntity.ok(reservationService.checkout(id));
    }
}