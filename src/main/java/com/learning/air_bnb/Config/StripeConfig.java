package com.learning.air_bnb.Config;

import com.stripe.Stripe;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {

    public StripeConfig(@Value("${stripe.secret_key}") String secretKey) {
        Stripe.apiKey = secretKey;
    }
}
