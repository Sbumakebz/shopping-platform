package com.shopping.platform.category.adapters.in.rest;

import com.shopping.platform.category.application.service.CategoryQueryService;
import com.shopping.platform.category.config.SecurityConfig;
import com.shopping.platform.category.domain.model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CategoryController.class, properties = "spring.cache.type=none")
@Import(SecurityConfig.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryQueryService service;

    @MockitoBean
    private CacheManager cacheManager;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private RedisConnectionFactory redisConnectionFactory;

    private Category mockCategory() {
        return new Category("c1", "Electronics", "Devices");
    }

    @BeforeEach
    void clearCache() {
        // Ensures every test starts with an empty Redis cache
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
    }

    // --- 1. Testing GET /api/v1/categories (all) ---
    @Nested
    @DisplayName("findAll Endpoints")
    class FindAll {
        @Test
        @DisplayName("200 OK - Authorized with SCOPE_read")
        void returns200() throws Exception {
            when(service.findAll()).thenReturn(List.of(mockCategory()));
            mockMvc.perform(get("/api/v1/categories").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value("c1"));
        }

        @Test
        @DisplayName("401 Unauthorized - No Token")
        void returns401() throws Exception {
            mockMvc.perform(get("/api/v1/categories")).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("403 Forbidden - Missing SCOPE_read")
        void returns403() throws Exception {
            mockMvc.perform(get("/api/v1/categories").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_write"))))
                    .andExpect(status().isForbidden());
        }
    }

    // --- 2. Testing GET /api/v1/categories/{id} (byId) ---
    @Nested
    @DisplayName("findById Endpoints")
    class FindById {
        @Test
        @DisplayName("200 OK - Found and Authorized")
        void returns200() throws Exception {
            when(service.findById("c1")).thenReturn(mockCategory());
            mockMvc.perform(get("/api/v1/categories/c1").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value("c1"));
        }

        @Test
        @DisplayName("401 Unauthorized - No Token")
        void returns401() throws Exception {
            mockMvc.perform(get("/api/v1/categories/c1")).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("403 Forbidden - Wrong Scope")
        void returns403() throws Exception {
            mockMvc.perform(get("/api/v1/categories/c1").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_write"))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("404 Not Found - Category is null")
        void returns404() throws Exception {
            when(service.findById("missing")).thenReturn(null);
            mockMvc.perform(get("/api/v1/categories/missing").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                    .andExpect(status().isNotFound())
                    .andExpect(status().reason("Category not found"));
        }
    }

    // --- 3. Testing GET /api/v1/categories/parent/{parentId} (byParent) ---
    @Nested
    @DisplayName("byParent Endpoints")
    class ByParent {
        @Test
        @DisplayName("200 OK - List populated")
        void returns200() throws Exception {
            when(service.findByParentId("p1")).thenReturn(List.of(mockCategory()));
            mockMvc.perform(get("/api/v1/categories/parent/p1").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("401 Unauthorized - No Token")
        void returns401() throws Exception {
            mockMvc.perform(get("/api/v1/categories/parent/p1")).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("403 Forbidden - Wrong Scope")
        void returns403() throws Exception {
            mockMvc.perform(get("/api/v1/categories/parent/p1").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_write"))))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("404 Not Found - List is empty")
        void returns404() throws Exception {
            when(service.findByParentId("empty")).thenReturn(Collections.emptyList());
            mockMvc.perform(get("/api/v1/categories/parent/empty").with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_read"))))
                    .andExpect(status().isNotFound())
                    .andExpect(status().reason("No sub-categories found for this parent"));
        }
    }
}