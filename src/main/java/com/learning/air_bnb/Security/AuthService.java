package com.learning.air_bnb.Security;


import com.learning.air_bnb.DTOs.LoginRequest;
import com.learning.air_bnb.DTOs.LoginResponse;
import com.learning.air_bnb.DTOs.SignupRequest;
import com.learning.air_bnb.DTOs.UserDTO;
import com.learning.air_bnb.Entities.Enums.Role;
import com.learning.air_bnb.Entities.User;
import com.learning.air_bnb.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

import static com.learning.air_bnb.Entities.Enums.Role.GUEST;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final SessionService sessionService;
    private final ModelMapper modelMapper;

    public UserDTO signup(SignupRequest request) {


        Optional<User> present = userRepository.findByEmail(request.getEmail());
        if (present.isPresent()) {
            throw new BadCredentialsException("User already exists.. TRY LOGIN..!");
        }

        if(request.getPassword()==null || request.getPassword().isEmpty() || request.getEmail()==null){
            throw new BadCredentialsException("Invalid email or password.");
        }
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        // 3. Create User

       User user= modelMapper.map (request,User.class);

        user.setPassword(encodedPassword);
        user.setRoles(Set.of(GUEST));
        // 4. Save User
        user=userRepository.save(user);
        return modelMapper.map (user,UserDTO.class);
    }

    public LoginResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getUsername(),
                                request.getPassword()
                        )
                );


        UserDetails user = (UserDetails) authentication.getPrincipal();
        String refreshToken=jwtService.generateRefreshToken(user);
        String accessToken=jwtService.generateAccessToken(user);


        LoginResponse response = new LoginResponse();
        response.setEmail(jwtService.extractUsername(accessToken));
        response.setAccessToken(accessToken);

        sessionService.createSession(user,refreshToken);

        return response;
    }

    public String refreshAccessToken(String refreshToken) {

        String username = jwtService.extractUsername(refreshToken);

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        if (!jwtService.isRefreshTokenValid(
                refreshToken,
                userDetails)) {

            throw new BadCredentialsException(
                    "Invalid refresh token"
            );
        }

        sessionService.validateSession(refreshToken);


        return jwtService.generateAccessToken(userDetails);
    }
}

