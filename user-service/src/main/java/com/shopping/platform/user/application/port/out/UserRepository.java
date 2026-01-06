package com.shopping.platform.user.application.port.out;

import com.shopping.platform.user.adapters.out.persistence.UserEntity;

import java.util.Optional;

public interface UserRepository {

    UserEntity save(UserEntity user);

    Optional<UserEntity> findByEmail(String email);

    Optional<UserEntity> findById(String id);

    public boolean existsByEmail(String email);
}