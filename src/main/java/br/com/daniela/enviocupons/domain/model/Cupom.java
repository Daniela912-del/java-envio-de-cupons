package br.com.daniela.enviocupons.domain.model;

import java.math.BigDecimal;
import org.springframework.util.Assert;

public class Cupom {
   private CupomId id;
   private String codigo;
   private BigDecimal descontoPercentual;
   private CupomStatus status;

   public Cupom(CupomId id, String codigo, BigDecimal descontoPercentual, CupomStatus status) {
      Assert.notNull(id, "Id não pode ser nulo");
      Assert.hasText(codigo, "Código não pode ser vazio");
      Assert.notNull(descontoPercentual, "Desconto percentual não pode ser nulo");
      Assert.notNull(status, "Status não pode ser nulo");
      Assert.isTrue(descontoPercentual.compareTo(BigDecimal.ZERO) >= 0, "Desconto percentual não pode ser negativo");
      Assert.isTrue(descontoPercentual.compareTo(BigDecimal.valueOf(100L)) <= 0, "Desconto percentual não pode ser maior que 100");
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
}
