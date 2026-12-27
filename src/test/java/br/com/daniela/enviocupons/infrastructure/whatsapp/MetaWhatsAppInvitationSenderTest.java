package br.com.daniela.enviocupons.infrastructure.whatsapp;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class MetaWhatsAppInvitationSenderTest {
    @Test
    void enviaLinkTemporarioComModeloAprovadoParaWhatsAppBrasileiro() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://graph.facebook.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        MetaWhatsAppInvitationSender sender = new MetaWhatsAppInvitationSender(
                builder.build(), "test-token", "123456", "convite_acesso", "pt_BR", "v25.0");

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
                            "name": "convite_acesso",
                            "language": {"code": "pt_BR"},
                            "components": [{
                              "type": "body",
                              "parameters": [
                                {"type": "text", "text": "novo-usuario"},
                                {"type": "text", "text": "https://example.test/setup.html#token=abc"}
                              ]
                            }]
                          }
                        }
                        """))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        sender.enviarConvite("novo-usuario", "(11) 99999-9999", "https://example.test/setup.html#token=abc");

        server.verify();
    }
}