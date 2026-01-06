package com.shopping.platform.category.application.services;

import com.shopping.platform.category.application.service.CategoryQueryServiceImpl;
import com.shopping.platform.category.domain.model.Category;
import com.shopping.platform.category.domain.ports.out.CategoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CategoryQueryServiceTest {

    @Mock
    private CategoryRepository repo;

    @InjectMocks
    private CategoryQueryServiceImpl queryService;

    private Category createCategory(String id, String parentId) {
        return new Category(id, "Test Category", parentId);
    }

    @Nested
    @DisplayName("Method: findAll()")
    class FindAllTests {

        @Test
        @DisplayName("Positive: Should return list when categories exist")
        void findAll_Positive() {
            // GIVEN
            when(repo.findAll()).thenReturn(List.of(createCategory("1", null), createCategory("2", "1")));

            // WHEN
            List<Category> result = queryService.findAll();

            // THEN
            assertThat(result).hasSize(2);
            verify(repo, times(1)).findAll();
        }

        @Test
        @DisplayName("Negative: Should return empty list when no categories exist")
        void findAll_Negative_Empty() {
            when(repo.findAll()).thenReturn(List.of());

            List<Category> result = queryService.findAll();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Method: findById(String)")
    class FindByIdTests {

        @Test
        @DisplayName("Positive: Should return category when valid ID is provided")
        void findById_Positive() {
            String targetId = "C-100";
            Category mockCategory = createCategory(targetId, null);
            when(repo.findById(targetId)).thenReturn(mockCategory);

            Category result = queryService.findById(targetId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(targetId);
            verify(repo).findById(targetId);
        }

        @Test
        @DisplayName("Negative: Should return null when ID does not exist")
        void findById_Negative_NotFound() {
            when(repo.findById("unknown")).thenReturn(null);

            Category result = queryService.findById("unknown");

            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("Method: findByParentId(String)")
    class FindByParentIdTests {

        @Test
        @DisplayName("Positive: Should return sub-categories for a given parent")
        void findByParentId_Positive() {
            String parentId = "electronics";
            when(repo.findByParentId(parentId)).thenReturn(List.of(createCategory("E-1", parentId)));

            List<Category> result = queryService.findByParentId(parentId);

            assertThat(result).isNotEmpty();
            assertThat(result.get(0).getParentCategoryId()).isEqualTo(parentId);
        }

        @Test
        @DisplayName("Negative: Should return empty list for non-existent parent")
        void findByParentId_Negative_NotFound() {
            when(repo.findByParentId("ghost-parent")).thenReturn(List.of());

            List<Category> result = queryService.findByParentId("ghost-parent");

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Infrastructure Resilience")
    class ResilienceTests {

        @Test
        @DisplayName("Negative: Should propagate repository exceptions (Database Down scenario)")
        void repository_ThrowsException() {
            // Testing resilience across any method (e.g., findAll)
            when(repo.findAll()).thenThrow(new RuntimeException("Database unreachable"));

            assertThatThrownBy(() -> queryService.findAll())
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Database unreachable");
        }
    }
}
