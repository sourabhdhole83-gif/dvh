package com.dvh.auth.controller;

import com.dvh.auth.dto.LoginRequest;
import com.dvh.auth.dto.LoginResponse;
import com.dvh.auth.dto.RefreshTokenRequest;
import com.dvh.common.APIResponse;
import com.dvh.common.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Auth", description = "Login and token APIs")      // groups these endpoints in Swagger UI (dev only)
public interface AuthAPI {                                      // only documentation lives here

    @Operation(summary = "Login with email and password")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful, access token returned"),
            @ApiResponse(responseCode = "400", description = "Validation failed or malformed request body",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid email or password",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Account is not active",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<APIResponse<LoginResponse>> login(LoginRequest loginRequest);

    @Operation(summary = "Get a new access token using a refresh token (token rotates)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "New access and refresh tokens returned"),
            @ApiResponse(responseCode = "400", description = "Refresh token missing or blank",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Refresh token invalid, expired or reused",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Account is not active",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<APIResponse<LoginResponse>> refresh(RefreshTokenRequest request);

    @Operation(summary = "Logout by revoking the refresh token")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Logged out (also returned if the token is unknown)"),
            @ApiResponse(responseCode = "400", description = "Refresh token missing or blank",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<APIResponse<Void>> logout(RefreshTokenRequest request);


}
