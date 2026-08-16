package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.Inventory;
import com.learning.air_bnb.Entities.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Date;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    void deleteByDateAfterAndRoom(LocalDate date, Room room);
}