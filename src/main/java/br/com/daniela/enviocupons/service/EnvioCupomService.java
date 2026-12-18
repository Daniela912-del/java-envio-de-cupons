package br.com.daniela.enviocupons.service;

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
import br.com.daniela.enviocupons.infrastructure.web.exception.ResourceNotFoundException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnvioCupomService {
   private final EnvioCupomRepository envioRepository;
   private final ClienteRepository clienteRepository;
   private final CupomRepository cupomRepository;

   public EnvioCupomService(EnvioCupomRepository envioRepository, ClienteRepository clienteRepository, CupomRepository cupomRepository) {
      this.envioRepository = envioRepository;
      this.clienteRepository = clienteRepository;
      this.cupomRepository = cupomRepository;
   }

   @Transactional
   public EnvioCupom criar(ClienteId clienteId, CupomId cupomId) {
      Cliente cliente = (Cliente)this.clienteRepository.buscarPorId(clienteId).orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));
      Cupom cupom = (Cupom)this.cupomRepository.buscarPorId(cupomId).orElseThrow(() -> new ResourceNotFoundException("Cupom não encontrado"));
      if (cupom.getStatus() != CupomStatus.ATIVO) {
         throw new IllegalStateException("O cupom precisa estar ativo para ser enviado");
      } else {
         EnvioCupom envio = new EnvioCupom(cliente, cupom);
         return this.envioRepository.salvar(envio);
      }
   }

   @Transactional(
      readOnly = true
   )
   public Optional<EnvioCupom> buscarPorId(EnvioCupomId id) {
      return this.envioRepository.buscarPorId(id);
   }

   @Transactional(
      readOnly = true
   )
   public List<EnvioCupom> buscarPorClienteId(ClienteId clienteId) {
      return this.envioRepository.buscarPorClienteId(clienteId);
   }

   @Transactional(
      readOnly = true
   )
   public List<EnvioCupom> listarTodos() {
      return this.envioRepository.listarTodos();
   }

   @Transactional
   public void excluir(EnvioCupomId id) {
      this.envioRepository.excluir(id);
   }
}
