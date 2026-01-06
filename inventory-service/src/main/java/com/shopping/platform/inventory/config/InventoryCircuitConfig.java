package com.shopping.platform.inventory.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class InventoryCircuitConfig {

    @Bean
    public CircuitBreaker inventoryBreaker() {

        return CircuitBreaker.of(
                "inventory",
                CircuitBreakerConfig.custom()
                        .failureRateThreshold(40)
                        .slidingWindowSize(10)
                        .waitDurationInOpenState(Duration.ofSeconds(15))
                        .build()
        );
    }
}
