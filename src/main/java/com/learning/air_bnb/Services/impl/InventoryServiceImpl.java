package com.learning.air_bnb.Services.impl;

import com.learning.air_bnb.Entities.Inventory;
import com.learning.air_bnb.Entities.Room;
import com.learning.air_bnb.Repositories.InventoryRepository;
import com.learning.air_bnb.Repositories.RoomRepository;
import com.learning.air_bnb.Services.InventoryService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@AllArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;


    @Override
    public void initializeRoomForYEAR(Room room) {
        LocalDate today=LocalDate.now();
        LocalDate endDate=today.plusYears(1);

        for(;!today.isAfter(endDate);today=today.plusDays(1)){
            Inventory inventory=Inventory.builder()
                    .hotel(room.getHotel())
                    .room(room)
                    .bookedCount(0)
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
    public void deleteFutureInventories(Room room) {
        LocalDate today=LocalDate.now();
        inventoryRepository.deleteByDateAfterAndRoom(today,room);
    }
}
