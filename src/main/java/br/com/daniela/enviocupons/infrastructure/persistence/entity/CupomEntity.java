package br.com.daniela.enviocupons.infrastructure.persistence.entity;

import br.com.daniela.enviocupons.domain.model.CupomStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
   name = "cupons"
)
public class CupomEntity {
   @Id
   @Column(
      nullable = false
   )
   private UUID id;
   @Column(
      nullable = false,
      unique = true,
      length = 50
   )
   private String codigo;
   @Column(
      nullable = false,
      precision = 5,
      scale = 2
   )
   private BigDecimal descontoPercentual;
   @Enumerated(EnumType.STRING)
   @Column(
      nullable = false,
      length = 20
   )
   private CupomStatus status;

   public UUID getId() {
      return this.id;
   }

   public void setId(UUID id) {
      this.id = id;
   }

   public String getCodigo() {
      return this.codigo;
   }

   public void setCodigo(String codigo) {
      this.codigo = codigo;
   }

   public BigDecimal getDescontoPercentual() {
      return this.descontoPercentual;
   }

   public void setDescontoPercentual(BigDecimal descontoPercentual) {
      this.descontoPercentual = descontoPercentual;
   }

   public CupomStatus getStatus() {
      return this.status;
   }

   public void setStatus(CupomStatus status) {
      this.status = status;
   }
}
