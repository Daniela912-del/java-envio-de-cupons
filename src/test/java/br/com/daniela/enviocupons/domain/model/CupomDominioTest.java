package br.com.daniela.enviocupons.domain.model;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CupomDominioTest {
    @Test
    void aceitaLimitesDoDesconto() {
        assertEquals(BigDecimal.ZERO, new Cupom("ZERO", BigDecimal.ZERO).getDescontoPercentual());
        assertEquals(BigDecimal.valueOf(100), new Cupom("TOTAL", BigDecimal.valueOf(100)).getDescontoPercentual());
    }

    @Test
    void rejeitaDescontosForaDoIntervalo() {
        assertThrows(IllegalArgumentException.class, () -> new Cupom("NEG", BigDecimal.valueOf(-1)));
        assertThrows(IllegalArgumentException.class, () -> new Cupom("ALTO", BigDecimal.valueOf(101)));
    }

    @Test
    void rejeitaCodigoEmBranco() {
        assertThrows(IllegalArgumentException.class, () -> new Cupom("  ", BigDecimal.TEN));
    }
}
