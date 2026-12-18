package br.com.daniela.enviocupons.infrastructure.persistence.repository;

import br.com.daniela.enviocupons.infrastructure.persistence.entity.CupomEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CupomJpaRepository extends JpaRepository<CupomEntity, UUID> {
   Optional<CupomEntity> findByCodigo(String codigo);
}
