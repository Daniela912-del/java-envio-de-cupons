package br.com.daniela.enviocupons.domain.model;

import java.util.UUID;

public record EnvioCupomId(UUID id) {
   public EnvioCupomId {
      ValidacaoDominio.notNull(id, "Id não pode ser nulo");
   }

   public EnvioCupomId() {
      this(UUID.randomUUID());
   }
}
