package com.dvh.auth.service;

import com.dvh.auth.dto.LoginRequest;
import com.dvh.auth.dto.LoginResponse;
import com.dvh.auth.dto.RefreshTokenRequest;


public interface AuthService {
     LoginResponse login(LoginRequest loginRequest);

    LoginResponse refresh(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);
}
