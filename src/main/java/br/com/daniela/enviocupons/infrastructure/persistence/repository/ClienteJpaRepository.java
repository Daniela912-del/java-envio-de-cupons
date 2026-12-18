package br.com.daniela.enviocupons.infrastructure.persistence.repository;

import br.com.daniela.enviocupons.infrastructure.persistence.entity.ClienteEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteJpaRepository extends JpaRepository<ClienteEntity, UUID> {
   Optional<ClienteEntity> findByEmail(String email);
}
