package com.learning.air_bnb.Strategy;

import com.learning.air_bnb.Entities.Inventory;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;


@AllArgsConstructor
public class SurgePriceStrategy implements PricingStrategy {

    @Qualifier("basePriceStrategy")
    public final PricingStrategy wrapped;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);
        return price.multiply(inventory.getSurgeFactor());
    }
}
