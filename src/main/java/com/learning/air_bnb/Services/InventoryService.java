package com.learning.air_bnb.Services;

import com.learning.air_bnb.DTOs.*;
import com.learning.air_bnb.Entities.Room;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;

import java.util.List;

public interface InventoryService {

    void initializeRoomForYEAR(Room room);
    void deleteAllInventories(Room room);

    Page<HotelPriceDTO> searchHotels(HotelSearchRequest hotelSearchRequest);

    @Nullable List<InventoryDTO> getAllInventoryByRoomId(Long roomId);

    void updateInventory(Long roomId, UpdateInventoryRequestDTO updateInventoryRequestDTO);
}
