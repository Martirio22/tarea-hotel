package com.tarea.svc_rooms.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tarea.svc_rooms.dto.AvailabilityResponse;
import com.tarea.svc_rooms.dto.RoomRequest;
import com.tarea.svc_rooms.dto.RoomResponse;
import com.tarea.svc_rooms.service.RoomService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/rooms")
@RequiredArgsConstructor
@Slf4j
@Validated
public class RoomController {

    private final RoomService roomService;

    @GetMapping
    public ResponseEntity<List<RoomResponse>> getAllRooms() {
        log.info("GET /api/v1/rooms - Getting all rooms");

        return ResponseEntity.ok(roomService.getAllRooms());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomResponse> getRoomById(@PathVariable Long id) {
        log.info("GET /api/v1/rooms/{} - Getting room by id", id);

        return ResponseEntity.ok(roomService.getRoomById(id));
    }

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody RoomRequest request) {
        log.info("POST /api/v1/rooms - Creating room with number: {}", request.getRoomNumber());

        RoomResponse createdRoom = roomService.createRoom(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdRoom);
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponse> getRoomAvailability(@PathVariable Long id) {
        log.info("GET /api/v1/rooms/{}/availability - Getting room availability", id);

        return ResponseEntity.ok(roomService.getRoomAvailability(id));
    }

    @PatchMapping("/{id}/availability")
    public ResponseEntity<RoomResponse> updateAvailability(
            @PathVariable Long id,
            @RequestParam
            @Min(value = 0, message = "Available rooms must be equal or greater than zero")
            Integer availableRooms) {

        log.info("PATCH /api/v1/rooms/{}/availability - New available rooms: {}", id, availableRooms);

        return ResponseEntity.ok(roomService.updateAvailability(id, availableRooms));
    }
}