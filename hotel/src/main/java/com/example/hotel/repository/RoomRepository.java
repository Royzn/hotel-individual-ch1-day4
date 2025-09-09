package com.example.hotel.repository;

import com.example.hotel.entity.Booking;
import com.example.hotel.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    @Query("SELECT r FROM FROM Room r WHERE r.roomId = :roomId")
    Optional<Room> findRoomDetailById(@Param("roomId") Long id);

}
