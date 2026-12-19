package br.com.daniela.enviocupons.infrastructure.web.dto;

import br.com.daniela.enviocupons.domain.model.Cliente;

import java.util.UUID;

public record ClienteResponse(UUID id, String nome, String email, String whatsapp, boolean whatsappOptIn) {

    public static ClienteResponse from(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId().id(),
                cliente.getNome(),
                cliente.getEmail(),
                cliente.getWhatsapp(),
                cliente.isWhatsappOptIn()
        );
    }
}
