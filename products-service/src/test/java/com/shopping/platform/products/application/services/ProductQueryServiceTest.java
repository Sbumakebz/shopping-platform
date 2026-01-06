package com.shopping.platform.products.application.services;

import com.shopping.platform.products.application.service.ProductQueryService;
import com.shopping.platform.products.domain.model.Product;
import com.shopping.platform.products.domain.ports.out.ProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductQueryServiceTest {

    @Mock
    private ProductRepository repo;

    @InjectMocks
    private ProductQueryService queryService;

    @Test
    void shouldPropagateRepositoryExceptions() {
        when(repo.findAll()).thenThrow(new RuntimeException("DB Down"));

        assertThrows(RuntimeException.class, () -> queryService.all());
    }

    private Product createProduct(String id) {
        return new Product(id, "Test Item", "category-1", new BigDecimal("99.99"));
    }

    @Nested
    @DisplayName("Method: all()")
    class AllTests {

        @Test
        @DisplayName("Positive: Should return list when products exist")
        void all_Positive() {
            when(repo.findAll()).thenReturn(List.of(createProduct("1"), createProduct("2")));

            List<Product> result = queryService.all();

            assertThat(result).hasSize(2);
            verify(repo).findAll();
        }

        @Test
        @DisplayName("Negative: Should return empty list when no products exist")
        void all_Negative_Empty() {
            when(repo.findAll()).thenReturn(List.of());

            List<Product> result = queryService.all();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Method: byId(String)")
    class ByIdTests {

        @Test
        @DisplayName("Positive: Should return product when valid ID is provided")
        void byId_Positive() {
            Product mockProduct = createProduct("P-100");
            when(repo.findById("P-100")).thenReturn(mockProduct);

            Product result = queryService.byId("P-100");

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo("P-100");
        }

        @Test
        @DisplayName("Negative: Should return null when ID does not exist")
        void byId_Negative_NotFound() {
            when(repo.findById("unknown")).thenReturn(null);

            Product result = queryService.byId("unknown");

            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("Method: byCategory(String)")
    class ByCategoryTests {

        @Test
        @DisplayName("Positive: Should return products belonging to requested category")
        void byCategory_Positive() {
            String catId = "electronics";
            when(repo.findByCategory(catId)).thenReturn(List.of(createProduct("E-1")));

            List<Product> result = queryService.byCategory(catId);

            assertThat(result).isNotEmpty();
            assertThat(result.get(0).getCategoryId()).isEqualTo("category-1"); // Matches createProduct helper
        }

        @Test
        @DisplayName("Negative: Should return empty list for non-existent category")
        void byCategory_Negative_NotFound() {
            when(repo.findByCategory("ghost-cat")).thenReturn(List.of());

            List<Product> result = queryService.byCategory("ghost-cat");

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Infrastructure Resilience")
    class ResilienceTests {

        @Test
        @DisplayName("Negative: Should propagate repository exceptions (Database Down scenario)")
        void repository_ThrowsException() {
            when(repo.findAll()).thenThrow(new RuntimeException("Database unreachable"));

            assertThatThrownBy(() -> queryService.all())
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Database unreachable");
        }
    }
}