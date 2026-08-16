package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}