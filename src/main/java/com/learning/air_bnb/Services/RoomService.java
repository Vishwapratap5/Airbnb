package com.learning.air_bnb.Services;

import com.learning.air_bnb.DTOs.HotelDTO;
import com.learning.air_bnb.DTOs.RoomDTO;

import java.util.List;

public interface RoomService {

    RoomDTO createNewRoom(Long hotelId,RoomDTO hotel);

    RoomDTO getHotelRoomById(Long roomId);

    List<RoomDTO> getAllHotelRooms(Long hotelId);

    void  deleteHotelRoomById(Long roomId);

    RoomDTO updateRoomById(Long hotelId, Long roomId, RoomDTO room);
}
