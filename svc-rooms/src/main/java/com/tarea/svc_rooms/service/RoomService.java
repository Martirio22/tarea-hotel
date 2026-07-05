package com.tarea.svc_rooms.service;

import java.util.List;

import com.tarea.svc_rooms.dto.AvailabilityResponse;
import com.tarea.svc_rooms.dto.RoomRequest;
import com.tarea.svc_rooms.dto.RoomResponse;

public interface RoomService {

    List<RoomResponse> getAllRooms();

    RoomResponse getRoomById(Long id);

    RoomResponse createRoom(RoomRequest request);

    AvailabilityResponse getRoomAvailability(Long id);

    RoomResponse updateAvailability(Long id, Integer availableRooms);
}