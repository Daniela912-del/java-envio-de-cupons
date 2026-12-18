package br.com.daniela.enviocupons.infrastructure.web.dto;

import br.com.daniela.enviocupons.domain.model.EnvioCupom;
import br.com.daniela.enviocupons.domain.model.EnvioCupomStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record EnvioCupomResponse(
        UUID id,
        ClienteResponse cliente,
        CupomResponse cupom,
        LocalDateTime dataEnvio,
        EnvioCupomStatus status
) {

    public static EnvioCupomResponse from(EnvioCupom envio) {
        return new EnvioCupomResponse(
                envio.getId().id(),
                ClienteResponse.from(envio.getCliente()),
                CupomResponse.from(envio.getCupom()),
                envio.getDataEnvio(),
                envio.getStatus()
        );
    }
}
