package com.shopping.platform.orders.adapters.out.persistence;

import org.springframework.data.repository.CrudRepository;

public interface RedisOrderReadRepository
        extends CrudRepository<OrderReadEntity, String> {
}
