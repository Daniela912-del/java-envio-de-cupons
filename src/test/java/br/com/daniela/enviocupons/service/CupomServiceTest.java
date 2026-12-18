package br.com.daniela.enviocupons.service;

import br.com.daniela.enviocupons.domain.model.Cupom;
import br.com.daniela.enviocupons.domain.model.CupomStatus;
import br.com.daniela.enviocupons.domain.repository.CupomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CupomServiceTest {

    @Mock
    private CupomRepository repository;

    @InjectMocks
    private CupomService service;

    @Test
    void criarUsaStatusRascunhoQuandoStatusNaoInformado() {
        when(repository.salvar(any(Cupom.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cupom cupom = service.criar("PROMO10", new BigDecimal("10.00"));

        assertEquals("PROMO10", cupom.getCodigo());
        assertEquals(new BigDecimal("10.00"), cupom.getDescontoPercentual());
        assertEquals(CupomStatus.RASCUNHO, cupom.getStatus());
        verify(repository).salvar(cupom);
    }

    @Test
    void criarPreservaStatusInformado() {
        when(repository.salvar(any(Cupom.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cupom cupom = service.criar("PROMO10", new BigDecimal("10.00"), CupomStatus.ATIVO);

        assertEquals(CupomStatus.ATIVO, cupom.getStatus());
        verify(repository).salvar(cupom);
    }
}
