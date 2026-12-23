package com.dvh.auth.service.impl;

import com.dvh.auth.entity.RefreshToken;
import com.dvh.auth.exception.AccountNotActiveException;
import com.dvh.auth.exception.InvalidRefreshTokenException;
import com.dvh.auth.repository.RefreshTokenRepository;
import com.dvh.auth.service.RefreshTokenService;
import com.dvh.user.constants.UserStatus;
import com.dvh.user.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

@Slf4j
@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final long expiryDays;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenServiceImpl(RefreshTokenRepository repository,
                                   @Value("${app.jwt.refresh-token-expiry-days}") long expiryDays){
        this.repository=repository;
        this.expiryDays=expiryDays;
    }

    @Override
    @Transactional
    public String create(User user) {
        String raw = generateRaw();

        repository.save(
                RefreshToken.builder()
                        .tokenHash(hash(raw))
                        .user(user)
                        .expiresAt(Instant.now().plus(expiryDays, ChronoUnit.DAYS))
                        .revoked(false)
                        .build());
        return raw;
    }

    @Override
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public Rotated rotate(String raw) {
        RefreshToken old = repository.findByTokenHash(hash(raw))
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));

        if (old.isRevoked()) {
            repository.revokeAllByUserId(old.getUser().getId());
            log.warn("Refresh token reuse detected userId={}", old.getUser().getId());
            throw new InvalidRefreshTokenException("Refresh token reuse detected, please login again");
        }
        if (old.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidRefreshTokenException("Refresh token expired, please login again");
        }
        if (old.getUser().getUserStatus() != UserStatus.ACTIVE) {
            throw new AccountNotActiveException("Account is not active");
        }

        old.setRevoked(true);
        return new Rotated(old.getUser(), create(old.getUser()));
    }

    @Override
    @Transactional
    public void revoke(String raw) {
        repository.findByTokenHash(hash(raw))
                .ifPresent(t->t.setRevoked(true));
    }

    // Method to generate a URL-safe random raw token string (256-bit)
    private String generateRaw(){
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // Method to convert a raw refresh token into SHA-256 hash
    private String hash(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] rawBytes = raw.getBytes(StandardCharsets.UTF_8);
            byte[] hashBytes = digest.digest(rawBytes);
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
