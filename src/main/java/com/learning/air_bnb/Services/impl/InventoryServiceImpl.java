package com.learning.air_bnb.Services.impl;

import com.learning.air_bnb.DTOs.HotelDTO;
import com.learning.air_bnb.DTOs.HotelPriceDTO;
import com.learning.air_bnb.DTOs.HotelSearchRequest;
import com.learning.air_bnb.Entities.Hotel;
import com.learning.air_bnb.Entities.Inventory;
import com.learning.air_bnb.Entities.Room;
import com.learning.air_bnb.Repositories.HotelMinPriceRepository;
import com.learning.air_bnb.Repositories.InventoryRepository;
import com.learning.air_bnb.Services.InventoryService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@AllArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ModelMapper modelMapper;
    private final HotelMinPriceRepository  hotelMinPriceRepository;

    @Override
    public void initializeRoomForYEAR(Room room) {
        LocalDate today=LocalDate.now();
        LocalDate endDate=today.plusYears(1);

        for(;!today.isAfter(endDate);today=today.plusDays(1)){
            Inventory inventory=Inventory.builder()
                    .hotel(room.getHotel())
                    .room(room)
                    .bookedCount(0)
                    .reservedCount(0)
                    .city(room.getHotel().getCity())
                    .price(room.getBasePrice())
                    .date(today)
                    .surgeFactor(BigDecimal.ONE)
                    .totalCount(room.getTotalCount())
                    .closed(false)
                    .build();
            inventoryRepository.save(inventory);
        }
    }

    @Override
    public void deleteAllInventories(Room room) {
        inventoryRepository.deleteByRoom(room);
    }

    @Override
    public Page<HotelPriceDTO> searchHotels(HotelSearchRequest hotelSearchRequest) {
        Pageable pageable=PageRequest.of(hotelSearchRequest.getPage()-1, hotelSearchRequest.getPageSize());

        long dayCount= ChronoUnit.DAYS.between(hotelSearchRequest.getStartDate(),
                hotelSearchRequest.getEndDate())+1;

        //Logic for 90-days

        return hotelMinPriceRepository.findHotelWithAvailableInventory(
                hotelSearchRequest.getCity(),
                hotelSearchRequest.getStartDate(),
                hotelSearchRequest.getEndDate(),
                hotelSearchRequest.getRoomCount(),
                dayCount,
                pageable
        );
    }
}
