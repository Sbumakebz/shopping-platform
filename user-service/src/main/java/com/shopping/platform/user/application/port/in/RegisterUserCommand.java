package com.shopping.platform.user.application.port.in;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class RegisterUserCommand {

    @Email
    private final String email;
    @NotBlank
    private final String password;
    @NotBlank
    private final String fullName;

}
