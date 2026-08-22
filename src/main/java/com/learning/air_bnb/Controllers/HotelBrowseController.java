package com.learning.air_bnb.Controllers;

import com.learning.air_bnb.DTOs.HotelDTO;
import com.learning.air_bnb.DTOs.HotelInfoDTO;
import com.learning.air_bnb.DTOs.HotelPriceDTO;
import com.learning.air_bnb.DTOs.HotelSearchRequest;
import com.learning.air_bnb.Services.HotelService;
import com.learning.air_bnb.Services.InventoryService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hotels")
@AllArgsConstructor
public class HotelBrowseController {

    private final InventoryService inventoryService;
    private final HotelService hotelService;

    @GetMapping("/search")
    public ResponseEntity<Page<HotelPriceDTO>> searchHotels(@RequestBody HotelSearchRequest hotelSearchRequest) {

        Page<HotelPriceDTO> page=inventoryService.searchHotels(hotelSearchRequest);
        return new ResponseEntity<>(page, HttpStatus.OK);
    }

    @GetMapping("/{hotelId}/info")
    public ResponseEntity<HotelInfoDTO> getHotelInfo(@PathVariable Long hotelId) {

        return ResponseEntity.ok(hotelService.getHotelInfoById(hotelId));
    }

}
