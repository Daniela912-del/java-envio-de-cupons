package br.com.daniela.enviocupons.infrastructure.persistence.adapter;

import br.com.daniela.enviocupons.domain.model.Cupom;
import br.com.daniela.enviocupons.domain.model.CupomId;
import br.com.daniela.enviocupons.domain.repository.CupomRepository;
import br.com.daniela.enviocupons.infrastructure.persistence.entity.CupomEntity;
import br.com.daniela.enviocupons.infrastructure.persistence.mapper.CupomMapper;
import br.com.daniela.enviocupons.infrastructure.persistence.repository.CupomJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class CupomRepositoryJpa implements CupomRepository {
   private final CupomJpaRepository repository;

   public CupomRepositoryJpa(CupomJpaRepository repository) {
      this.repository = repository;
   }

   public Cupom salvar(Cupom cupom) {
      CupomEntity entity = CupomMapper.toEntity(cupom);
      CupomEntity salva = (CupomEntity)this.repository.save(entity);
      return CupomMapper.toDomain(salva);
   }

   public Optional<Cupom> buscarPorId(CupomId id) {
      return this.repository.findById(id.id()).map(CupomMapper::toDomain);
   }

   public Optional<Cupom> buscarPorCodigo(String codigo) {
      return this.repository.findByCodigo(codigo).map(CupomMapper::toDomain);
   }

   public List<Cupom> listarTodos() {
      return this.repository.findAll().stream().map(CupomMapper::toDomain).toList();
   }

   public void excluir(CupomId id) {
      this.repository.deleteById(id.id());
   }
}
