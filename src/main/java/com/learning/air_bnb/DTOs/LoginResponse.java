package com.learning.air_bnb.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoginResponse {
    private String email;
    private String accessToken;

    @JsonIgnore
    private String refreshToken;
}
