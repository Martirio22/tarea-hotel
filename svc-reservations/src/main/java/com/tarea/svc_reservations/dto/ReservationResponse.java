package com.tarea.svc_reservations.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.tarea.svc_reservations.model.ReservationStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponse {

    private Long id;

    private Long roomId;

    private String guestName;

    private String guestEmail;

    private LocalDate checkInDate;

    private LocalDate checkOutDate;

    private Integer totalNights;

    private ReservationStatus status;

    private LocalDateTime createdAt;

    private String roomNumber;

    private String roomType;

    private Double pricePerNight;
}