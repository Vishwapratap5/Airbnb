package com.learning.air_bnb.Services;

import com.learning.air_bnb.DTOs.BookingDTO;
import com.learning.air_bnb.DTOs.BookingRequestDTO;
import com.learning.air_bnb.DTOs.GuestDTO;
import org.jspecify.annotations.Nullable;

import java.util.List;


public interface BookingService {
     BookingDTO initialiseBooking(BookingRequestDTO bookingRequestDTO);

     BookingDTO addGuests(List<GuestDTO> guests, Long bookingId);
}
