package br.com.daniela.enviocupons.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_invitations")
public class UserInvitationEntity {
    @Id
    private UUID id;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @Column(nullable = false, length = 20)
    private String whatsapp;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    protected UserInvitationEntity() {
    }

    public UserInvitationEntity(UUID id, String tokenHash, String username, String whatsapp, Instant expiresAt) {
        this.id = id;
        this.tokenHash = tokenHash;
        this.username = username;
        this.whatsapp = whatsapp;
        this.expiresAt = expiresAt;
    }

    public UUID getId() {
        return id;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public String getUsername() {
        return username;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}