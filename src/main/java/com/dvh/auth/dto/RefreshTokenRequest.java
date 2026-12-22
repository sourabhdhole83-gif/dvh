package com.dvh.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(

        @NotBlank(message = "Refresh token is required")
        String refreshToken

) {
    @Override
    public String toString() {
        return "RefreshTokenRequest[refreshToken=****]";
    }
}