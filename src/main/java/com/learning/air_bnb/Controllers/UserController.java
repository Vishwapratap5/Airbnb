package com.learning.air_bnb.Controllers;

import com.learning.air_bnb.DTOs.BookingDTO;
import com.learning.air_bnb.DTOs.ProfileUpdateRequestDTO;
import com.learning.air_bnb.DTOs.UserDTO;
import com.learning.air_bnb.Services.BookingService;
import com.learning.air_bnb.Services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final BookingService bookingService;


    @PatchMapping("/profile")
    public ResponseEntity<Void> updateUserProfile(@RequestBody ProfileUpdateRequestDTO profileUpdateRequest)  {

        userService.updateUserProfile(profileUpdateRequest);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/myBookings")
    public ResponseEntity<List<BookingDTO>> getMyBookings()  {

        List<BookingDTO> bookings=bookingService.getMyBookings();
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/myProfile")
    public ResponseEntity<UserDTO> getMyProfile()  {
        return ResponseEntity.ok(userService.getMyProfile());
    }
}
