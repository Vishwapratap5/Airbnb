package com.learning.air_bnb.Services;

import com.learning.air_bnb.DTOs.HotelDTO;
import com.learning.air_bnb.Entities.Hotel;

import java.util.List;

public interface HotelService {
    HotelDTO createNewHotel(HotelDTO hotel);

    HotelDTO getHotelById(Long hotelId);

    List<HotelDTO> getAllHotels();

    HotelDTO updateHotelById(Long hotelId, HotelDTO hotelDTO);

    void  deleteHotelById(Long hotelId);

    void activateHotelById(Long hotelId);


}
