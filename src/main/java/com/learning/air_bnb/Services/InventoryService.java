package com.learning.air_bnb.Services;

import com.learning.air_bnb.DTOs.HotelDTO;
import com.learning.air_bnb.DTOs.HotelPriceDTO;
import com.learning.air_bnb.DTOs.HotelSearchRequest;
import com.learning.air_bnb.Entities.Room;
import org.springframework.data.domain.Page;

public interface InventoryService {

    void initializeRoomForYEAR(Room room);
    void deleteAllInventories(Room room);

    Page<HotelPriceDTO> searchHotels(HotelSearchRequest hotelSearchRequest);
}
