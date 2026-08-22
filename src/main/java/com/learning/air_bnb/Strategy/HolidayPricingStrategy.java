package com.learning.air_bnb.Strategy;

import com.learning.air_bnb.Entities.Inventory;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;


@AllArgsConstructor
public class HolidayPricingStrategy implements PricingStrategy{

    @Qualifier("basePriceStrategy")
    private final PricingStrategy wrapped;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);
        boolean isTodayHoliday=true; //TODO:THIRD PARTY API CALL

        if(isTodayHoliday){
            price=price.multiply(new BigDecimal("1.25"));
        }
        return price;
    }
}
