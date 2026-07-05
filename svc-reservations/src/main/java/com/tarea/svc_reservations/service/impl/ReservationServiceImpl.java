package com.tarea.svc_reservations.service.impl;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tarea.svc_reservations.client.RoomsRestTemplateClient;
import com.tarea.svc_reservations.client.RoomsWebClient;
import com.tarea.svc_reservations.dto.AvailabilityResponse;
import com.tarea.svc_reservations.dto.ReservationRequest;
import com.tarea.svc_reservations.dto.ReservationResponse;
import com.tarea.svc_reservations.dto.RoomResponse;
import com.tarea.svc_reservations.exception.BadRequestException;
import com.tarea.svc_reservations.exception.BusinessRuleException;
import com.tarea.svc_reservations.exception.ResourceNotFoundException;
import com.tarea.svc_reservations.mapper.ReservationMapper;
import com.tarea.svc_reservations.model.Reservation;
import com.tarea.svc_reservations.model.ReservationStatus;
import com.tarea.svc_reservations.repository.ReservationRepository;
import com.tarea.svc_reservations.service.ReservationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final RoomsRestTemplateClient roomsRestTemplateClient;
    private final RoomsWebClient roomsWebClient;

    @Override
    @Transactional
    public ReservationResponse createReservation(ReservationRequest request) {
        log.info("Creating reservation for guest email: {}, room id: {}",
                request.getGuestEmail(),
                request.getRoomId());

        validateDates(request);

        if (reservationRepository.existsByGuestEmailAndRoomIdAndStatus(
                request.getGuestEmail(),
                request.getRoomId(),
                ReservationStatus.ACTIVE)) {

            throw new BusinessRuleException(
                    "Guest already has an ACTIVE reservation for this room"
            );
        }

        AvailabilityResponse availability = roomsRestTemplateClient.getRoomAvailability(request.getRoomId());

        if (availability == null || Boolean.FALSE.equals(availability.getAvailable())) {
            throw new BusinessRuleException("Room is not available");
        }

        Reservation reservation = reservationMapper.toEntity(request);
        reservation.setStatus(ReservationStatus.ACTIVE);
        reservation.setTotalNights(calculateTotalNights(request));
        reservation.setCreatedAt(LocalDateTime.now());

        Reservation savedReservation = reservationRepository.save(reservation);

        RoomResponse room = roomsWebClient.getRoomById(savedReservation.getRoomId());

        log.info("Reservation created successfully with id: {}", savedReservation.getId());

        return reservationMapper.toResponse(savedReservation, room);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id) {
        log.info("Getting reservation with id: {}", id);

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with id: " + id
                ));

        RoomResponse room = roomsRestTemplateClient.getRoomById(reservation.getRoomId());

        return reservationMapper.toResponse(reservation, room);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByEmail(String email) {
        log.info("Getting reservations for guest email: {}", email);

        return reservationRepository.findByGuestEmail(email)
                .stream()
                .map(reservation -> {
                    RoomResponse room = roomsWebClient.getRoomById(reservation.getRoomId());
                    return reservationMapper.toResponse(reservation, room);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReservationResponse checkout(Long id) {
        log.info("Checking out reservation with id: {}", id);

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reservation not found with id: " + id
                ));

        if (!ReservationStatus.ACTIVE.equals(reservation.getStatus())) {
            throw new BusinessRuleException(
                    "Only ACTIVE reservations can be checked out"
            );
        }

        reservation.setStatus(ReservationStatus.COMPLETED);

        Reservation updatedReservation = reservationRepository.save(reservation);

        RoomResponse room = roomsRestTemplateClient.getRoomById(updatedReservation.getRoomId());

        log.info("Checkout completed for reservation id: {}", id);

        return reservationMapper.toResponse(updatedReservation, room);
    }

    private void validateDates(ReservationRequest request) {
        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new BadRequestException(
                    "Check-out date must be after check-in date"
            );
        }
    }

    private Integer calculateTotalNights(ReservationRequest request) {
        return Math.toIntExact(
                ChronoUnit.DAYS.between(
                        request.getCheckInDate(),
                        request.getCheckOutDate()
                )
        );
    }
}