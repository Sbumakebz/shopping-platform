package com.shopping.platform.user.application.service;

import com.shopping.platform.user.adapters.out.persistence.UserEntity;
import com.shopping.platform.user.application.port.in.LoginUserCommand;
import com.shopping.platform.user.application.port.in.LoginUserUseCase;
import com.shopping.platform.user.application.port.out.UserRepository;
import com.shopping.platform.user.application.port.out.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginUserService implements LoginUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtProvider;

    @Override
    public String login(LoginUserCommand command) {
        UserEntity user = userRepository.findByEmail(command.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!passwordEncoder.matches(command.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return jwtProvider.generateToken(user);
    }
}