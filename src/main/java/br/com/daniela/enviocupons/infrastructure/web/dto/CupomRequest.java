package br.com.daniela.enviocupons.infrastructure.web.dto;

import br.com.daniela.enviocupons.domain.model.CupomStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CupomRequest(
        @NotBlank @Size(max = 50) String codigo,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal descontoPercentual,
        CupomStatus status
) {
}
