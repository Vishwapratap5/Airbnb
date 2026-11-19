package com.learning.air_bnb.DTOs;

import com.learning.air_bnb.Entities.Enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ProfileUpdateRequestDTO {

    private String name;
    private LocalDate birthDate;
    private Gender gender;

}
