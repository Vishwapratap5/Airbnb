package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.Hotel;
import com.learning.air_bnb.Entities.Inventory;
import com.learning.air_bnb.Entities.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    void deleteByRoom(Room room);


    @Query(
            """
                select distinct i.hotel
                from Inventory i
                where
                    i.city=:city
                    AND i.date BETWEEN :startDate AND :endDate
                    AND i.closed=FALSE
                    AND (i.totalCount-i.bookedCount)>=:roomsCount
                GROUP BY i.hotel,i.room
                HAVING COUNT(i.date)=:dateCount
            """
    )
    Page<Hotel> findHotelWithAvailableInventory(
            @Param("city") String city,
            @Param("startDate")LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") long dateCount,
            Pageable pageable
            );
}