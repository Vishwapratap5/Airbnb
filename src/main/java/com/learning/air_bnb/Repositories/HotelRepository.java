package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.Hotel;
import com.learning.air_bnb.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HotelRepository extends JpaRepository<Hotel, Long> {
    List<Hotel> findByOwner(User user);

    Optional<Hotel> findByHotelId(Long hotelId);
}