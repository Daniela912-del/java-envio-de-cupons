package br.com.daniela.enviocupons.domain.model;

public enum CupomStatus {
   RASCUNHO,
   ATIVO,
   INATIVO,
   EXPIRADO,
   ESGOTADO;

   // $FF: synthetic method
   private static CupomStatus[] $values() {
      return new CupomStatus[]{RASCUNHO, ATIVO, INATIVO, EXPIRADO, ESGOTADO};
   }
}
