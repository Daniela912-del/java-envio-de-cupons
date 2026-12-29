package br.com.daniela.enviocupons;

import org.junit.jupiter.api.Test;
import br.com.daniela.enviocupons.service.WhatsAppInvitationSender;
import br.com.daniela.enviocupons.service.WhatsAppSender;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:enviocupons",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "APP_USERNAME=test-user",
        "APP_PASSWORD=test-password-123",
        "APP_PUBLIC_URL=https://test.example"
})
class EnvioCuponsApplicationTests {

    private final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
    private final HttpClient http = HttpClient.newBuilder()
            .cookieHandler(cookies)
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${local.server.port}")
    private int port;

    @MockitoBean
    private WhatsAppSender whatsAppSender;

    @MockitoBean
    private WhatsAppInvitationSender invitationSender;

    @Test
    void serveFrontend() throws Exception {
        HttpResponse<String> response = get("/");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("<h1>Gestão de cupons</h1>"));
        assertFalse(response.body().contains("id=\"login-link\""));
        assertTrue(response.body().contains("id=\"notice-message\""));
        assertTrue(response.body().contains("id=\"login-action\" href=\"/login\" hidden"));
        assertTrue(response.body().contains("id=\"coupon-preview\""));
        assertTrue(response.body().contains("textarea name=\"mensagem\""));
        assertTrue(response.body().contains("class=\"tab is-active\" type=\"button\" data-tab=\"envios\" aria-selected=\"true\""));
        assertTrue(response.body().contains("class=\"panel is-active\" id=\"panel-envios\" data-panel=\"envios\""));
        assertEquals(200, get("/app.js").statusCode());
        assertEquals(200, get("/styles.css").statusCode());
        assertEquals(200, get("/setup.html").statusCode());
        assertEquals(200, get("/setup.js").statusCode());
    }

    @Test
    void apiRequiresAuthentication() throws Exception {
        HttpResponse<String> response = get("/api/clientes");

        assertEquals(401, response.statusCode());
    }

    @Test
    void createsClientActiveCouponAndCouponDelivery() throws Exception {
        CsrfCredentials csrf = loginAndGetCsrfToken();
        HttpResponse<String> missingCsrf = postWithoutCsrf(
                "/api/clientes",
                Map.of(
                        "nome", "Ana Silva",
                        "email", "ana.csrf@example.com",
                        "whatsapp", "11999999999"
                )
        );
        assertEquals(403, missingCsrf.statusCode());

        HttpResponse<String> clientResponse = post(
                "/api/clientes",
                Map.of(
                        "nome", "Ana Silva",
                        "email", "ana.integration@example.com",
                        "whatsapp", "11999999999",
                        "whatsappOptIn", true
                ),
                csrf
        );
        assertEquals(201, clientResponse.statusCode(), clientResponse.body());
        JsonNode client = objectMapper.readTree(clientResponse.body());
        assertNotNull(client);
        assertTrue(client.get("whatsappOptIn").asBoolean());
        String clientId = client.get("id").asString();

        HttpResponse<String> couponResponse = post(
                "/api/cupons",
                Map.of(
                        "codigo", "INTEGRA10",
                        "descontoPercentual", 10,
                        "status", "ATIVO",
                        "titulo", "Oferta personalizada",
                        "mensagem", "Aproveite {desconto}% com {codigo}",
                        "validade", "2099-12-31"
                ),
                csrf
        );
        assertEquals(201, couponResponse.statusCode());
        JsonNode coupon = objectMapper.readTree(couponResponse.body());
        assertNotNull(coupon);
        assertEquals("Oferta personalizada", coupon.get("titulo").asString());
        assertEquals("Aproveite {desconto}% com {codigo}", coupon.get("mensagem").asString());
        assertEquals("2099-12-31", coupon.get("validade").asString());
        String couponId = coupon.get("id").asString();

        HttpResponse<String> sendResponse = post(
                "/api/envios-cupons",
                Map.of("clienteId", clientId, "cupomId", couponId),
                csrf
        );

        assertEquals(201, sendResponse.statusCode());
        JsonNode send = objectMapper.readTree(sendResponse.body());
        assertNotNull(send);
        assertEquals("ENVIADO", send.get("status").asString());
        assertEquals("INTEGRA10", send.get("cupom").get("codigo").asString());
    }

    @Test
    void adminCanInviteAndActivateOneTimeUserAndUserCannotInvite() throws Exception {
        CsrfCredentials adminCsrf = loginAndGetCsrfToken();
        String username = "invite-" + UUID.randomUUID().toString().substring(0, 8);
        String whatsapp = "11999999999";
        ArgumentCaptor<String> linkCaptor = ArgumentCaptor.forClass(String.class);
        doNothing().when(invitationSender).enviarConvite(eq(username), eq(whatsapp), linkCaptor.capture());

        HttpResponse<String> missingConsent = post(
                "/api/auth/invitations",
                Map.of("username", username, "whatsapp", whatsapp, "whatsappOptIn", false),
                adminCsrf
        );
        assertEquals(400, missingConsent.statusCode());

        HttpResponse<String> invitation = post(
                "/api/auth/invitations",
                Map.of("username", username, "whatsapp", whatsapp, "whatsappOptIn", true),
                adminCsrf
        );
        assertEquals(201, invitation.statusCode(), invitation.body());
        String inviteLink = linkCaptor.getValue();
        assertTrue(inviteLink.contains("/setup.html#token="));
        String token = URI.create(inviteLink).getFragment().substring("token=".length());
        assertFalse(invitation.body().contains(token));

        Map<String, String> activationRequest = Map.of(
                "token", token,
                "password", "new-secure-password-123",
                "confirmPassword", "new-secure-password-123"
        );
        CookieManager userCookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        HttpClient userHttp = HttpClient.newBuilder().cookieHandler(userCookies).build();
        JsonNode anonymousCsrf = objectMapper.readTree(get(userHttp, "/api/auth/csrf").body());
        CsrfCredentials activationCsrf = new CsrfCredentials(
                anonymousCsrf.get("headerName").asString(), anonymousCsrf.get("token").asString());
        HttpResponse<String> activated = post(userHttp, "/api/auth/activate", activationRequest, activationCsrf);
        assertEquals(200, activated.statusCode(), activated.body());
        assertTrue(activated.body().contains(username));
        assertEquals(400, post(userHttp, "/api/auth/activate", activationRequest, activationCsrf).statusCode());

        JsonNode userCsrf = objectMapper.readTree(get(userHttp, "/api/auth/csrf").body());
        String loginForm = "username=" + encode(username)
                + "&password=" + encode("new-secure-password-123")
                + "&_csrf=" + encode(userCsrf.get("token").asString());
        HttpRequest loginRequest = HttpRequest.newBuilder(uri("/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(loginForm))
                .build();
        HttpResponse<String> loginResponse = userHttp.send(loginRequest, HttpResponse.BodyHandlers.ofString());
        assertEquals(302, loginResponse.statusCode());
        JsonNode loggedInUser = objectMapper.readTree(get(userHttp, "/api/auth/me").body());
        assertEquals(username, loggedInUser.get("username").asString());
        assertFalse(loggedInUser.get("administrator").asBoolean());

        JsonNode authenticatedUserCsrf = objectMapper.readTree(get(userHttp, "/api/auth/csrf").body());
        CsrfCredentials userCsrfCredentials = new CsrfCredentials(
                authenticatedUserCsrf.get("headerName").asString(), authenticatedUserCsrf.get("token").asString());
        HttpResponse<String> forbiddenInvite = post(userHttp, "/api/auth/invitations",
                Map.of("username", "another-user", "whatsapp", whatsapp, "whatsappOptIn", true), userCsrfCredentials);
        assertEquals(403, forbiddenInvite.statusCode());
    }

    private HttpResponse<String> get(String path) throws Exception {
        return get(http, path);
    }

    private HttpResponse<String> get(HttpClient client, String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri(path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, Map<String, ?> body, CsrfCredentials csrf) throws Exception {
        return post(http, path, body, csrf);
    }

    private HttpResponse<String> post(HttpClient client, String path, Map<String, ?> body, CsrfCredentials csrf) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/json")
                .header(csrf.headerName(), csrf.token())
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> postWithoutCsrf(String path, Map<String, ?> body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri(path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .build();
        return http.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private CsrfCredentials loginAndGetCsrfToken() throws Exception {
        JsonNode csrf = readCsrfToken();
        assertNotNull(csrf);
        String token = csrf.get("token").asString();
        String form = "username=" + encode("test-user")
                + "&password=" + encode("test-password-123")
                + "&_csrf=" + encode(token);
        HttpRequest request = HttpRequest.newBuilder(uri("/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(302, response.statusCode());
        assertTrue(response.headers().firstValue("location").orElse("").endsWith("/"));
        assertEquals(200, get("/api/auth/me").statusCode());
        JsonNode authenticatedCsrf = readCsrfToken();
        assertNotNull(authenticatedCsrf);
        assertTrue(cookies.getCookieStore().getCookies().stream()
                .map(HttpCookie::getName)
                .anyMatch(name -> name.equalsIgnoreCase("XSRF-TOKEN")));
        String headerName = authenticatedCsrf.get("headerName").asString();
        String authenticatedToken = authenticatedCsrf.get("token").asString();
        return new CsrfCredentials(headerName, authenticatedToken);
    }

    private JsonNode readCsrfToken() throws Exception {
        return objectMapper.readTree(get("/api/auth/csrf").body());
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private record CsrfCredentials(String headerName, String token) {
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

}
