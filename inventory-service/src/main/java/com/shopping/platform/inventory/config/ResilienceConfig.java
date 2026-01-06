package com.shopping.platform.inventory.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class ResilienceConfig {

    @Bean
    public CircuitBreakerConfig inventoryBreaker() {
        return CircuitBreakerConfig.custom()
                .failureRateThreshold(40)
                .slidingWindowSize(10)
                .waitDurationInOpenState(Duration.ofSeconds(15))
                .build();
    }

    @Bean
    public CircuitBreakerConfig inventoryCircuitBreakerConfig() {
        return CircuitBreakerConfig.custom()
                .failureRateThreshold(40)
                .slidingWindowSize(10)
                .waitDurationInOpenState(Duration.ofSeconds(15))
                .build();
    }
}
