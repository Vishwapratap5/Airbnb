package com.learning.air_bnb.Controllers;

import com.learning.air_bnb.Entities.User;
import com.learning.air_bnb.Services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/demo")
@AllArgsConstructor
public class DemoController {


    private UserService userService;

    @GetMapping("/home")
    public String home() {
        return """
            Public Home

            Login Using : localhost:8080/oauth2/authorization/google
            """;
    }

    @GetMapping("/profile")
    public Map<String, Object> profile(
            @AuthenticationPrincipal OidcUser oidcUser) {

        User user = userService.findByProviderAndSubject(
                        "google", oidcUser.getSubject())
                .orElseThrow();

        Map<String, Object> response =
                new HashMap<>();

        response.put(
                "internalUserId",
                user.getUserId()
        );

        response.put(
                "provider",
                user.getProvider()
        );

        response.put(
                "subject",
                oidcUser.getSubject()
        );

        response.put(
                "name",
                oidcUser.getClaimAsString("name")
        );

        response.put(
                "email",
                oidcUser.getClaimAsString("email")
        );

        return response;
    }
}
