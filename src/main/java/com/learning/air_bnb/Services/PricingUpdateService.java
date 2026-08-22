package com.learning.air_bnb.Services;

import com.learning.air_bnb.Entities.Hotel;
import com.learning.air_bnb.Entities.HotelMinPrice;
import com.learning.air_bnb.Entities.Inventory;
import com.learning.air_bnb.Repositories.HotelMinPriceRepository;
import com.learning.air_bnb.Repositories.HotelRepository;
import com.learning.air_bnb.Repositories.InventoryRepository;
import com.learning.air_bnb.Services.impl.InventoryServiceImpl;
import com.learning.air_bnb.Services.impl.PricingService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class PricingUpdateService {

    private final HotelRepository hotelRepository;
    private final InventoryRepository inventoryRepository;
    private final HotelMinPriceRepository hotelMinPriceRepository;
    private final InventoryServiceImpl inventoryServiceImpl;
    private final PricingService pricingService;

    //visit crontab.cronhub.io website

    @Scheduled(cron="0 0 * * * *")
    public void updatePrice(){
        int pageNumber = 0;
        int batchSize = 100;

        System.out.println("========== SCHEDULER STARTED ==========");

        while(true){
            PageRequest pageRequest = PageRequest.of(pageNumber, batchSize);
            Page<Hotel> hotelPage = hotelRepository.findAll(pageRequest);
            if(hotelPage.isEmpty()){
                break;
            }
            hotelPage.getContent().forEach(this::updateHotelPrice);
            pageNumber++;
        }
        System.out.println("========== SCHEDULER FINISHED ==========");
    }

    private void updateHotelPrice(Hotel hotel){
        LocalDate startDate=LocalDate.now();
        LocalDate endDate=startDate.plusYears(1);

        List<Inventory> inventoryList=inventoryRepository.findByHotelAndDateBetween(hotel,startDate,endDate);
        updateInventoryPrice(inventoryList);
        updateHotelMinPrice(hotel,inventoryList,startDate,endDate);
    }

    private void updateHotelMinPrice(Hotel hotel, List<Inventory> inventoryList, LocalDate startDate, LocalDate endDate) {
        //Compute min price per day

        Map<LocalDate,BigDecimal> dailyMinPrices=inventoryList.stream()
                .collect(Collectors.groupingBy(Inventory::getDate,Collectors.mapping(Inventory::getPrice,Collectors.minBy(Comparator.naturalOrder())))).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey,e->e.getValue().orElse(BigDecimal.ZERO)));

        //Prepare Hotel price entities in bulk
        List<HotelMinPrice> hotelPrices=new ArrayList<>();
        dailyMinPrices.forEach((date,price)->{
            HotelMinPrice hotelPrice=hotelMinPriceRepository.findByHotelAndDate(hotel,date)
                    .orElse(new HotelMinPrice(hotel,date));
            hotelPrice.setPrice(price);
            hotelPrices.add(hotelPrice);
        });

        hotelMinPriceRepository.saveAll(hotelPrices);
    }

    private void updateInventoryPrice(List<Inventory> inventories){
        inventories.forEach(inventory -> {
            BigDecimal dynamicPrice=pricingService.calculateDynamicPricing(inventory);
            inventory.setPrice(dynamicPrice);
        });
        inventoryRepository.saveAll(inventories);
    }
}
