package br.com.daniela.enviocupons.infrastructure.persistence.repository;

import br.com.daniela.enviocupons.infrastructure.persistence.entity.AppUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserJpaRepository extends JpaRepository<AppUserEntity, String> {
}