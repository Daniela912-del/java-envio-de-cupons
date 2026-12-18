package br.com.daniela.enviocupons.infrastructure.persistence.repository;

import br.com.daniela.enviocupons.infrastructure.persistence.entity.EnvioCupomEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnvioCupomJpaRepository extends JpaRepository<EnvioCupomEntity, UUID> {
   List<EnvioCupomEntity> findByCliente_Id(UUID clienteId);
}
