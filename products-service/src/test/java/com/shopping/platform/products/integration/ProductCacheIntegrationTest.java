package com.shopping.platform.products.integration;

import com.shopping.platform.products.application.service.ProductQueryService;
import com.shopping.platform.products.domain.model.Product;
import com.shopping.platform.products.domain.ports.out.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;

@SpringBootTest
@Testcontainers
@EnableAutoConfiguration(exclude = {
        DataSourceAutoConfiguration.class,
        DataSourceTransactionManagerAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class
})
class ProductCacheIntegrationTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", redis::getFirstMappedPort);
    }

    @Autowired
    private ProductQueryService service;

    @MockitoBean
    private ProductRepository repository;

    @Test
    void shouldCacheProductById() {
        String id = "p1";
        Product p = new Product(id, "Laptop", "tech", BigDecimal.valueOf(1000));

        // First call: Mock the repository to return the product
        when(repository.findById(id)).thenReturn(p);

        // Call 1: Should hit the repository
        service.byId(id);

        // Call 2: Should hit the CACHE (repository findById should NOT be called again)
        service.byId(id);

        verify(repository, times(1)).findById(id);
    }
}