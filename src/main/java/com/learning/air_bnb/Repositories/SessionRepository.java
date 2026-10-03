package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.Session;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {
  Optional<Session> findByRefreshToken(String refreshToken);
  List<Session> findByUser_UserId(Long userId);
}