package com.dvh.auth.entity;

import com.dvh.common.entity.BaseEntity;
import com.dvh.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
@Getter@Setter@AllArgsConstructor@NoArgsConstructor@Builder
public class RefreshToken extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_hash",length = 64,nullable = false,unique = true)
    private String tokenHash;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

    @Column(name = "expires_at",nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private boolean revoked;

}
