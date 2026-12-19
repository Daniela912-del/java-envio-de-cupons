package br.com.daniela.enviocupons.infrastructure.web.dto;

import br.com.daniela.enviocupons.domain.model.Cupom;
import br.com.daniela.enviocupons.domain.model.CupomStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CupomResponse(
        UUID id,
        String codigo,
        BigDecimal descontoPercentual,
        CupomStatus status,
        String titulo,
        String mensagem,
        LocalDate validade
) {

    public static CupomResponse from(Cupom cupom) {
        return new CupomResponse(
                cupom.getId().id(),
                cupom.getCodigo(),
                cupom.getDescontoPercentual(),
                cupom.getStatus(),
                cupom.getTitulo(),
                cupom.getMensagem(),
                cupom.getValidade()
        );
    }
}
