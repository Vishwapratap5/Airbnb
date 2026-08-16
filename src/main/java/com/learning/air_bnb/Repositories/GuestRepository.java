package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuestRepository extends JpaRepository<Guest, Long> {
}