package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByProviderAndProviderSubject(
            String provider,
            String providerSubject
    );
}