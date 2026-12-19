package br.com.daniela.enviocupons.infrastructure.persistence.mapper;

import br.com.daniela.enviocupons.domain.model.Cupom;
import br.com.daniela.enviocupons.domain.model.CupomId;
import br.com.daniela.enviocupons.infrastructure.persistence.entity.CupomEntity;

public final class CupomMapper {
   private CupomMapper() {
   }

   public static CupomEntity toEntity(Cupom cupom) {
      CupomEntity entity = new CupomEntity();
      entity.setId(cupom.getId().id());
      entity.setCodigo(cupom.getCodigo());
      entity.setDescontoPercentual(cupom.getDescontoPercentual());
      entity.setStatus(cupom.getStatus());
      entity.setTitulo(cupom.getTitulo());
      entity.setMensagem(cupom.getMensagem());
      entity.setValidade(cupom.getValidade());
      return entity;
   }

   public static Cupom toDomain(CupomEntity entity) {
      return new Cupom(new CupomId(entity.getId()), entity.getCodigo(), entity.getDescontoPercentual(), entity.getStatus(), entity.getTitulo(), entity.getMensagem(), entity.getValidade());
   }
}
