package br.com.daniela.enviocupons.domain.model;

/** Validações internas do domínio, independentes de frameworks. */
final class ValidacaoDominio {
    private ValidacaoDominio() {}

    static void notNull(Object valor, String mensagem) {
        isTrue(valor != null, mensagem);
    }

    static void hasText(String valor, String mensagem) {
        isTrue(valor != null && !valor.isBlank(), mensagem);
    }

    static void isTrue(boolean condicao, String mensagem) {
        if (!condicao) throw new IllegalArgumentException(mensagem);
    }
}
