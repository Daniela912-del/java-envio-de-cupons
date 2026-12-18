package br.com.daniela.enviocupons.infrastructure.persistence.entity;

import br.com.daniela.enviocupons.domain.model.EnvioCupomStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
   name = "envios_cupom"
)
public class EnvioCupomEntity {
   @Id
   @Column(
      nullable = false
   )
   private UUID id;
   @ManyToOne(
      fetch = FetchType.LAZY,
      optional = false
   )
   @JoinColumn(
      name = "cliente_id",
      nullable = false,
      foreignKey = @ForeignKey(
   name = "fk_envio_cliente"
)
   )
   private ClienteEntity cliente;
   @ManyToOne(
      fetch = FetchType.LAZY,
      optional = false
   )
   @JoinColumn(
      name = "cupom_id",
      nullable = false,
      foreignKey = @ForeignKey(
   name = "fk_envio_cupom"
)
   )
   private CupomEntity cupom;
   @Column(
      nullable = false
   )
   private LocalDateTime dataEnvio;
   @Enumerated(EnumType.STRING)
   @Column(
      nullable = false,
      length = 20
   )
   private EnvioCupomStatus status;

   public UUID getId() {
      return this.id;
   }

   public void setId(UUID id) {
      this.id = id;
   }

   public ClienteEntity getCliente() {
      return this.cliente;
   }

   public void setCliente(ClienteEntity cliente) {
      this.cliente = cliente;
   }

   public CupomEntity getCupom() {
      return this.cupom;
   }

   public void setCupom(CupomEntity cupom) {
      this.cupom = cupom;
   }

   public LocalDateTime getDataEnvio() {
      return this.dataEnvio;
   }

   public void setDataEnvio(LocalDateTime dataEnvio) {
      this.dataEnvio = dataEnvio;
   }

   public EnvioCupomStatus getStatus() {
      return this.status;
   }

   public void setStatus(EnvioCupomStatus status) {
      this.status = status;
   }
}
