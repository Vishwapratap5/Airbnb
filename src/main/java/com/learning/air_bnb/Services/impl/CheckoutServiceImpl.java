package com.learning.air_bnb.Services.impl;

import com.learning.air_bnb.Entities.Booking;
import com.learning.air_bnb.Entities.User;
import com.learning.air_bnb.Services.CheckoutService;
import com.learning.air_bnb.Services.CurrentUserService;
import com.stripe.model.Customer;
import com.stripe.model.checkout.Session;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CheckoutServiceImpl implements CheckoutService {

    private final CurrentUserService currentUserService;

    @Override
    public String getChekOutSession(Booking booking, String successUrl, String failureUrl) {
        User user = currentUserService.getCurrentUser();

        Customer customer;
        try {
            CustomerCreateParams customerParams= CustomerCreateParams.builder()
                    .setName(user.getName())
                    .setEmail(user.getEmail())
                    .build();
            customer = Customer.create(customerParams);
            SessionCreateParams sessionParams = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setBillingAddressCollection(SessionCreateParams.BillingAddressCollection.REQUIRED)
                    .setCustomer(customer.getId())
                    .setSuccessUrl(successUrl)
                    .setCancelUrl(failureUrl)
                    .addLineItem(
                           SessionCreateParams.LineItem.builder()
                                   .setQuantity(1L)
                                   .setPriceData(
                                           SessionCreateParams.LineItem.PriceData.builder()
                                                   .setCurrency("inr")
                                                   .setUnitAmount(booking.getAmount().multiply(BigDecimal.valueOf(100)).longValue())
                                                   .setProductData(
                                                           SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                   .setName("Hotel :"+booking.getHotel().getName()+ "Room"+booking.getRoom().getRoomType())
                                                                   .setDescription("Booking ID:"+ booking.getBookingId())
                                                                   .build()
                                                   )
                                                   .build()
                                   )
                                   .build()

                    )
                    .build();

            Session session = Session.create(sessionParams);

            booking.setPaymentSessionId(session.getId());
            return session.getUrl();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }


    }
}
