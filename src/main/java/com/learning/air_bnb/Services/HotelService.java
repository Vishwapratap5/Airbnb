package com.learning.air_bnb.Services;

import com.learning.air_bnb.DTOs.BookingDTO;
import com.learning.air_bnb.DTOs.HotelDTO;
import com.learning.air_bnb.DTOs.HotelInfoDTO;
import com.learning.air_bnb.DTOs.HotelReportDTO;

import java.time.LocalDate;
import java.util.List;

public interface HotelService {
    HotelDTO createNewHotel(HotelDTO hotel);

    HotelDTO getHotelById(Long hotelId);

    List<HotelDTO> getAllHotels();

    HotelDTO updateHotelById(Long hotelId, HotelDTO hotelDTO);

    void  deleteHotelById(Long hotelId);

    void activateHotelById(Long hotelId);

    HotelInfoDTO getHotelInfoById(Long hotelId);

    List<HotelDTO> getCurrentOwnerHotels();

}
