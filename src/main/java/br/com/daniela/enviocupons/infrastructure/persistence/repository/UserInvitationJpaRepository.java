package br.com.daniela.enviocupons.infrastructure.persistence.repository;

import br.com.daniela.enviocupons.infrastructure.persistence.entity.UserInvitationEntity;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserInvitationJpaRepository extends JpaRepository<UserInvitationEntity, UUID> {
    boolean existsByUsername(String username);

    void deleteByExpiresAtBefore(Instant instant);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select invitation from UserInvitationEntity invitation where invitation.tokenHash = :tokenHash")
    Optional<UserInvitationEntity> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);
}