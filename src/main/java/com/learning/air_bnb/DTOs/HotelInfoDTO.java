package com.learning.air_bnb.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@AllArgsConstructor
@Data
public class HotelInfoDTO {
    private HotelDTO hotel;
    private List<RoomDTO> rooms;
}
