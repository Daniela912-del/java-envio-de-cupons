package br.com.daniela.enviocupons.infrastructure.whatsapp;

import br.com.daniela.enviocupons.domain.model.Cliente;
import br.com.daniela.enviocupons.domain.model.Cupom;
import br.com.daniela.enviocupons.domain.model.CupomId;
import br.com.daniela.enviocupons.domain.model.CupomStatus;
import br.com.daniela.enviocupons.service.WhatsAppSendException;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

class MetaWhatsAppCloudApiSenderTest {
   private MockRestServiceServer server;
   private MetaWhatsAppCloudApiSender sender;

   @BeforeEach
   void setUp() {
      RestClient.Builder builder = RestClient.builder().baseUrl("https://graph.facebook.com");
      server = MockRestServiceServer.bindTo(builder).build();
      sender = new MetaWhatsAppCloudApiSender(builder.build(), "test-token", "123456", "cupom_oferta", "pt_BR", "v25.0");
   }

   @Test
   void enviaTemplateAClienteComTelefoneBrasileiro() {
      server.expect(requestTo("https://graph.facebook.com/v25.0/123456/messages"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(header("Authorization", "Bearer test-token"))
            .andExpect(content().json("""
                  {
                    "messaging_product": "whatsapp",
                    "recipient_type": "individual",
                    "to": "5511999999999",
                    "type": "template",
                    "template": {
                      "name": "cupom_oferta",
                      "language": {"code": "pt_BR"},
                      "components": [{
                        "type": "body",
                        "parameters": [
                          {"type": "text", "text": "Ana Silva"},
                          {"type": "text", "text": "PROMO10"},
                          {"type": "text", "text": "10"}
                        ]
                      }]
                    }
                  }
                  """))
            .andRespond(withSuccess("{\"messages\":[{\"id\":\"wamid.test\"}]}", MediaType.APPLICATION_JSON));

      sender.enviar(
            new Cliente("Ana Silva", "ana@example.com", "(11) 99999-9999"),
            new Cupom(new CupomId(), "PROMO10", new BigDecimal("10.00"), CupomStatus.ATIVO)
      );

      server.verify();
   }

   @Test
   void incluiDetalhesDaMetaQuandoEnvioForRecusado() {
      server.expect(requestTo("https://graph.facebook.com/v25.0/123456/messages"))
            .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                  .contentType(MediaType.APPLICATION_JSON)
                  .body("""
                        {
                          "error": {
                            "message": "(#132000) Number of parameters does not match the expected number",
                            "type": "OAuthException",
                            "code": 132000,
                            "error_subcode": 2494010,
                            "fbtrace_id": "trace-test-123"
                          }
                        }
                        """));

      WhatsAppSendException exception = assertThrows(WhatsAppSendException.class, () -> sender.enviar(
            new Cliente("Ana Silva", "ana@example.com", "(11) 99999-9999"),
            new Cupom(new CupomId(), "PROMO10", new BigDecimal("10.00"), CupomStatus.ATIVO)
      ));

      assertTrue(exception.getMessage().contains("(#132000) Number of parameters does not match the expected number"));
      assertTrue(exception.getMessage().contains("132000"));
      assertTrue(exception.getMessage().contains("trace-test-123"));
      assertFalse(exception.getMessage().contains("test-token"));
      server.verify();
   }

   @Test
   void usaDiagnosticoBasicoQuandoMetaNaoRetornaDetalhesJson() {
      server.expect(requestTo("https://graph.facebook.com/v25.0/123456/messages"))
            .andRespond(withStatus(HttpStatus.BAD_REQUEST));

      WhatsAppSendException exception = assertThrows(WhatsAppSendException.class, () -> sender.enviar(
            new Cliente("Ana Silva", "ana@example.com", "(11) 99999-9999"),
            new Cupom(new CupomId(), "PROMO10", new BigDecimal("10.00"), CupomStatus.ATIVO)
      ));

      assertTrue(exception.getMessage().contains("HTTP 400"));
      assertTrue(exception.getMessage().contains("a resposta não contém detalhes de erro"));
      server.verify();
   }

   @Test
   void rejeitaTelefoneSemDddBrasileiro() {
      assertThrows(WhatsAppSendException.class, () -> sender.enviar(
            new Cliente("Ana Silva", "ana@example.com", "99999"),
            new Cupom(new CupomId(), "PROMO10", new BigDecimal("10.00"), CupomStatus.ATIVO)
      ));
      server.verify();
   }
}