package br.com.daniela.enviocupons.domain.model;

import java.util.UUID;

public record CupomId(UUID id) {
   public CupomId {
      ValidacaoDominio.notNull(id, "Id não pode ser nulo");
   }

   public CupomId() {
      this(UUID.randomUUID());
   }
}
