package br.com.daniela.enviocupons.infrastructure.web.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserInvitationRequest(
        @NotBlank @Size(max = 64) @Pattern(regexp = "[A-Za-z0-9._-]+") String username,
        @NotBlank @Size(max = 20) String whatsapp,
        @AssertTrue(message = "É necessário confirmar que a pessoa autorizou receber o convite pelo WhatsApp") boolean whatsappOptIn
) {
}