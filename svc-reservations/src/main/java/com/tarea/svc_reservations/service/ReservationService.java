package com.tarea.svc_reservations.service;

import java.util.List;

import com.tarea.svc_reservations.dto.ReservationRequest;
import com.tarea.svc_reservations.dto.ReservationResponse;

public interface ReservationService {

    ReservationResponse createReservation(ReservationRequest request);

    ReservationResponse getReservationById(Long id);

    List<ReservationResponse> getReservationsByEmail(String email);

    ReservationResponse checkout(Long id);
}