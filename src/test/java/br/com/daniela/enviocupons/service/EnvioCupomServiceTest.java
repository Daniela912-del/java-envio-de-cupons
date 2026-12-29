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
import br.com.daniela.enviocupons.application.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class EnvioCupomServiceTest {

    @Mock
    private EnvioCupomRepository envioRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private CupomRepository cupomRepository;

    @Mock
    private WhatsAppSender whatsAppSender;

    private EnvioCupomService service;

    private Cliente cliente;
    private Cupom cupomAtivo;

    @BeforeEach
    void setUp() {
        service = new EnvioCupomService(envioRepository, clienteRepository, cupomRepository,
                whatsAppSender, new EnvioCupomRegistroService(envioRepository));
        cliente = new Cliente("Ana Silva", "ana@example.com", "11999999999", true);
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
        assertEquals(EnvioCupomStatus.ENVIADO, envio.getStatus());
        verify(whatsAppSender).enviar(cliente, cupomAtivo);
        verify(envioRepository, times(2)).salvar(envio);
    }

    @Test
    void criarRegistraFalhaQuandoWhatsAppRecusaEnvio() {
        when(clienteRepository.buscarPorId(cliente.getId())).thenReturn(Optional.of(cliente));
        when(cupomRepository.buscarPorId(cupomAtivo.getId())).thenReturn(Optional.of(cupomAtivo));
        when(envioRepository.salvar(any(EnvioCupom.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new WhatsAppSendException("Falha simulada"))
                .when(whatsAppSender).enviar(cliente, cupomAtivo);

        EnvioCupom envio = service.criar(cliente.getId(), cupomAtivo.getId());

        assertEquals(EnvioCupomStatus.FALHA, envio.getStatus());
        verify(envioRepository, times(2)).salvar(envio);
        verify(whatsAppSender, times(1)).enviar(cliente, cupomAtivo);
    }

    @Test
    void naoReenviaQuandoRegistroDoResultadoFalha() {
        when(clienteRepository.buscarPorId(cliente.getId())).thenReturn(Optional.of(cliente));
        when(cupomRepository.buscarPorId(cupomAtivo.getId())).thenReturn(Optional.of(cupomAtivo));
        when(envioRepository.salvar(any(EnvioCupom.class)))
                .thenAnswer(invocation -> invocation.getArgument(0))
                .thenThrow(new IllegalStateException("Falha ao registrar resultado"));

        assertThrows(IllegalStateException.class, () -> service.criar(cliente.getId(), cupomAtivo.getId()));
        verify(whatsAppSender, times(1)).enviar(cliente, cupomAtivo);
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
        verify(whatsAppSender, never()).enviar(any(), any());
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

    @Test
    void criarFalhaQuandoCupomEstaVencido() {
        Cupom cupomVencido = new Cupom(
                new CupomId(),
                "PROMO10",
                new BigDecimal("10.00"),
                CupomStatus.ATIVO,
                "Oferta especial",
                "Use {codigo} para obter {desconto}%",
                LocalDate.now().minusDays(1)
        );
        when(clienteRepository.buscarPorId(cliente.getId())).thenReturn(Optional.of(cliente));
        when(cupomRepository.buscarPorId(cupomVencido.getId())).thenReturn(Optional.of(cupomVencido));

        assertThrows(
                IllegalStateException.class,
                () -> service.criar(cliente.getId(), cupomVencido.getId())
        );

        verify(envioRepository, never()).salvar(any(EnvioCupom.class));
        verify(whatsAppSender, never()).enviar(any(), any());
    }

    @Test
    void criarFalhaQuandoClienteNaoAutorizouWhatsApp() {
        Cliente clienteSemAutorizacao = new Cliente("Ana Silva", "ana@example.com", "11999999999");
        when(clienteRepository.buscarPorId(clienteSemAutorizacao.getId())).thenReturn(Optional.of(clienteSemAutorizacao));
        when(cupomRepository.buscarPorId(cupomAtivo.getId())).thenReturn(Optional.of(cupomAtivo));

        assertThrows(
                IllegalStateException.class,
                () -> service.criar(clienteSemAutorizacao.getId(), cupomAtivo.getId())
        );

        verify(envioRepository, never()).salvar(any(EnvioCupom.class));
        verify(whatsAppSender, never()).enviar(any(), any());
    }
}
