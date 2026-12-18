package br.com.daniela.enviocupons.domain.model;

import java.util.UUID;
import org.springframework.util.Assert;

public record ClienteId(UUID id) {
   public ClienteId {
      Assert.notNull(id, "Id não pode ser nulo");
   }

   public ClienteId() {
      this(UUID.randomUUID());
   }
}
