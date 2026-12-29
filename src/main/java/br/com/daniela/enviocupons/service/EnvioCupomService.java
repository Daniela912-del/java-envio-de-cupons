package br.com.daniela.enviocupons.service;

import br.com.daniela.enviocupons.application.exception.ResourceNotFoundException;
import br.com.daniela.enviocupons.domain.model.Cliente;
import br.com.daniela.enviocupons.domain.model.ClienteId;
import br.com.daniela.enviocupons.domain.model.Cupom;
import br.com.daniela.enviocupons.domain.model.CupomId;
import br.com.daniela.enviocupons.domain.model.CupomStatus;
import br.com.daniela.enviocupons.domain.model.EnvioCupom;
import br.com.daniela.enviocupons.domain.model.EnvioCupomId;
import br.com.daniela.enviocupons.domain.repository.ClienteRepository;
import br.com.daniela.enviocupons.domain.repository.CupomRepository;
import br.com.daniela.enviocupons.domain.repository.EnvioCupomRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnvioCupomService {
    private static final Logger LOGGER = LoggerFactory.getLogger(EnvioCupomService.class);
    private final EnvioCupomRepository envioRepository;
    private final ClienteRepository clienteRepository;
    private final CupomRepository cupomRepository;
    private final WhatsAppSender whatsAppSender;
    private final EnvioCupomRegistroService registro;

    public EnvioCupomService(EnvioCupomRepository envioRepository, ClienteRepository clienteRepository,
            CupomRepository cupomRepository, WhatsAppSender whatsAppSender, EnvioCupomRegistroService registro) {
        this.envioRepository = envioRepository;
        this.clienteRepository = clienteRepository;
        this.cupomRepository = cupomRepository;
        this.whatsAppSender = whatsAppSender;
        this.registro = registro;
    }

    public EnvioCupom criar(ClienteId clienteId, CupomId cupomId) {
        Cliente cliente = clienteRepository.buscarPorId(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));
        Cupom cupom = cupomRepository.buscarPorId(cupomId)
                .orElseThrow(() -> new ResourceNotFoundException("Cupom não encontrado"));
        if (!cliente.isWhatsappOptIn()) {
            throw new IllegalStateException("O cliente precisa autorizar o recebimento de mensagens pelo WhatsApp");
        }
        if (cupom.getStatus() != CupomStatus.ATIVO) {
            throw new IllegalStateException("O cupom precisa estar ativo para ser enviado");
        }
        if (cupom.getValidade() != null && cupom.getValidade().isBefore(LocalDate.now())) {
            throw new IllegalStateException("O cupom está fora da validade");
        }

        // Persiste a tentativa antes da chamada externa. Não há repetição automática.
        EnvioCupom envio = registro.registrar(new EnvioCupom(cliente, cupom));
        try {
            whatsAppSender.enviar(cliente, cupom);
            envio.marcarComoEnviado();
        } catch (WhatsAppSendException exception) {
            LOGGER.warn("Falha ao enviar cupom pelo WhatsApp: {}", exception.getMessage());
            envio.marcarComoFalha();
        }
        return registro.registrar(envio);
    }

    @Transactional(readOnly = true)
    public Optional<EnvioCupom> buscarPorId(EnvioCupomId id) {
        return envioRepository.buscarPorId(id);
    }

    @Transactional(readOnly = true)
    public List<EnvioCupom> buscarPorClienteId(ClienteId clienteId) {
        return envioRepository.buscarPorClienteId(clienteId);
    }

    @Transactional(readOnly = true)
    public List<EnvioCupom> listarTodos() {
        return envioRepository.listarTodos();
    }

    @Transactional
    public void excluir(EnvioCupomId id) {
        envioRepository.excluir(id);
    }
}
