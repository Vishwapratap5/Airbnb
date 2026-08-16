package com.learning.air_bnb.DTOs;

import com.learning.air_bnb.Entities.HotelContactInfo;
import com.learning.air_bnb.Entities.Photo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HotelDTO {


    private Long hotelId;

    private String name;

    private String city;

    private Boolean  active;

    private HotelContactInfo contactInfo;

    private List<String> amenities;

    private List<Photo> photos;

}
