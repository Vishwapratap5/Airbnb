package com.learning.air_bnb.DTOs;

import com.learning.air_bnb.Entities.Enums.BookingStatus;
import com.learning.air_bnb.Entities.Hotel;
import com.learning.air_bnb.Entities.Room;
import com.learning.air_bnb.Entities.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class BookingDTO {

    private Long bookingId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;;
    private Integer roomCount;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private BookingStatus bookingStatus;
    private Set<GuestDTO> guests;
    private BigDecimal amount;
}
