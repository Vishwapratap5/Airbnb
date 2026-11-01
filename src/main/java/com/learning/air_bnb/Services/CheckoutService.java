package com.learning.air_bnb.Services;

import com.learning.air_bnb.Entities.Booking;

public interface CheckoutService {
    String getChekOutSession(Booking booking, String successUrl, String failureUrl);
}
