package com.learning.air_bnb.Services;

import com.learning.air_bnb.DTOs.BookingDTO;
import com.learning.air_bnb.DTOs.BookingRequestDTO;
import com.learning.air_bnb.DTOs.GuestDTO;
import com.learning.air_bnb.DTOs.HotelReportDTO;
import com.stripe.model.Event;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;


public interface BookingService {
     BookingDTO initialiseBooking(BookingRequestDTO bookingRequestDTO);

     BookingDTO addGuests(List<GuestDTO> guests, Long bookingId);

    String initiatePayment(Long bookingId);

    void capturePayment(Event event);

    void cancelBooking(Long bookingId);

    String getBookingStatus(Long bookingId);

    List<BookingDTO> getAllBookingsByHotelId(long id);

    HotelReportDTO getHotelReport(long id, LocalDate startDate, LocalDate endDate);


    List<BookingDTO> getMyBookings();
}
