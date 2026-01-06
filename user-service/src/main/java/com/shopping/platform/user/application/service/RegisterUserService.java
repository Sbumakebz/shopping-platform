package com.shopping.platform.user.application.service;

import com.shopping.platform.user.adapters.out.persistence.UserEntity;
import com.shopping.platform.user.application.port.in.RegisterUserUseCase;
import com.shopping.platform.user.application.port.out.UserRepository;
import com.shopping.platform.user.domain.exception.UserAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegisterUserService implements RegisterUserUseCase {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserEntity register(RegisterCommand command) {
        // 1. Business Rule: Check for duplicates
        if (userRepository.existsByEmail(command.email())) {
            throw new UserAlreadyExistsException("Email " + command.email() + " is already registered");
        }

        // 2. Hash the password (Security Adapter concern used via Port)
        String encodedPassword = passwordEncoder.encode(command.password());

        // 3. Create Domain Model
        UserEntity newUser = UserEntity.builder()
                .email(command.email())
                .passwordHash(encodedPassword)
                .fullName(command.fullName())
                .build();

        // 4. Persist via Outbound Port
        return userRepository.save(newUser);
    }
}