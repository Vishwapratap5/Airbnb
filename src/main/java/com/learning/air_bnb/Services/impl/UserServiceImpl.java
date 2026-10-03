package com.learning.air_bnb.Services.impl;

import com.learning.air_bnb.Entities.User;
import com.learning.air_bnb.Repositories.UserRepository;
import com.learning.air_bnb.Services.UserService;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User registerOrUpdateUser(String provider, OidcUser oidcUser) {

        String providerSubject = oidcUser.getSubject();
        String name = oidcUser.getClaimAsString("name");
        String email = oidcUser.getClaimAsString("email");

        Optional<User> existingUser =
                userRepository.findByProviderAndProviderSubject(
                        provider, providerSubject
                );

        if(existingUser.isPresent()) {
            User user = existingUser.get();
            user.setName(name);
            user.setEmail(email);

            return user;
        }

        User newUser = new User();
        newUser.setProvider(provider);
        newUser.setProviderSubject(providerSubject);
        newUser.setName(name);
        newUser.setEmail(email);

        return userRepository.save(newUser);
    }

    @Override
    public Optional<User> findByProviderAndSubject(String provider, String providerSubject) {
        return userRepository.findByProviderAndProviderSubject(
                provider, providerSubject);
    }
}
