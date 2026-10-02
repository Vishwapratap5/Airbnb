package com.learning.air_bnb.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;



@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoginResponse {
    private String email;
    private String accessToken;
    private String refreshToken;
}
