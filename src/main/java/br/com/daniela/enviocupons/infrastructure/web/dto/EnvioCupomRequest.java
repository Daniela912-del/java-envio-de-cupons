package br.com.daniela.enviocupons.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record EnvioCupomRequest(
        @NotNull UUID clienteId,
        @NotNull UUID cupomId
) {
}
