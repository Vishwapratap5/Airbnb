package com.learning.air_bnb.Controllers;

import com.learning.air_bnb.DTOs.BookingDTO;
import com.learning.air_bnb.DTOs.BookingRequestDTO;
import com.learning.air_bnb.DTOs.GuestDTO;
import com.learning.air_bnb.Services.BookingService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bookings")
@AllArgsConstructor
public class HotelBookingController {

    private final BookingService bookingService;

    @PostMapping("/init")
    public ResponseEntity<BookingDTO> initialiseBooking(@RequestBody BookingRequestDTO bookingRequestDTO) {

        return ResponseEntity.ok(bookingService.initialiseBooking(bookingRequestDTO));
    }

    @PostMapping("/{bookingId}/addGuests")
    public ResponseEntity<BookingDTO> addGuests(@RequestBody List<GuestDTO> guests, @PathVariable("bookingId") Long bookingId) {
        return ResponseEntity.ok(bookingService.addGuests(guests,bookingId));
    }

    @PostMapping("/{bookingId}/payments")
    public ResponseEntity<Map<String,String>>initiatePayment(@PathVariable("bookingId") Long bookingId) {
        String sessionURL= bookingService.initiatePayment(bookingId);
        return ResponseEntity.ok(Map.of("sessionURL",sessionURL));
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(@PathVariable("bookingId") Long bookingId) {
        bookingService.cancelBooking(bookingId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{bookingId}/status")
    public ResponseEntity<Map<String,String>> getBookingStatus(@PathVariable("bookingId") Long bookingId) {

        return ResponseEntity.ok(Map.of("Status: ",bookingService.getBookingStatus(bookingId)));
    }



}
