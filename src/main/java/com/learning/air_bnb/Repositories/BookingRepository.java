package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}