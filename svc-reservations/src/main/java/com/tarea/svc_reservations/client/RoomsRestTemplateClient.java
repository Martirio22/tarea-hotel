package com.tarea.svc_reservations.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.tarea.svc_reservations.dto.AvailabilityResponse;
import com.tarea.svc_reservations.dto.RoomResponse;
import com.tarea.svc_reservations.exception.ServiceUnavailableException;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class RoomsRestTemplateClient {

    private final RestTemplate restTemplate;

    @Value("${rooms.service.url}")
    private String roomsServiceUrl;

    @CircuitBreaker(name = "roomsService", fallbackMethod = "getRoomAvailabilityFallback")
    @Retry(name = "roomsService")
    public AvailabilityResponse getRoomAvailability(Long roomId) {
        log.info("Calling svc-rooms with RestTemplate to get availability for room id: {}", roomId);

        String url = roomsServiceUrl + "/api/v1/rooms/" + roomId + "/availability";

        return restTemplate.getForObject(url, AvailabilityResponse.class);
    }

    @CircuitBreaker(name = "roomsService", fallbackMethod = "getRoomByIdFallback")
    @Retry(name = "roomsService")
    public RoomResponse getRoomById(Long roomId) {
        log.info("Calling svc-rooms with RestTemplate to get room id: {}", roomId);

        String url = roomsServiceUrl + "/api/v1/rooms/" + roomId;

        return restTemplate.getForObject(url, RoomResponse.class);
    }

    public AvailabilityResponse getRoomAvailabilityFallback(Long roomId, Throwable throwable) {
        log.warn("Fallback RestTemplate availability for room id: {} - Error: {}",
                roomId,
                throwable.getMessage());

        throw new ServiceUnavailableException(
                "Room service is temporarily unavailable. Reservation cannot be created at this moment."
        );
    }

    public RoomResponse getRoomByIdFallback(Long roomId, Throwable throwable) {
        log.warn("Fallback RestTemplate room info for room id: {} - Error: {}",
                roomId,
                throwable.getMessage());

        return RoomResponse.builder()
                .id(roomId)
                .roomNumber("Room information temporarily unavailable")
                .type(null)
                .pricePerNight(null)
                .available(null)
                .build();
    }
}