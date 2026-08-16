package com.learning.air_bnb.DTOs;


import com.learning.air_bnb.Entities.Photo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomDTO {

    private Long roomId;

    private String roomType;

    private Integer totalCount;

    private Integer capacity;

    private BigDecimal basePrice;

    private List<String> amenities;

    private List<Photo> photos;

}
