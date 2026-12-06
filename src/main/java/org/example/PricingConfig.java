package org.example;

import org.example.pricing.DefaultPricingPolicy;
import org.example.pricing.PricingPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
public class PricingConfig {

    @Bean
    public PricingPolicy pricingPolicy() {
        return new DefaultPricingPolicy(new BigDecimal("10.0"), new BigDecimal("500.00"));
    }
}