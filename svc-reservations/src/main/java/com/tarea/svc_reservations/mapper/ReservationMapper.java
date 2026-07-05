package com.tarea.svc_reservations.mapper;

import org.springframework.stereotype.Component;

import com.tarea.svc_reservations.dto.ReservationRequest;
import com.tarea.svc_reservations.dto.ReservationResponse;
import com.tarea.svc_reservations.dto.RoomResponse;
import com.tarea.svc_reservations.model.Reservation;

@Component
public class ReservationMapper {

    public Reservation toEntity(ReservationRequest request) {
        return Reservation.builder()
                .roomId(request.getRoomId())
                .guestName(request.getGuestName())
                .guestEmail(request.getGuestEmail())
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .build();
    }

    public ReservationResponse toResponse(Reservation reservation, RoomResponse room) {
        return ReservationResponse.builder()
                .id(reservation.getId())
                .roomId(reservation.getRoomId())
                .guestName(reservation.getGuestName())
                .guestEmail(reservation.getGuestEmail())
                .checkInDate(reservation.getCheckInDate())
                .checkOutDate(reservation.getCheckOutDate())
                .totalNights(reservation.getTotalNights())
                .status(reservation.getStatus())
                .createdAt(reservation.getCreatedAt())
                .roomNumber(room != null ? room.getRoomNumber() : null)
                .roomType(room != null ? room.getType() : null)
                .pricePerNight(room != null ? room.getPricePerNight() : null)
                .build();
    }
}