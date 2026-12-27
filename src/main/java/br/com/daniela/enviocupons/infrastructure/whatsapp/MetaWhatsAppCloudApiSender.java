package br.com.daniela.enviocupons.infrastructure.whatsapp;

import br.com.daniela.enviocupons.domain.model.Cliente;
import br.com.daniela.enviocupons.domain.model.Cupom;
import br.com.daniela.enviocupons.service.WhatsAppSendException;
import br.com.daniela.enviocupons.service.WhatsAppSender;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class MetaWhatsAppCloudApiSender implements WhatsAppSender {
   private static final int MAX_RESPONSE_ERROR_LENGTH = 1000;
   private final RestClient restClient;
   private final String accessToken;
   private final String phoneNumberId;
   private final String templateName;
   private final String templateLanguage;
   private final String apiVersion;

   @Autowired
   public MetaWhatsAppCloudApiSender(
         @Value("${WHATSAPP_ACCESS_TOKEN:}") String accessToken,
         @Value("${WHATSAPP_PHONE_NUMBER_ID:}") String phoneNumberId,
         @Value("${WHATSAPP_TEMPLATE_NAME:}") String templateName,
         @Value("${WHATSAPP_TEMPLATE_LANGUAGE:pt_BR}") String templateLanguage,
         @Value("${WHATSAPP_API_VERSION:v25.0}") String apiVersion) {
      this(RestClient.builder().baseUrl("https://graph.facebook.com").build(), accessToken, phoneNumberId, templateName, templateLanguage, apiVersion);
   }

   MetaWhatsAppCloudApiSender(
         RestClient restClient,
         String accessToken,
         String phoneNumberId,
         String templateName,
         String templateLanguage,
         String apiVersion) {
      this.restClient = restClient;
      this.accessToken = accessToken;
      this.phoneNumberId = phoneNumberId;
      this.templateName = templateName;
      this.templateLanguage = templateLanguage;
      this.apiVersion = apiVersion;
   }

   @Override
   public void enviar(Cliente cliente, Cupom cupom) {
      validarConfiguracao();
      String destinatario = normalizarTelefone(cliente.getWhatsapp());
      Map<String, Object> payload = Map.of(
            "messaging_product", "whatsapp",
            "recipient_type", "individual",
            "to", destinatario,
            "type", "template",
            "template", Map.of(
                  "name", templateName,
                  "language", Map.of("code", templateLanguage),
                  "components", List.of(Map.of(
                        "type", "body",
                        "parameters", List.of(
                              parametro(cliente.getNome()),
                              parametro(cupom.getCodigo()),
                              parametro(cupom.getDescontoPercentual().stripTrailingZeros().toPlainString())
                        )
                  ))
            )
      );

      try {
         restClient.post()
               .uri("/{version}/{phoneNumberId}/messages", apiVersion, phoneNumberId)
               .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
               .contentType(MediaType.APPLICATION_JSON)
               .body(payload)
               .retrieve()
               .toBodilessEntity();
      } catch (RestClientResponseException exception) {
         throw new WhatsAppSendException(
               "A Meta recusou o envio (HTTP " + exception.getStatusCode().value() + "): "
                     + detalhesErroMeta(exception.getResponseBodyAsString()),
               exception);
      } catch (RestClientException exception) {
         throw new WhatsAppSendException("Não foi possível conectar à Meta para enviar o cupom.", exception);
      }
   }


   private String detalhesErroMeta(String responseBody) {
      if (responseBody == null || responseBody.isBlank()) {
         return "a resposta não contém detalhes de erro";
      }

      String detalhes = responseBody.replaceAll("[\\r\\n\\t]", " ").trim();
      if (detalhes.length() > MAX_RESPONSE_ERROR_LENGTH) {
         detalhes = detalhes.substring(0, MAX_RESPONSE_ERROR_LENGTH) + "...";
      }
      return "resposta da Meta: " + detalhes;
   }

   private void validarConfiguracao() {
      if (accessToken.isBlank() || phoneNumberId.isBlank() || templateName.isBlank()) {
         throw new WhatsAppSendException("Configure WHATSAPP_ACCESS_TOKEN, WHATSAPP_PHONE_NUMBER_ID e WHATSAPP_TEMPLATE_NAME no backend.");
      }
      if (!apiVersion.matches("v\\d+\\.\\d+")) {
         throw new WhatsAppSendException("WHATSAPP_API_VERSION precisa seguir o formato vNN.N.");
      }
   }

   private String normalizarTelefone(String whatsapp) {
      String digitos = whatsapp.replaceAll("\\D", "");
      if (digitos.length() == 10 || digitos.length() == 11) {
         digitos = "55" + digitos;
      }
      if (!digitos.matches("55\\d{10,11}")) {
         throw new WhatsAppSendException("O WhatsApp do cliente precisa ter DDD e número válidos do Brasil.");
      }
      return digitos;
   }

   private Map<String, String> parametro(String texto) {
      return Map.of("type", "text", "text", texto);
   }
}