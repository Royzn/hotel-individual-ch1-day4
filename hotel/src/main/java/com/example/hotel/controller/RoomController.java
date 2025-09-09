package com.example.hotel.controller;

import com.example.hotel.dto.room.CreateRoomRequest;
import com.example.hotel.dto.room.CreateRoomResponse;
import com.example.hotel.dto.room.RoomResponse;
import com.example.hotel.entity.Room;
import com.example.hotel.repository.RoomRepository;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/room")
public class RoomController {
    private final RoomRepository roomRepository;

    public RoomController(RoomRepository roomRepository){
        this.roomRepository = roomRepository;
    }

    @GetMapping
    public ResponseEntity<List<RoomResponse>> getAll(){
        List<Room> roomList = roomRepository.findAll();
        List<RoomResponse> roomResponseList = roomList.stream()
                .map(room -> RoomResponse.builder().roomId(room.getRoomId()).roomName(room.getRoomName()).availability(room.isAvailable()).build())
                .toList();
        return ResponseEntity.ok(roomResponseList);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CreateRoomResponse> createRoom(@Valid @RequestBody CreateRoomRequest createRoomRequest){
        Room r = Room.builder()
                .roomName(createRoomRequest.getRoomName())
                .isAvailable(true)
                .createdAt(LocalDate.now())
                .build();

        Room savedRoom = roomRepository.save(r);

        return ResponseEntity.ok(CreateRoomResponse.builder()
                        .roomId(savedRoom.getRoomId())
                        .roomName(savedRoom.getRoomName())
                .build());
    }

}
