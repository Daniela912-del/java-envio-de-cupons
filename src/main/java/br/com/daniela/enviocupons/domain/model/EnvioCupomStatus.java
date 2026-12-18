package br.com.daniela.enviocupons.domain.model;

public enum EnvioCupomStatus {
   PENDENTE,
   ENVIADO,
   ENTREGUE,
   FALHA;

   // $FF: synthetic method
   private static EnvioCupomStatus[] $values() {
      return new EnvioCupomStatus[]{PENDENTE, ENVIADO, ENTREGUE, FALHA};
   }
}
