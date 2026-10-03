package com.learning.air_bnb.Services;

import com.learning.air_bnb.Entities.User;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.Optional;

public interface UserService {

    User registerOrUpdateUser(String provider, OidcUser oidcUser);
    Optional<User> findByProviderAndSubject(String provider, String providerSubject);
}
