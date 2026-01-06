package com.shopping.platform.inventory.adapters.out.persistence;

import com.shopping.platform.inventory.application.port.out.InventoryRepository;
import com.shopping.platform.inventory.domain.model.InventoryItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JpaInventoryRepository implements InventoryRepository {

    private final SpringDataInventoryRepository repo;

    @Override
    public Optional<InventoryItem> findByProductId(String productId) {
        return repo.findById(productId)
                .map(e -> new InventoryItem(
                        e.getProductId(),
                        e.getAvailable(),
                        e.getReserved()
                ));
    }

    @Override
    public void save(InventoryItem item) {
        // Map domain back to entity for persistence
        InventoryEntity entity = new InventoryEntity(
                item.getProductId(),
                item.getAvailable(),
                item.getReserved()
        );
        repo.save(entity);
    }
}
