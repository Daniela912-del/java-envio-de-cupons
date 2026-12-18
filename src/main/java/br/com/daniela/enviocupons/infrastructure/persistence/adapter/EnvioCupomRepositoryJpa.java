package br.com.daniela.enviocupons.infrastructure.persistence.adapter;

import br.com.daniela.enviocupons.domain.model.ClienteId;
import br.com.daniela.enviocupons.domain.model.EnvioCupom;
import br.com.daniela.enviocupons.domain.model.EnvioCupomId;
import br.com.daniela.enviocupons.domain.repository.EnvioCupomRepository;
import br.com.daniela.enviocupons.infrastructure.persistence.entity.ClienteEntity;
import br.com.daniela.enviocupons.infrastructure.persistence.entity.CupomEntity;
import br.com.daniela.enviocupons.infrastructure.persistence.entity.EnvioCupomEntity;
import br.com.daniela.enviocupons.infrastructure.persistence.mapper.EnvioCupomMapper;
import br.com.daniela.enviocupons.infrastructure.persistence.repository.ClienteJpaRepository;
import br.com.daniela.enviocupons.infrastructure.persistence.repository.CupomJpaRepository;
import br.com.daniela.enviocupons.infrastructure.persistence.repository.EnvioCupomJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(
   readOnly = true
)
public class EnvioCupomRepositoryJpa implements EnvioCupomRepository {
   private final EnvioCupomJpaRepository repository;
   private final ClienteJpaRepository clienteRepository;
   private final CupomJpaRepository cupomRepository;

   public EnvioCupomRepositoryJpa(EnvioCupomJpaRepository repository, ClienteJpaRepository clienteRepository, CupomJpaRepository cupomRepository) {
      this.repository = repository;
      this.clienteRepository = clienteRepository;
      this.cupomRepository = cupomRepository;
   }

   @Transactional
   public EnvioCupom salvar(EnvioCupom envioCupom) {
      EnvioCupomEntity entity = EnvioCupomMapper.toEntity(envioCupom);
      ClienteEntity cliente = (ClienteEntity)this.clienteRepository.findById(envioCupom.getCliente().getId().id()).orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));
      CupomEntity cupom = (CupomEntity)this.cupomRepository.findById(envioCupom.getCupom().getId().id()).orElseThrow(() -> new IllegalArgumentException("Cupom não encontrado"));
      entity.setCliente(cliente);
      entity.setCupom(cupom);
      EnvioCupomEntity salvo = (EnvioCupomEntity)this.repository.save(entity);
      return EnvioCupomMapper.toDomain(salvo);
   }

   public Optional<EnvioCupom> buscarPorId(EnvioCupomId id) {
      return this.repository.findById(id.id()).map(EnvioCupomMapper::toDomain);
   }

   public List<EnvioCupom> buscarPorClienteId(ClienteId clienteId) {
      return this.repository.findByCliente_Id(clienteId.id()).stream().map(EnvioCupomMapper::toDomain).toList();
   }

   public List<EnvioCupom> listarTodos() {
      return this.repository.findAll().stream().map(EnvioCupomMapper::toDomain).toList();
   }

   @Transactional
   public void excluir(EnvioCupomId id) {
      this.repository.deleteById(id.id());
   }
}
