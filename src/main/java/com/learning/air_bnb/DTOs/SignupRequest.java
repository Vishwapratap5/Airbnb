package com.learning.air_bnb.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SignupRequest {
    @NotEmpty
    private String name;
    @Email
    private String email;
    @NotEmpty
    private String password;
}
