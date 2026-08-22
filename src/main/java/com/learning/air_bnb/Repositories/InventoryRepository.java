package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.Hotel;
import com.learning.air_bnb.Entities.Inventory;
import com.learning.air_bnb.Entities.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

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
                    AND (i.totalCount-i.bookedCount-i.reservedCount)>=:roomsCount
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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
             select  i
             from Inventory i
             where
                    i.room.roomId=:roomId
                    AND i.date BETWEEN :startDate AND :endDate
                    AND i.closed=FALSE
                    AND (i.totalCount-i.bookedCount-i.reservedCount)>=:roomsCount
""")
    List<Inventory> findAndLockAvailableInventory(
           @Param("roomId") Long roomId,
           @Param("startDate")LocalDate startDate,
           @Param("endDate") LocalDate endDate,
           @Param("roomsCount") Integer roomsCount
            );

    List<Inventory> findByHotelAndDateBetween(Hotel hotel, LocalDate startDate, LocalDate endDate);
}