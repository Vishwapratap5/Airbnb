package com.learning.air_bnb.Controllers;

import com.learning.air_bnb.DTOs.BookingDTO;
import com.learning.air_bnb.DTOs.HotelDTO;
import com.learning.air_bnb.DTOs.HotelReportDTO;
import com.learning.air_bnb.Services.BookingService;
import com.learning.air_bnb.Services.HotelService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/admin/hotels")
@Slf4j
public class HotelController {

    private final HotelService hotelService;
    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<HotelDTO> createHotel(@RequestBody HotelDTO hotel) {
        HotelDTO hotelDTO = hotelService.createNewHotel(hotel);
        return new ResponseEntity<>(hotelDTO, HttpStatus.CREATED);
    }

    @GetMapping("/{hotelId}")
    public ResponseEntity<HotelDTO> getHotelById(@PathVariable("hotelId") long id) {
        HotelDTO hotelDTO = hotelService.getHotelById(id);
        return new ResponseEntity<>(hotelDTO, HttpStatus.OK);
    }

    @GetMapping("/")
    public ResponseEntity<List<HotelDTO>> getAllHotels() {
        List<HotelDTO> hotels=hotelService.getAllHotels();
        return new ResponseEntity<>(hotels, HttpStatus.OK);
    }

    @PutMapping("/{hotelId}")
    public ResponseEntity<HotelDTO> updateHotelById(@PathVariable("hotelId") long id,@RequestBody HotelDTO hotelDTO) {
        HotelDTO hotel=hotelService.updateHotelById(id,hotelDTO);
        return new ResponseEntity<>(hotel, HttpStatus.OK);
    }

    @DeleteMapping("/{hotelId}")
    public ResponseEntity<Boolean> deleteHotelById(@PathVariable("hotelId") long id) {
        hotelService.deleteHotelById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{hotelId}/activate")
    public ResponseEntity<String> updateHotelActiveStatusById(@PathVariable("hotelId") long id,
                                                              @RequestParam(value = "status",required = false,defaultValue ="active")  String status) {
        hotelService.activateHotelById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/myHotels")
    public ResponseEntity<List<HotelDTO>> getCurrentOwnerHotels() {
        List<HotelDTO> hotels=hotelService.getCurrentOwnerHotels();
        return new ResponseEntity<>(hotels, HttpStatus.OK);
    }

    @GetMapping("/{hotelId}/bookings")
    public ResponseEntity<List<BookingDTO>> getAllBookingsByHotelId(@PathVariable("hotelId") long id) {
        List<BookingDTO> bookings=bookingService.getAllBookingsByHotelId(id);
        return new ResponseEntity<>(bookings, HttpStatus.OK);
    }


    @GetMapping("/{hotelId}/reports")
    public ResponseEntity<HotelReportDTO> getHotelReport(@PathVariable("hotelId") long id,
                                                         @RequestParam(value = "startDate",required = false)LocalDate startDate,
                                                         @RequestParam(value = "endDate",required = false) LocalDate endDate) {

        if(startDate==null) {
            startDate = LocalDate.now().minusMonths(1);
        }else if(endDate==null) {
            endDate = LocalDate.now();
        }
        HotelReportDTO hotelReport=bookingService.getHotelReport(id,startDate,endDate);
        return new ResponseEntity<>(hotelReport, HttpStatus.OK);
    }

}
