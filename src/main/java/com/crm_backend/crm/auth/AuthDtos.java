package com.crm_backend.crm.auth;

import jakarta.validation.constraints.*;

public class AuthDtos {
    public record RegisterRequest(@Email @NotBlank String email,
                                  @NotBlank @Size(min=6,max=100) String password) {}
    public record LoginRequest(@Email @NotBlank String email,
                               @NotBlank String password) {}
    public record AuthResponse(Long userId, String email, String token) {}
}
