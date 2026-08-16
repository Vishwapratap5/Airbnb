package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {
}