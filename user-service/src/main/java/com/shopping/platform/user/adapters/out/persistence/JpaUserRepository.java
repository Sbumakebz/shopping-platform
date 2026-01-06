package com.shopping.platform.user.adapters.out.persistence;

import com.shopping.platform.user.application.port.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaUserRepository implements UserRepository {

    private final SpringDataUserRepository repository;

    @Override
    public UserEntity save(UserEntity user) {
        return repository.save(user).toDomain();
    }

    @Override
    public Optional<UserEntity> findByEmail(String email) {
        return repository.findByEmail(email).map(UserEntity::toDomain);
    }

    @Override
    public Optional<UserEntity> findById(String id) {
        return repository.findById(UUID.fromString(id)).map(UserEntity::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }
}
