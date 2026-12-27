package br.com.daniela.enviocupons.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ActivateAccountRequest(
        @NotBlank String token,
        @NotBlank @Size(min = 12, max = 72) String password,
        @NotBlank @Size(min = 12, max = 72) String confirmPassword
) {
}