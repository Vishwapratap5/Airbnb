package com.learning.air_bnb.Controllers;

import com.learning.air_bnb.DTOs.HotelDTO;
import com.learning.air_bnb.Services.HotelService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/admin/hotels")
@Slf4j
public class HotelController {

    private final HotelService hotelService;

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

}
