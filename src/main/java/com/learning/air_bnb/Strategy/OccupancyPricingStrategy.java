package com.learning.air_bnb.Strategy;

import com.learning.air_bnb.Entities.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;


@RequiredArgsConstructor
public class OccupancyPricingStrategy implements PricingStrategy{

    @Qualifier("basePriceStrategy")
    private final PricingStrategy wrapped;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);
        double occupancyRate= (double) inventory.getBookedCount() /inventory.getTotalCount();

        if(occupancyRate > 0.8){
           price= price.multiply(new BigDecimal("1.25"));
        }
         return price;
    }
}
