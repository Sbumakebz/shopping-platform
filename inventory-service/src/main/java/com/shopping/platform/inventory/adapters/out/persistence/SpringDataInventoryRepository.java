package com.shopping.platform.inventory.adapters.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataInventoryRepository extends JpaRepository<InventoryEntity, String> {
}
