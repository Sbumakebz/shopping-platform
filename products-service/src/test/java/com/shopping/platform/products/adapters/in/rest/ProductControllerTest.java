package com.shopping.platform.products.adapters.in.rest;

import com.shopping.platform.products.application.service.ProductQueryService;
import com.shopping.platform.products.config.SecurityConfig;
import com.shopping.platform.products.domain.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = ProductController.class,
        properties = "spring.cache.type=none"
)
@Import(SecurityConfig.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductQueryService service;

    @MockitoBean
    private CacheManager cacheManager;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private RedisConnectionFactory redisConnectionFactory;

    private Product product() {
        return new Product("p1", "Laptop", "electronics", BigDecimal.valueOf(12000));
    }

    @Test
    void allProducts_returns200() throws Exception {
        when(service.byCategory("electronics")).thenReturn(List.of(product()));

        mockMvc.perform(get("/api/v1/products/category/electronics")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                .andExpect(status().isOk());
    }

    @Test
    void byCategory_returns200() throws Exception {
        String category = "electronics";
        Product mockProduct = product(); // Ensure this matches your Domain Model fields
        when(service.byCategory(category)).thenReturn(List.of(mockProduct));

        mockMvc.perform(get("/api/v1/products/category/" + category)
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].categoryId").value(category));
    }

    @Test
    void byCategory_empty_returns404() throws Exception {
        when(service.byCategory("empty")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/products/category/empty")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void byId_returns200() throws Exception {
        // GIVEN
        Product mockProduct = product();
        when(service.byId("p1")).thenReturn(mockProduct);

        mockMvc.perform(get("/api/v1/products/p1")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("p1"))
                .andExpect(jsonPath("$.name").value("Laptop"));
    }

    @Test
    void byId_notFound_returns404() throws Exception {
        when(service.byId("missing")).thenReturn(null);

        // WHEN: We call the endpoint with the correct OAuth2 scope
        mockMvc.perform(get("/api/v1/products/missing")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                .andDo(print())
                // THEN: It should hit the controller and throw the ResponseStatusException
                .andExpect(status().isNotFound());
    }

    @Test
    void noAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .with(csrf())) // If CSRF is somehow re-enabled by default
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongAuthority_returns403() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        // Simulate a valid JWT but with the wrong permission
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_write"))))
                .andDo(print())
                .andExpect(status().isForbidden());
    }
}
