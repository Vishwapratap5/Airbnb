package com.learning.air_bnb.Services;

import com.learning.air_bnb.Entities.Room;

public interface InventoryService {

    void initializeRoomForYEAR(Room room);
    void deleteFutureInventories(Room room);
}
