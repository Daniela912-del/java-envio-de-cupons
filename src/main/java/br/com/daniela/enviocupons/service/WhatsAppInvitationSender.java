package br.com.daniela.enviocupons.service;

public interface WhatsAppInvitationSender {
    void enviarConvite(String username, String whatsapp, String linkConfiguracao);
}