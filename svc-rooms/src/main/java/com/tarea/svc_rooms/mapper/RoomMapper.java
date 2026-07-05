package com.tarea.svc_rooms.mapper;

import org.springframework.stereotype.Component;

import com.tarea.svc_rooms.dto.AvailabilityResponse;
import com.tarea.svc_rooms.dto.RoomRequest;
import com.tarea.svc_rooms.dto.RoomResponse;
import com.tarea.svc_rooms.model.Room;

@Component
public class RoomMapper {

    public Room toEntity(RoomRequest request) {
        return Room.builder()
                .roomNumber(request.getRoomNumber())
                .type(request.getType())
                .pricePerNight(request.getPricePerNight())
                .totalCapacity(request.getTotalCapacity())
                .availableRooms(request.getAvailableRooms())
                .floor(request.getFloor())
                .description(request.getDescription())
                .build();
    }

    public RoomResponse toResponse(Room room) {
        return RoomResponse.builder()
                .id(room.getId())
                .roomNumber(room.getRoomNumber())
                .type(room.getType())
                .pricePerNight(room.getPricePerNight())
                .totalCapacity(room.getTotalCapacity())
                .availableRooms(room.getAvailableRooms())
                .floor(room.getFloor())
                .description(room.getDescription())
                .available(room.getAvailableRooms() != null && room.getAvailableRooms() > 0)
                .build();
    }

    public AvailabilityResponse toAvailabilityResponse(Room room) {
        return AvailabilityResponse.builder()
                .roomId(room.getId())
                .available(room.getAvailableRooms() != null && room.getAvailableRooms() > 0)
                .availableRooms(room.getAvailableRooms())
                .build();
    }

    public void updateEntityFromRequest(RoomRequest request, Room room) {
        room.setRoomNumber(request.getRoomNumber());
        room.setType(request.getType());
        room.setPricePerNight(request.getPricePerNight());
        room.setTotalCapacity(request.getTotalCapacity());
        room.setAvailableRooms(request.getAvailableRooms());
        room.setFloor(request.getFloor());
        room.setDescription(request.getDescription());
    }
}