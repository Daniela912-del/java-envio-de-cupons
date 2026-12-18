package br.com.daniela.enviocupons.domain.model;

import java.util.UUID;
import org.springframework.util.Assert;

public record CupomId(UUID id) {
   public CupomId {
      Assert.notNull(id, "Id não pode ser nulo");
   }

   public CupomId() {
      this(UUID.randomUUID());
   }
}
