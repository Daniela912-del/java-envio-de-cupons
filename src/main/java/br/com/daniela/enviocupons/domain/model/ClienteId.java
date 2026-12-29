package br.com.daniela.enviocupons.domain.model;

import java.util.UUID;

public record ClienteId(UUID id) {
   public ClienteId {
      ValidacaoDominio.notNull(id, "Id não pode ser nulo");
   }

   public ClienteId() {
      this(UUID.randomUUID());
   }
}
