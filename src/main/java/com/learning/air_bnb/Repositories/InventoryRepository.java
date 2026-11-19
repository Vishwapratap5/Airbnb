package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.Hotel;
import com.learning.air_bnb.Entities.Inventory;
import com.learning.air_bnb.Entities.Room;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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



    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
             select  i
             from Inventory i
             where
                    i.room.roomId=:roomId
                    AND i.date BETWEEN :startDate AND :endDate
                    AND i.closed=FALSE
                    AND (i.totalCount-i.bookedCount)>=:roomsCount
""")
    List<Inventory> findAndLockReservedInventory(
            @Param("roomId") Long roomId,
            @Param("startDate")LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount
    );

    @Modifying
    @Transactional
    @Query("""
    UPDATE Inventory i
    SET i.reservedCount = i.reservedCount + :roomCount
    WHERE i.room.roomId = :roomId
    AND (i.totalCount-i.bookedCount-i.reservedCount)>=:roomCount
    AND i.date BETWEEN :startDate AND :endDate
    AND i.closed = FALSE
    """)
    int initBooking(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomCount") Integer roomCount
    );

    @Modifying
    @Transactional
    @Query("""
    UPDATE Inventory i
    SET i.reservedCount = i.reservedCount - :roomCount,
        i.bookedCount = i.bookedCount + :roomCount
    WHERE i.room.roomId = :roomId
    AND i.date BETWEEN :startDate AND :endDate
    AND i.closed = FALSE
    AND i.reservedCount >= :roomCount
    """)
    int confirmBooking(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomCount") Integer roomCount
    );



    @Modifying
    @Transactional
    @Query("""
    UPDATE Inventory i
    SET i.bookedCount = i.bookedCount - :roomCount
    WHERE i.room.roomId = :roomId
    AND (i.bookedCount)>=:roomCount
    AND i.date BETWEEN :startDate AND :endDate
    AND i.closed = FALSE
    """)
    int cancelBooking(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomCount") Integer roomCount
    );


    List<Inventory> findByHotelAndDateBetween(Hotel hotel, LocalDate startDate, LocalDate endDate);


    List<Inventory> findByRoomOrderByDate(Room room);



    @Query("""
    SELECT i FROM Inventory i
    WHERE i.room.roomId = :roomId
    AND i.date BETWEEN :startDate AND :endDate
    """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    int getInventoryAndLockBeforeUpdate(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );


    @Modifying
    @Transactional
    @Query("""
    UPDATE Inventory i
    SET i.surgeFactor = :surgeFactor,
        i.closed=:closed
    WHERE i.room.roomId = :roomId
    AND i.date BETWEEN :startDate AND :endDate
    """)
    int updateInventory(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("surgeFactor") BigDecimal surgeFactor,
            @Param("closed") Boolean closed
    );

}