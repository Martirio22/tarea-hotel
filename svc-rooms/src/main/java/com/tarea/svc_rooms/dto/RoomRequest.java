package com.tarea.svc_rooms.dto;

import com.tarea.svc_rooms.model.RoomType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomRequest {

    @NotBlank(message = "Room number is required")
    @Size(max = 20, message = "Room number cannot exceed 20 characters")
    private String roomNumber;

    @NotNull(message = "Room type is required")
    private RoomType type;

    @NotNull(message = "Price per night is required")
    @DecimalMin(value = "0.01", message = "Price per night must be greater than zero")
    private Double pricePerNight;

    @NotNull(message = "Total capacity is required")
    @Min(value = 0, message = "Total capacity must be equal or greater than zero")
    private Integer totalCapacity;

    @NotNull(message = "Available rooms is required")
    @Min(value = 0, message = "Available rooms must be equal or greater than zero")
    private Integer availableRooms;

    @Min(value = 0, message = "Floor must be equal or greater than zero")
    private Integer floor;

    @Size(max = 300, message = "Description cannot exceed 300 characters")
    private String description;
}