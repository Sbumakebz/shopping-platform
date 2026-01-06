package com.shopping.platform.user.application.port.in;

import com.shopping.platform.user.adapters.out.persistence.UserEntity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public interface RegisterUserUseCase {
    UserEntity register(RegisterCommand command);

    // Command object to handle input validation
    record RegisterCommand(@NotBlank(message = "Full name is required")
                           String fullName,
                           @NotBlank(message = "Email is required")
                           @Email(message = "Email must be valid")
                           String email,
                           @NotBlank(message = "Password is required")
                           @Size(min = 8, message = "Password must be at least 8 characters")
                           String password) {}
}