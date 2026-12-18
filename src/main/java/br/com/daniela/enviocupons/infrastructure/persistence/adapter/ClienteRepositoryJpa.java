package br.com.daniela.enviocupons.infrastructure.persistence.adapter;

import br.com.daniela.enviocupons.domain.model.Cliente;
import br.com.daniela.enviocupons.domain.model.ClienteId;
import br.com.daniela.enviocupons.domain.repository.ClienteRepository;
import br.com.daniela.enviocupons.infrastructure.persistence.entity.ClienteEntity;
import br.com.daniela.enviocupons.infrastructure.persistence.mapper.ClienteMapper;
import br.com.daniela.enviocupons.infrastructure.persistence.repository.ClienteJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(
   readOnly = true
)
public class ClienteRepositoryJpa implements ClienteRepository {
   private final ClienteJpaRepository repository;

   public ClienteRepositoryJpa(ClienteJpaRepository repository) {
      this.repository = repository;
   }

   @Transactional
   public Cliente salvar(Cliente cliente) {
      ClienteEntity entity = ClienteMapper.toEntity(cliente);
      ClienteEntity salvo = (ClienteEntity)this.repository.save(entity);
      return ClienteMapper.toDomain(salvo);
   }

   public Optional<Cliente> buscarPorId(ClienteId id) {
      return this.repository.findById(id.id()).map(ClienteMapper::toDomain);
   }

   public Optional<Cliente> buscarPorEmail(String email) {
      return this.repository.findByEmail(email).map(ClienteMapper::toDomain);
   }

   public List<Cliente> listarTodos() {
      return this.repository.findAll().stream().map(ClienteMapper::toDomain).toList();
   }

   @Transactional
   public void excluir(ClienteId id) {
      this.repository.deleteById(id.id());
   }
}
