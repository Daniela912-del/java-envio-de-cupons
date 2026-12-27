package br.com.daniela.enviocupons.service;

import br.com.daniela.enviocupons.infrastructure.persistence.entity.AppUserEntity;
import br.com.daniela.enviocupons.infrastructure.persistence.entity.UserInvitationEntity;
import br.com.daniela.enviocupons.infrastructure.persistence.repository.AppUserJpaRepository;
import br.com.daniela.enviocupons.infrastructure.persistence.repository.UserInvitationJpaRepository;
import br.com.daniela.enviocupons.infrastructure.web.dto.ActivateAccountRequest;
import br.com.daniela.enviocupons.infrastructure.web.dto.UserInvitationRequest;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserInvitationService {
    private static final Duration INVITATION_LIFETIME = Duration.ofMinutes(30);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private final AppUserJpaRepository users;
    private final UserInvitationJpaRepository invitations;
    private final PasswordEncoder passwordEncoder;
    private final WhatsAppInvitationSender invitationSender;
    private final String administratorUsername;
    private final String publicUrl;

    public UserInvitationService(
            AppUserJpaRepository users,
            UserInvitationJpaRepository invitations,
            PasswordEncoder passwordEncoder,
            WhatsAppInvitationSender invitationSender,
            @Value("${APP_USERNAME}") String administratorUsername,
            @Value("${APP_PUBLIC_URL:}") String publicUrl
    ) {
        this.users = users;
        this.invitations = invitations;
        this.passwordEncoder = passwordEncoder;
        this.invitationSender = invitationSender;
        this.administratorUsername = administratorUsername.toLowerCase(Locale.ROOT);
        this.publicUrl = publicUrl == null ? "" : publicUrl.trim().replaceAll("/+$", "");
    }

    public InvitationCreated invite(UserInvitationRequest request) {
        String username = request.username().trim().toLowerCase(Locale.ROOT);
        if (username.equals(administratorUsername) || users.existsById(username)) {
            throw new IllegalStateException("Esse nome de usuário já está em uso");
        }
        if (publicUrl.isBlank()) {
            throw new IllegalStateException("Configure APP_PUBLIC_URL antes de enviar convites");
        }
        if (!isSecurePublicUrl()) {
            throw new IllegalStateException("APP_PUBLIC_URL deve usar HTTPS; HTTP só é permitido em localhost");
        }

        Instant now = Instant.now();
        invitations.deleteByExpiresAtBefore(now);
        if (invitations.existsByUsername(username)) {
            throw new IllegalStateException("Já existe um convite pendente para esse usuário");
        }

        String token = newToken();
        Instant expiresAt = now.plus(INVITATION_LIFETIME);
        UserInvitationEntity invitation = new UserInvitationEntity(
                UUID.randomUUID(), hashToken(token), username, request.whatsapp().trim(), expiresAt);
        invitations.saveAndFlush(invitation);

        try {
            invitationSender.enviarConvite(username, invitation.getWhatsapp(),
                    publicUrl + "/setup.html#token=" + token);
        } catch (RuntimeException exception) {
            invitations.delete(invitation);
            throw exception;
        }
        return new InvitationCreated(username, expiresAt);
    }

    @Transactional
    public ActivatedAccount activate(ActivateAccountRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("As senhas informadas não coincidem");
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("A senha não pode exceder 72 bytes em UTF-8");
        }

        UserInvitationEntity invitation = invitations.findByTokenHashForUpdate(hashToken(request.token()))
                .orElseThrow(() -> new IllegalArgumentException("Convite inválido ou expirado"));
        if (!invitation.getExpiresAt().isAfter(Instant.now())) {
            throw new IllegalArgumentException("Convite inválido ou expirado");
        }
        if (users.existsById(invitation.getUsername())) {
            invitations.delete(invitation);
            throw new IllegalStateException("Esse convite não pode mais ser usado");
        }

        users.save(new AppUserEntity(invitation.getUsername(), passwordEncoder.encode(request.password())));
        invitations.delete(invitation);
        return new ActivatedAccount(invitation.getUsername());
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean isSecurePublicUrl() {
        try {
            URI uri = URI.create(publicUrl);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            boolean localHttp = "http".equalsIgnoreCase(scheme)
                    && ("localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "[::1]".equals(host));
            boolean https = "https".equalsIgnoreCase(scheme);
            String path = uri.getPath();
            return host != null && (https || localHttp)
                    && uri.getUserInfo() == null && uri.getQuery() == null && uri.getFragment() == null
                    && (path == null || path.isBlank() || path.equals("/"));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private String hashToken(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 não está disponível", exception);
        }
    }

    public record InvitationCreated(String username, Instant expiresAt) {
    }

    public record ActivatedAccount(String username) {
    }
}