package com.dvh.auth.service;

import com.dvh.auth.entity.RefreshToken;
import com.dvh.auth.exception.AccountNotActiveException;
import com.dvh.auth.exception.InvalidRefreshTokenException;
import com.dvh.auth.repository.RefreshTokenRepository;
import com.dvh.auth.service.impl.RefreshTokenServiceImpl;
import com.dvh.user.constants.UserStatus;
import com.dvh.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceImplTest {

    @Mock
    private RefreshTokenRepository repository;

    private RefreshTokenServiceImpl service;
    private User user;

    @BeforeEach
    void setUp() {
        service = new RefreshTokenServiceImpl(repository, 7);
        user = User.builder().id(1L).email("t@mail.com")
                .userStatus(UserStatus.ACTIVE).build();
    }

    private RefreshToken token(boolean revoked, Instant expiresAt) {
        return RefreshToken.builder().user(user).tokenHash("h")
                .revoked(revoked).expiresAt(expiresAt).build();
    }

    @Test
    void create_shouldSaveOnlyHash_andReturnRawToken() {
        String raw = service.create(user);

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(repository).save(captor.capture());
        assertThat(raw).isNotBlank();
        assertThat(captor.getValue().getTokenHash()).hasSize(64).isNotEqualTo(raw);
        assertThat(captor.getValue().isRevoked()).isFalse();   // naya token revoked nahi
    }

    @Test
    void rotate_shouldRevokeOld_andReturnNewToken_whenValid() {
        RefreshToken old = token(false, Instant.now().plusSeconds(60));
        given(repository.findByTokenHash(anyString())).willReturn(Optional.of(old));

        RefreshTokenService.Rotated result = service.rotate("raw");

        assertThat(old.isRevoked()).isTrue();
        assertThat(result.user()).isSameAs(user);
        assertThat(result.refreshToken()).isNotBlank();
    }

    @Test
    void rotate_shouldThrow_whenTokenUnknown() {
        given(repository.findByTokenHash(anyString())).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.rotate("raw")).isInstanceOf(InvalidRefreshTokenException.class);
    }

    @Test
    void rotate_shouldThrow_whenTokenExpired() {
        given(repository.findByTokenHash(anyString()))
                .willReturn(Optional.of(token(false, Instant.now().minusSeconds(1))));

        assertThatThrownBy(() -> service.rotate("raw")).isInstanceOf(InvalidRefreshTokenException.class);
    }

    @Test
    void rotate_shouldRevokeAllTokens_whenRevokedTokenIsReused() {
        given(repository.findByTokenHash(anyString()))
                .willReturn(Optional.of(token(true, Instant.now().plusSeconds(60))));

        assertThatThrownBy(() -> service.rotate("raw")).isInstanceOf(InvalidRefreshTokenException.class);
        verify(repository).revokeAllByUserId(1L);
    }

    @Test
    void rotate_shouldThrowAccountNotActive_whenUserBlocked() {
        user.setUserStatus(UserStatus.BLOCKED);
        given(repository.findByTokenHash(anyString()))
                .willReturn(Optional.of(token(false, Instant.now().plusSeconds(60))));

        assertThatThrownBy(() -> service.rotate("raw")).isInstanceOf(AccountNotActiveException.class);
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void revoke_shouldMarkRevoked_andIgnoreUnknownToken() {
        RefreshToken t = token(false, Instant.now().plusSeconds(60));
        given(repository.findByTokenHash(anyString()))
                .willReturn(Optional.of(t)).willReturn(Optional.empty());

        service.revoke("raw");
        service.revoke("unknown");

        assertThat(t.isRevoked()).isTrue();
    }
}