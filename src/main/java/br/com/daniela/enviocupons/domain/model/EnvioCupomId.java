package br.com.daniela.enviocupons.domain.model;

import java.util.UUID;
import org.springframework.util.Assert;

public record EnvioCupomId(UUID id) {
   public EnvioCupomId {
      Assert.notNull(id, "Id não pode ser nulo");
   }

   public EnvioCupomId() {
      this(UUID.randomUUID());
   }
}
