package com.learning.air_bnb.DTOs;

import com.learning.air_bnb.Entities.Enums.Gender;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@RequiredArgsConstructor
@Getter
@Setter
public class UserDTO {
    private String name;
    private String email;
    private Long userId;
    private Gender gender;
    private LocalDate birthDate;
}
