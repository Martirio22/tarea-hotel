package com.tarea.svc_reservations.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tarea.svc_reservations.model.Reservation;
import com.tarea.svc_reservations.model.ReservationStatus;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByGuestEmailAndRoomIdAndStatus(
            String guestEmail,
            Long roomId,
            ReservationStatus status
    );

    List<Reservation> findByGuestEmail(String guestEmail);
}