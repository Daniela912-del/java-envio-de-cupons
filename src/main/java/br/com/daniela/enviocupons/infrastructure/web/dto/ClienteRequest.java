package br.com.daniela.enviocupons.infrastructure.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 20) String whatsapp,
        boolean whatsappOptIn
) {
    public ClienteRequest(String nome, String email, String whatsapp) {
        this(nome, email, whatsapp, false);
    }
}
