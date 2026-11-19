package com.learning.air_bnb.Controllers;

import com.learning.air_bnb.DTOs.LoginRequest;
import com.learning.air_bnb.DTOs.LoginResponse;
import com.learning.air_bnb.DTOs.SignupRequest;
import com.learning.air_bnb.DTOs.UserDTO;
import com.learning.air_bnb.Security.AuthService;
import com.learning.air_bnb.Security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    @PostMapping("/signup")
    public ResponseEntity<UserDTO> signup(@Valid @RequestBody SignupRequest request) {

        UserDTO userDTO=authService.signup(request);

        return ResponseEntity.ok(userDTO);
    }

    // ---------------- LOGIN ----------------

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request,
            HttpServletResponse response1) {

        LoginResponse response = authService.login(request);

        String accessToken =response.getAccessToken();
        String refreshToken =response.getRefreshToken();


        ResponseCookie refreshCookie =
                ResponseCookie.from(
                                "refreshToken",
                               refreshToken
                        )
                        .httpOnly(true)
                        .secure(false)
                        .sameSite("Strict")
                        .path("/api/v1/auth/refresh")
                        .maxAge(Duration.ofDays(7))
                        .build();

        response1.addHeader(
                HttpHeaders.SET_COOKIE,
                refreshCookie.toString()
        );

        String email = response.getEmail();
        return ResponseEntity.ok(
                new LoginResponse(email,accessToken,refreshToken)
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @CookieValue(
                    name = "refreshToken",
                    required = false
            )
            String refreshToken) {

        if (refreshToken == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        String newAccessToken = authService.refreshAccessToken(refreshToken);
        String email= jwtService.extractUsername(newAccessToken);
        return ResponseEntity.ok(
                new LoginResponse(email,newAccessToken,refreshToken)
        );
    }

}
