package br.com.daniela.enviocupons.service;

import br.com.daniela.enviocupons.domain.model.Cliente;
import br.com.daniela.enviocupons.domain.model.Cupom;

public interface WhatsAppSender {
   void enviar(Cliente cliente, Cupom cupom);
}