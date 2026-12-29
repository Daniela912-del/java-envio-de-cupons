package br.com.daniela.enviocupons.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Cupom {
   public static final String DEFAULT_TITULO = "Uma oferta especial para você!";
   public static final String DEFAULT_MENSAGEM = "Aproveite {desconto}% de desconto usando o código {codigo}.";
   private CupomId id;
   private String codigo;
   private BigDecimal descontoPercentual;
   private CupomStatus status;
   private String titulo;
   private String mensagem;
   private LocalDate validade;

   public Cupom(CupomId id, String codigo, BigDecimal descontoPercentual, CupomStatus status) {
      this(id, codigo, descontoPercentual, status, DEFAULT_TITULO, DEFAULT_MENSAGEM, LocalDate.now().plusDays(7));
   }

   public Cupom(CupomId id, String codigo, BigDecimal descontoPercentual, CupomStatus status, String titulo, String mensagem, LocalDate validade) {
      ValidacaoDominio.notNull(id, "Id não pode ser nulo");
      ValidacaoDominio.hasText(codigo, "Código não pode ser vazio");
      ValidacaoDominio.notNull(descontoPercentual, "Desconto percentual não pode ser nulo");
      ValidacaoDominio.notNull(status, "Status não pode ser nulo");
      ValidacaoDominio.isTrue(descontoPercentual.compareTo(BigDecimal.ZERO) >= 0, "Desconto percentual não pode ser negativo");
      ValidacaoDominio.isTrue(descontoPercentual.compareTo(BigDecimal.valueOf(100L)) <= 0, "Desconto percentual não pode ser maior que 100");
      this.titulo = titulo == null || titulo.isBlank() ? DEFAULT_TITULO : titulo.trim();
      this.mensagem = mensagem == null || mensagem.isBlank() ? DEFAULT_MENSAGEM : mensagem.trim();
      ValidacaoDominio.isTrue(this.titulo.length() <= 100, "Título não pode ter mais de 100 caracteres");
      ValidacaoDominio.isTrue(this.mensagem.length() <= 500, "Mensagem não pode ter mais de 500 caracteres");
      this.validade = validade;
      this.id = id;
      this.codigo = codigo;
      this.descontoPercentual = descontoPercentual;
      this.status = status;
   }

   public Cupom(String codigo, BigDecimal descontoPercentual) {
      this(new CupomId(), codigo, descontoPercentual, CupomStatus.RASCUNHO);
   }

   public CupomId getId() {
      return this.id;
   }

   public String getCodigo() {
      return this.codigo;
   }

   public BigDecimal getDescontoPercentual() {
      return this.descontoPercentual;
   }

   public CupomStatus getStatus() {
      return this.status;
   }

   public String getTitulo() {
      return this.titulo;
   }

   public String getMensagem() {
      return this.mensagem;
   }

   public LocalDate getValidade() {
      return this.validade;
   }
}
