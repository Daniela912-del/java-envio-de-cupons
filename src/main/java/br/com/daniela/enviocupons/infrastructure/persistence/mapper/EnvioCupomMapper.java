package br.com.daniela.enviocupons.infrastructure.persistence.mapper;

import br.com.daniela.enviocupons.domain.model.EnvioCupom;
import br.com.daniela.enviocupons.domain.model.EnvioCupomId;
import br.com.daniela.enviocupons.infrastructure.persistence.entity.EnvioCupomEntity;

public final class EnvioCupomMapper {
   private EnvioCupomMapper() {
   }

   public static EnvioCupomEntity toEntity(EnvioCupom envioCupom) {
      EnvioCupomEntity entity = new EnvioCupomEntity();
      entity.setId(envioCupom.getId().id());
      entity.setCliente(ClienteMapper.toEntity(envioCupom.getCliente()));
      entity.setCupom(CupomMapper.toEntity(envioCupom.getCupom()));
      entity.setDataEnvio(envioCupom.getDataEnvio());
      entity.setStatus(envioCupom.getStatus());
      return entity;
   }

   public static EnvioCupom toDomain(EnvioCupomEntity entity) {
      return new EnvioCupom(new EnvioCupomId(entity.getId()), ClienteMapper.toDomain(entity.getCliente()), CupomMapper.toDomain(entity.getCupom()), entity.getDataEnvio(), entity.getStatus());
   }
}
