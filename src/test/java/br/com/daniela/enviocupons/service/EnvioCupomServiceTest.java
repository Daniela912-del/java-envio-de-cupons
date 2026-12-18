package br.com.daniela.enviocupons.service;

import br.com.daniela.enviocupons.domain.model.Cliente;
import br.com.daniela.enviocupons.domain.model.ClienteId;
import br.com.daniela.enviocupons.domain.model.Cupom;
import br.com.daniela.enviocupons.domain.model.CupomId;
import br.com.daniela.enviocupons.domain.model.CupomStatus;
import br.com.daniela.enviocupons.domain.model.EnvioCupom;
import br.com.daniela.enviocupons.domain.model.EnvioCupomStatus;
import br.com.daniela.enviocupons.domain.repository.ClienteRepository;
import br.com.daniela.enviocupons.domain.repository.CupomRepository;
import br.com.daniela.enviocupons.domain.repository.EnvioCupomRepository;
import br.com.daniela.enviocupons.infrastructure.web.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnvioCupomServiceTest {

    @Mock
    private EnvioCupomRepository envioRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private CupomRepository cupomRepository;

    @InjectMocks
    private EnvioCupomService service;

    private Cliente cliente;
    private Cupom cupomAtivo;

    @BeforeEach
    void setUp() {
        cliente = new Cliente("Ana Silva", "ana@example.com", "11999999999");
        cupomAtivo = new Cupom(
                new CupomId(),
                "PROMO10",
                new BigDecimal("10.00"),
                CupomStatus.ATIVO
        );
    }

    @Test
    void criarSalvaEnvioQuandoClienteExisteECupomEstaAtivo() {
        when(clienteRepository.buscarPorId(cliente.getId())).thenReturn(Optional.of(cliente));
        when(cupomRepository.buscarPorId(cupomAtivo.getId())).thenReturn(Optional.of(cupomAtivo));
        when(envioRepository.salvar(any(EnvioCupom.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EnvioCupom envio = service.criar(cliente.getId(), cupomAtivo.getId());

        assertEquals(cliente.getId(), envio.getCliente().getId());
        assertEquals(cupomAtivo.getId(), envio.getCupom().getId());
        assertEquals(EnvioCupomStatus.PENDENTE, envio.getStatus());
        verify(envioRepository).salvar(envio);
    }

    @Test
    void criarFalhaQuandoClienteNaoExiste() {
        ClienteId clienteId = new ClienteId();
        when(clienteRepository.buscarPorId(clienteId)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.criar(clienteId, cupomAtivo.getId())
        );

        verify(envioRepository, never()).salvar(any(EnvioCupom.class));
    }

    @Test
    void criarFalhaQuandoCupomNaoExiste() {
        CupomId cupomId = new CupomId();
        when(clienteRepository.buscarPorId(cliente.getId())).thenReturn(Optional.of(cliente));
        when(cupomRepository.buscarPorId(cupomId)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.criar(cliente.getId(), cupomId)
        );

        verify(envioRepository, never()).salvar(any(EnvioCupom.class));
    }

    @Test
    void criarFalhaQuandoCupomNaoEstaAtivo() {
        Cupom cupomInativo = new Cupom(
                new CupomId(),
                "PROMO10",
                new BigDecimal("10.00"),
                CupomStatus.RASCUNHO
        );
        when(clienteRepository.buscarPorId(cliente.getId())).thenReturn(Optional.of(cliente));
        when(cupomRepository.buscarPorId(cupomInativo.getId())).thenReturn(Optional.of(cupomInativo));

        assertThrows(
                IllegalStateException.class,
                () -> service.criar(cliente.getId(), cupomInativo.getId())
        );

        verify(envioRepository, never()).salvar(any(EnvioCupom.class));
    }
}
