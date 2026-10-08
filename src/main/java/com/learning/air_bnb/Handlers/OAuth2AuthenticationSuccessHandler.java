package com.learning.air_bnb.Handlers;


import com.learning.air_bnb.Entities.User;
import com.learning.air_bnb.Security.JwtService;
import com.learning.air_bnb.Security.SessionService;
import com.learning.air_bnb.Services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler
        implements AuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final UserService userService;
    private final SessionService sessionService;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException {

        // 1. Get the authenticated Google user
        OidcUser oidcUser =
                (OidcUser) authentication.getPrincipal();

        // 2. Get provider information
        String provider = "google";
        String providerSubject = oidcUser.getSubject();

        // 3. Find our application User
        User user = userService
                .findByProviderAndSubject(provider, providerSubject)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"));

        // 4. Generate our JWTs
        String accessToken =
                jwtService.generateAccessToken(user);

        String refreshToken =
                jwtService.generateRefreshToken(user);

        // 5. Store refresh token in our custom DB session
        sessionService.createSession(
                user,
                refreshToken
        );

        // Store refresh token in HttpOnly cookie
        ResponseCookie refreshTokenCookie =
                ResponseCookie.from("refreshToken", refreshToken)
                        .httpOnly(true)
                        .secure(false) // true in HTTPS/production
                        .path("/api/v1/auth/refresh")
                        .sameSite("Lax")
                        .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                refreshTokenCookie.toString()
        );

        // 6. Return tokens
        response.setContentType("application/json");

        response.getWriter().write("""
                {
                    "accessToken": "%s"
                }
                """.formatted(accessToken));
    }
}