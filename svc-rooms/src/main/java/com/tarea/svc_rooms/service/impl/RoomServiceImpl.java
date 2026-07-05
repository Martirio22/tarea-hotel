package com.tarea.svc_rooms.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tarea.svc_rooms.dto.AvailabilityResponse;
import com.tarea.svc_rooms.dto.RoomRequest;
import com.tarea.svc_rooms.dto.RoomResponse;
import com.tarea.svc_rooms.exception.BusinessRuleException;
import com.tarea.svc_rooms.exception.DuplicateResourceException;
import com.tarea.svc_rooms.exception.ResourceNotFoundException;
import com.tarea.svc_rooms.mapper.RoomMapper;
import com.tarea.svc_rooms.model.Room;
import com.tarea.svc_rooms.repository.RoomRepository;
import com.tarea.svc_rooms.service.RoomService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final RoomMapper roomMapper;

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponse> getAllRooms() {
        log.info("Getting all rooms");

        return roomRepository.findAll()
                .stream()
                .map(roomMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponse getRoomById(Long id) {
        log.info("Getting room with id: {}", id);

        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room not found with id: " + id
                ));

        return roomMapper.toResponse(room);
    }

    @Override
    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        log.info("Creating room with number: {}", request.getRoomNumber());

        if (roomRepository.existsByRoomNumber(request.getRoomNumber())) {
            throw new DuplicateResourceException(
                    "Room number already exists: " + request.getRoomNumber()
            );
        }

        validateAvailability(request.getAvailableRooms(), request.getTotalCapacity());

        Room room = roomMapper.toEntity(request);

        Room savedRoom = roomRepository.save(room);

        log.info("Room created successfully with id: {}", savedRoom.getId());

        return roomMapper.toResponse(savedRoom);
    }

    @Override
    @Transactional(readOnly = true)
    public AvailabilityResponse getRoomAvailability(Long id) {
        log.info("Getting availability for room with id: {}", id);

        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room not found with id: " + id
                ));

        return roomMapper.toAvailabilityResponse(room);
    }

    @Override
    @Transactional
    public RoomResponse updateAvailability(Long id, Integer availableRooms) {
        log.info("Updating availability for room id: {}, new available rooms: {}", id, availableRooms);

        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Room not found with id: " + id
                ));

        validateAvailability(availableRooms, room.getTotalCapacity());

        room.setAvailableRooms(availableRooms);

        Room updatedRoom = roomRepository.save(room);

        log.info("Room availability updated successfully for id: {}", id);

        return roomMapper.toResponse(updatedRoom);
    }

    private void validateAvailability(Integer availableRooms, Integer totalCapacity) {
        if (availableRooms < 0) {
            throw new BusinessRuleException(
                    "Available rooms cannot be negative"
            );
        }

        if (availableRooms > totalCapacity) {
            throw new BusinessRuleException(
                    "Available rooms (" + availableRooms +
                            ") cannot exceed total capacity (" + totalCapacity + ")"
            );
        }
    }
}