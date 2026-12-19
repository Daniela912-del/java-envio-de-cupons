package br.com.daniela.enviocupons.infrastructure.persistence.mapper;

import br.com.daniela.enviocupons.domain.model.Cliente;
import br.com.daniela.enviocupons.domain.model.ClienteId;
import br.com.daniela.enviocupons.infrastructure.persistence.entity.ClienteEntity;

public final class ClienteMapper {
   private ClienteMapper() {
   }

   public static ClienteEntity toEntity(Cliente cliente) {
      ClienteEntity entity = new ClienteEntity();
      entity.setId(cliente.getId().id());
      entity.setNome(cliente.getNome());
      entity.setEmail(cliente.getEmail());
      entity.setWhatsapp(cliente.getWhatsapp());
      entity.setWhatsappOptIn(cliente.isWhatsappOptIn());
      return entity;
   }

   public static Cliente toDomain(ClienteEntity entity) {
      return new Cliente(new ClienteId(entity.getId()), entity.getNome(), entity.getEmail(), entity.getWhatsapp(), Boolean.TRUE.equals(entity.getWhatsappOptIn()));
   }
}
