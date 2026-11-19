package com.learning.air_bnb.Services.impl;

import com.learning.air_bnb.DTOs.BookingDTO;
import com.learning.air_bnb.DTOs.ProfileUpdateRequestDTO;
import com.learning.air_bnb.DTOs.UserDTO;
import com.learning.air_bnb.Entities.Enums.Role;
import com.learning.air_bnb.Entities.User;
import com.learning.air_bnb.Repositories.UserRepository;
import com.learning.air_bnb.Services.CurrentUserService;
import com.learning.air_bnb.Services.UserService;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final ModelMapper modelMapper;

    public UserServiceImpl(UserRepository userRepository, CurrentUserService currentUserService, ModelMapper modelMapper) {
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.modelMapper = modelMapper;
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
        newUser.setRoles(Set.of(Role.GUEST));
        return userRepository.save(newUser);
    }

    @Override
    public Optional<User> findByProviderAndSubject(String provider, String providerSubject) {
        return userRepository.findByProviderAndProviderSubject(
                provider, providerSubject);
    }

    @Override
    public void updateUserProfile(ProfileUpdateRequestDTO profileUpdateRequest) {
        User user=currentUserService.getCurrentUser();

        if(profileUpdateRequest.getBirthDate()!=null) {
            user.setBirthDate(profileUpdateRequest.getBirthDate());
        }
        if(profileUpdateRequest.getGender()!=null) {
            user.setGender(profileUpdateRequest.getGender());
        }
        if(profileUpdateRequest.getName()!=null) {
            user.setName(profileUpdateRequest.getName());
        }

        userRepository.save(user);

    }

    @Override
    public UserDTO getMyProfile() {
        User user=currentUserService.getCurrentUser();
        return modelMapper.map(user,UserDTO.class);
    }


}
