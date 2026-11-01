package com.learning.air_bnb.Strategy;

import com.learning.air_bnb.Entities.Inventory;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@AllArgsConstructor

public class PricingService {

    public BigDecimal calculateDynamicPricing(Inventory inventory){
        PricingStrategy pricingStrategy = new BasePricingStrategy();

//REMEMBER: THIS IS CALLED DECORATOR PATTERN

        pricingStrategy=new SurgePriceStrategy(pricingStrategy);
        pricingStrategy=new OccupancyPricingStrategy(pricingStrategy);
        pricingStrategy=new UrgencyPricingStrategy(pricingStrategy);
        pricingStrategy=new HolidayPricingStrategy(pricingStrategy);

        return pricingStrategy.calculatePrice(inventory);
    }

    public BigDecimal calculateTotalPrice(List<Inventory> inventoryList,int roomCount){
        return inventoryList.stream().map((inventory)->calculateDynamicPricing(inventory))
                .reduce(BigDecimal.ZERO, BigDecimal::add);


    }
}
