package com.dvh.auth.service;

import com.dvh.user.entity.User;

public interface RefreshTokenService {

    record Rotated(User user, String refreshToken){}

    String create(User user);

    Rotated rotate(String raw);

    void revoke(String raw);

}
