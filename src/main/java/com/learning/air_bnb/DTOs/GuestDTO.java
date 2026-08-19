package com.learning.air_bnb.DTOs;

import com.learning.air_bnb.Entities.Enums.Gender;
import com.learning.air_bnb.Entities.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GuestDTO {
    private Long guestId;
    private User user;
    private String name;
    private LocalDate createdAt;
    private Gender gender;
    private Integer age;
}
