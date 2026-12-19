package br.com.daniela.enviocupons.service;

import br.com.daniela.enviocupons.domain.model.Cupom;
import br.com.daniela.enviocupons.domain.model.CupomId;
import br.com.daniela.enviocupons.domain.model.CupomStatus;
import br.com.daniela.enviocupons.domain.repository.CupomRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CupomService {
   private final CupomRepository repository;

   public CupomService(CupomRepository repository) {
      this.repository = repository;
   }

   @Transactional
   public Cupom criar(String codigo, BigDecimal descontoPercentual) {
      return this.criar(codigo, descontoPercentual, CupomStatus.RASCUNHO);
   }

   @Transactional
   public Cupom criar(String codigo, BigDecimal descontoPercentual, CupomStatus status) {
      return this.criar(codigo, descontoPercentual, status, null, null, null);
   }

   @Transactional
   public Cupom criar(String codigo, BigDecimal descontoPercentual, CupomStatus status, String titulo, String mensagem, LocalDate validade) {
      LocalDate validadeFinal = validade == null ? LocalDate.now().plusDays(7) : validade;
      Cupom cupom = new Cupom(new CupomId(), codigo, descontoPercentual, status, titulo, mensagem, validadeFinal);
      return this.repository.salvar(cupom);
   }

   @Transactional(
      readOnly = true
   )
   public Optional<Cupom> buscarPorId(CupomId id) {
      return this.repository.buscarPorId(id);
   }

   @Transactional(
      readOnly = true
   )
   public Optional<Cupom> buscarPorCodigo(String codigo) {
      return this.repository.buscarPorCodigo(codigo);
   }

   @Transactional(
      readOnly = true
   )
   public List<Cupom> listarTodos() {
      return this.repository.listarTodos();
   }

   @Transactional
   public void excluir(CupomId id) {
      this.repository.excluir(id);
   }
}
