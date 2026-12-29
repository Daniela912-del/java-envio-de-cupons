package br.com.daniela.enviocupons.domain.model;

import java.time.LocalDateTime;

public class EnvioCupom {
   private EnvioCupomId id;
   private Cliente cliente;
   private Cupom cupom;
   private LocalDateTime dataEnvio;
   private EnvioCupomStatus status;

   public EnvioCupom(EnvioCupomId id, Cliente cliente, Cupom cupom, LocalDateTime dataEnvio, EnvioCupomStatus status) {
      ValidacaoDominio.notNull(id, "Id não pode ser nulo");
      ValidacaoDominio.notNull(cliente, "Cliente não pode ser nulo");
      ValidacaoDominio.notNull(cupom, "Cupom não pode ser nulo");
      ValidacaoDominio.notNull(dataEnvio, "Data de envio não pode ser nula");
      ValidacaoDominio.notNull(status, "Status não pode ser nulo");
      this.id = id;
      this.cliente = cliente;
      this.cupom = cupom;
      this.dataEnvio = dataEnvio;
      this.status = status;
   }

   public EnvioCupom(Cliente cliente, Cupom cupom) {
      this(new EnvioCupomId(), cliente, cupom, LocalDateTime.now(), EnvioCupomStatus.PENDENTE);
   }

   public EnvioCupomId getId() {
      return this.id;
   }

   public Cliente getCliente() {
      return this.cliente;
   }

   public Cupom getCupom() {
      return this.cupom;
   }

   public LocalDateTime getDataEnvio() {
      return this.dataEnvio;
   }

   public EnvioCupomStatus getStatus() {
      return this.status;
   }

   public void marcarComoEnviado() {
      this.status = EnvioCupomStatus.ENVIADO;
   }

   public void marcarComoFalha() {
      this.status = EnvioCupomStatus.FALHA;
   }
}
