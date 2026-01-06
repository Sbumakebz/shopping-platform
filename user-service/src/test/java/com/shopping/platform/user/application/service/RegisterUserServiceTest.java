package com.shopping.platform.user.application.service;

import com.shopping.platform.user.adapters.out.persistence.UserEntity;
import com.shopping.platform.user.application.port.in.RegisterUserUseCase;
import com.shopping.platform.user.application.port.out.UserRepository;
import com.shopping.platform.user.domain.exception.UserAlreadyExistsException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private RegisterUserService registerUserService;

    @Test
    @DisplayName("Should successfully register a new user")
    void shouldRegisterUser() {
        // Arrange
        var command = new RegisterUserUseCase.RegisterCommand("Full Names","dev@gmail.com", "pass123");
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed_pass");

        // Mocking the save to return a User with an ID
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        UserEntity result = registerUserService.register(command);

        // Assert
        assertThat(result.getEmail()).isEqualTo("dev@gmail.com");
        assertThat(result.getPasswordHash()).isEqualTo("hashed_pass");
        verify(userRepository, times(1)).save(any(UserEntity.class));
    }

    @Test
    @DisplayName("Should throw exception when email already exists")
    void shouldThrowExceptionWhenUserExists() {
        // Arrange
        var command = new RegisterUserUseCase.RegisterCommand("Full Name","exists@test.com", "pass");
        when(userRepository.existsByEmail("exists@test.com")).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> registerUserService.register(command))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("already registered");

        verify(userRepository, never()).save(any());
    }
}