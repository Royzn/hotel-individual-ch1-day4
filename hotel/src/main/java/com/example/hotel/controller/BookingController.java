package com.example.hotel.controller;

import com.example.hotel.dto.booking.CreateBookingRequest;
import com.example.hotel.dto.booking.CreateRoomResponse;
import com.example.hotel.dto.booking.GetBookingDetailResponse;
import com.example.hotel.entity.Booking;
import com.example.hotel.entity.Room;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.RoomRepository;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/booking")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    public BookingController(BookingRepository bookingRepository, RoomRepository roomRepository){
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    @GetMapping
    public ResponseEntity<List<GetBookingDetailResponse>> getAll(){
        List<Booking> bookings = bookingRepository.findAll();
        List<Long> roomIds = bookings.stream().map(Booking::getRoomId).toList();
        List<Room> usedRooms = roomRepository.findAllById(roomIds);
        Map<Long, Room> roomMap = usedRooms.stream().collect(Collectors.toMap(Room::getRoomId, Function.identity()));
        List<GetBookingDetailResponse> responses = bookings.stream()
                .map(booking -> {
                    Room r = roomMap.get(booking.getRoomId());
                    if (r == null) return null;

                    return GetBookingDetailResponse.builder()
                            .bookingId(booking.getBookingId())
                            .checkIn(booking.getCheckIn())
                            .checkOut(booking.getCheckOut())
                            .customerName(booking.getCustomerName())
                            .roomId(r.getRoomId())
                            .roomName(r.getRoomName())
                            .build();
                })
                .filter(Objects::nonNull)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GetBookingDetailResponse> getBookingDetail(@PathVariable Long id){
        Booking b = bookingRepository.findBookingDetailById(id).orElse(null);
        if(b == null) return ResponseEntity.notFound().build();

        Room r = roomRepository.findRoomDetailById(b.getRoomId()).orElse(null);

        if(r == null) return ResponseEntity.noContent().build();

        return ResponseEntity.ok(
                GetBookingDetailResponse.builder()
                        .bookingId(b.getBookingId())
                        .checkIn(b.getCheckIn())
                        .checkOut(b.getCheckOut())
                        .customerName(b.getCustomerName())
                        .roomId(r.getRoomId())
                        .roomName(r.getRoomName())
                        .build()
        );
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CreateRoomResponse> createBooking(@Valid @RequestBody CreateBookingRequest createBookingRequest){
        Room r = roomRepository.findById(createBookingRequest.getRoomId()).orElse(null);

        if(r == null) return ResponseEntity.badRequest().build();
        if(!r.isAvailable()) return ResponseEntity.badRequest().build();

        if(!createBookingRequest.getCheckIn().isBefore(createBookingRequest.getCheckOut())){
            return ResponseEntity.badRequest().build();
        }

        Booking b = Booking
                .builder()
                .customerName(createBookingRequest.getCustomerName())
                .checkIn(createBookingRequest.getCheckIn())
                .checkOut(createBookingRequest.getCheckOut())
                .roomId(createBookingRequest.getRoomId())
                .createdAt(LocalDate.now())
                .build();

        Booking savedBooking = bookingRepository.save(b);
        r.setAvailable(false);
        roomRepository.save(r);

        return ResponseEntity.ok(CreateRoomResponse
                .builder()
                .bookingId(savedBooking.getBookingId())
                .customerName(savedBooking.getCustomerName())
                .checkIn(savedBooking.getCheckIn())
                .checkOut(savedBooking.getCheckOut())
                .roomId(savedBooking.getRoomId())
                .build());
    }
}
