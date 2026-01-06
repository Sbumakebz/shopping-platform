package com.shopping.platform.inventory;

import com.shopping.platform.inventory.application.port.out.InventoryEventPublisher;
import com.shopping.platform.inventory.application.port.out.InventoryRepository;
import com.shopping.platform.inventory.application.service.ReserveInventoryService;
import com.shopping.platform.inventory.domain.model.InventoryItem;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReserveInventoryServiceTest {

    @Mock
    private InventoryRepository repo;

    @Mock
    private InventoryEventPublisher publisher;

    @Mock
    private CircuitBreaker breaker;

    @InjectMocks
    private ReserveInventoryService service;

    @Test
    void shouldPublishReservedEventWhenSuccessful() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        String productId = "PROD-1";
        InventoryItem item = new InventoryItem(productId, 10, 0);

        when(repo.findByProductId(productId)).thenReturn(Optional.of(item));

        // FIX: Removed invalid static method stubbing for breaker.decorateRunnable

        // Act
        service.reserve(orderId, productId, 5);

        // Assert
        verify(repo).save(any(InventoryItem.class));
        verify(publisher).publishReserved(orderId, productId, 5);
        verify(publisher, never()).publishFailed(any(), any());
    }

    @Test
    void shouldPublishFailedEventWhenProductNotFound() {
        // Arrange
        UUID orderId = UUID.randomUUID();
        String missingProductId = "MISSING";
        when(repo.findByProductId(missingProductId)).thenReturn(Optional.empty());

        // Act
        service.reserve(orderId, missingProductId, 5);

        // Assert
        verify(publisher).publishFailed(orderId, missingProductId);
        verify(repo, never()).save(any());
    }
}
