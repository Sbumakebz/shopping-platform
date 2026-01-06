package com.shopping.platform.user.adapters.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopping.platform.user.adapters.out.persistence.UserEntity;
import com.shopping.platform.user.application.port.in.RegisterUserUseCase;
import com.shopping.platform.user.application.port.in.RegisterUserUseCase.RegisterCommand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RegistrationController.class)
//@AutoConfigureJson
class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private RegisterUserUseCase registrationService;

    @Test
    @WithMockUser
    @DisplayName("POST /register - Should return 201 Created when data is valid")
    void shouldReturn201WhenRegistrationIsSuccessful() throws Exception {
        // Given
        RegisterCommand command = new RegisterCommand("John Doe", "john@example.com", "password123");
        UserEntity mockUser = new UserEntity(); // Note: Ideally return a Domain object, not Entity
        mockUser.setEmail("john@example.com");

        when(registrationService.register(any(RegisterCommand.class))).thenReturn(mockUser);

        // When & Then
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    @WithMockUser
    @DisplayName("POST /register - Should return 400 Bad Request when validation fails")
    void shouldReturn400WhenInputIsInvalid() throws Exception {
        // Given: Command with empty email (assuming @NotBlank/@Email in RegisterCommand)
        RegisterCommand invalidCommand = new RegisterCommand("John", "", "short");

        // When & Then
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCommand)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    @DisplayName("POST /register - Should return 409 Conflict when email exists")
    void shouldReturn409WhenUserAlreadyExists() throws Exception {
        // Given
        RegisterCommand command = new RegisterCommand("John Doe", "exists@example.com", "password123");

        // Simulating a Domain Exception (requires a GlobalExceptionHandler to map this to 409)
        when(registrationService.register(any(RegisterCommand.class)))
                .thenThrow(new IllegalStateException("User already exists"));

        // When & Then
        mockMvc.perform(post("/api/v1/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isConflict());
    }
}