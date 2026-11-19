package com.learning.air_bnb.Services;

import com.learning.air_bnb.DTOs.BookingDTO;
import com.learning.air_bnb.DTOs.ProfileUpdateRequestDTO;
import com.learning.air_bnb.DTOs.UserDTO;
import com.learning.air_bnb.Entities.User;
import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User registerOrUpdateUser(String provider, OidcUser oidcUser);
    Optional<User> findByProviderAndSubject(String provider, String providerSubject);

    void updateUserProfile(ProfileUpdateRequestDTO profileUpdateRequest);


    UserDTO getMyProfile();
}
