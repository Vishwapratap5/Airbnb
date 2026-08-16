package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelRepository extends JpaRepository<Hotel, Long> {
}