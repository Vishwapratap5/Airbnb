package com.learning.air_bnb.Strategy;

import com.learning.air_bnb.Entities.Inventory;

import java.math.BigDecimal;

public interface PricingStrategy {

    BigDecimal calculatePrice(Inventory inventory);
}
