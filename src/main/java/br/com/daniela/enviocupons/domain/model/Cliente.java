package br.com.daniela.enviocupons.domain.model;

import org.springframework.util.Assert;

public class Cliente {
   private ClienteId id;
   private String nome;
   private String email;
   private String whatsapp;

   public Cliente(ClienteId id, String nome, String email, String whatsapp) {
      Assert.notNull(id, "Id não pode ser nulo");
      Assert.hasText(nome, "Nome não pode ser vazio");
      Assert.hasText(email, "Email não pode ser vazio");
      Assert.hasText(whatsapp, "Whatsapp não pode ser vazio");
      this.id = id;
      this.nome = nome;
      this.email = email;
      this.whatsapp = whatsapp;
   }

   public Cliente(String nome, String email, String whatsapp) {
      this(new ClienteId(), nome, email, whatsapp);
   }

   public ClienteId getId() {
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
}
