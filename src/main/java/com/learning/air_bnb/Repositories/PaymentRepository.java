package com.learning.air_bnb.Repositories;

import com.learning.air_bnb.Entities.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}