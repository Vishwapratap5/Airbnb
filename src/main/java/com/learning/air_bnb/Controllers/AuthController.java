package com.learning.air_bnb.Controllers;

import com.learning.air_bnb.DTOs.LoginRequest;
import com.learning.air_bnb.DTOs.LoginResponse;
import com.learning.air_bnb.DTOs.SignupRequest;
import com.learning.air_bnb.Security.AuthService;
import com.learning.air_bnb.Security.JwtService;
import com.nimbusds.oauth2.sdk.RefreshTokenGrant;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private PasswordEncoder passwordEncoder;

    public AuthController(
            AuthService authService,
            JwtService jwtService) {

        this.authService = authService;
        this.jwtService = jwtService;
    }


    @PostMapping("/signup")
    public ResponseEntity<String> signup(
            @RequestBody SignupRequest request) {

        authService.signup(request);

        return ResponseEntity.ok(
                "User registered successfully"
        );
    }

    // ---------------- LOGIN ----------------

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request,HttpServletResponse response1) {


        LoginResponse response = authService.login(request);
        String accessToken =response.getAccessToken();
        String refreshToken =response.getRefreshToken();


        ResponseCookie refreshCookie =
                ResponseCookie.from(
                                "refreshToken",
                               refreshToken
                        )
                        .httpOnly(true)
                        .secure(true)
                        .sameSite("Strict")
                        .path("/auth/refresh")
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
        String email= SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(
                new LoginResponse(newAccessToken,refreshToken,email)
        );
    }

}
