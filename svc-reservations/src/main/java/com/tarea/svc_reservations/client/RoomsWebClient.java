package com.tarea.svc_reservations.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.tarea.svc_reservations.dto.RoomResponse;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RoomsWebClient {

    private final WebClient webClient;

    public RoomsWebClient(
            WebClient.Builder webClientBuilder,
            @Value("${rooms.service.url}") String roomsServiceUrl) {

        this.webClient = webClientBuilder
                .baseUrl(roomsServiceUrl)
                .build();
    }

    @CircuitBreaker(name = "roomsService", fallbackMethod = "getRoomByIdFallback")
    @Retry(name = "roomsService")
    public RoomResponse getRoomById(Long roomId) {
        log.info("Calling svc-rooms with WebClient to get room id: {}", roomId);

        return webClient
                .get()
                .uri("/api/v1/rooms/{id}", roomId)
                .retrieve()
                .bodyToMono(RoomResponse.class)
                .block();
    }

    public RoomResponse getRoomByIdFallback(Long roomId, Throwable throwable) {
        log.warn("Fallback WebClient room info for room id: {} - Error: {}",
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