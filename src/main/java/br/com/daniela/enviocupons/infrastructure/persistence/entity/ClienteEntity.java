package br.com.daniela.enviocupons.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(
   name = "clientes"
)
public class ClienteEntity {
   @Id
   @Column(
      nullable = false
   )
   private UUID id;
   @Column(
      nullable = false,
      length = 150
   )
   private String nome;
   @Column(
      nullable = false,
      unique = true,
      length = 255
   )
   private String email;
   @Column(
      nullable = false,
      length = 20
   )
   private String whatsapp;
   @Column(name = "whatsapp_opt_in")
   private Boolean whatsappOptIn;

   public UUID getId() {
      return this.id;
   }

   public String getNome() {
      return this.nome;
   }

   public String getEmail() {
      return this.email;
   }

   public String getWhatsapp() {
      return this.whatsapp;
   }

   public Boolean getWhatsappOptIn() {
      return this.whatsappOptIn;
   }

   public void setId(UUID id) {
      this.id = id;
   }

   public void setNome(String nome) {
      this.nome = nome;
   }

   public void setEmail(String email) {
      this.email = email;
   }

   public void setWhatsapp(String whatsapp) {
      this.whatsapp = whatsapp;
   }

   public void setWhatsappOptIn(Boolean whatsappOptIn) {
      this.whatsappOptIn = whatsappOptIn;
   }
}
