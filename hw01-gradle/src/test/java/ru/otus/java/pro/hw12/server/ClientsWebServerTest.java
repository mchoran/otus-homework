package ru.otus.java.pro.hw12.server;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.otus.java.pro.hw10.crm.model.Client;
import ru.otus.java.pro.hw10.crm.service.DbServiceClient;
import ru.otus.java.pro.hw12.services.AdminAuthService;
import ru.otus.java.pro.hw12.services.TemplateProcessorImpl;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientsWebServerTest {

    private ClientsWebServer server;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void setUp() throws Exception {
        server = new ClientsWebServer(
                0,
                new AdminAuthService(),
                new InMemoryDbServiceClient(),
                new TemplateProcessorImpl("/hw12/templates"));
        server.start();
        baseUrl = "http://localhost:" + server.getPort();
        client = HttpClient.newBuilder()
                .cookieHandler(new CookieManager())
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    @AfterEach
    void tearDown() throws Exception {
        server.stop();
    }

    @Test
    void startPageContainsAdminLoginForm() throws Exception {
        HttpResponse<String> response = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/")).GET().build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode(), response.headers().map().toString());
        assertTrue(response.body().contains("action=\"/login\""));
        assertTrue(response.body().contains("admin"));
    }

    @Test
    void clientsPageRequiresAuthentication() throws Exception {
        HttpResponse<String> clients = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/clients")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        HttpResponse<String> api = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/api/clients")).GET().build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(302, clients.statusCode());
        assertTrue(clients.headers().firstValue("Location").orElseThrow().endsWith("/login"));
        assertEquals(302, api.statusCode());
        assertTrue(api.headers().firstValue("Location").orElseThrow().endsWith("/login"));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        HttpResponse<String> response = post(
                "/login",
                "login=admin&password=wrong");

        assertEquals(401, response.statusCode());
        assertTrue(response.body().contains("Неверный логин или пароль"));
    }

    @Test
    void adminCanCreateClientAndSeeTheList() throws Exception {
        HttpResponse<String> login = post("/login", "login=admin&password=admin");
        assertEquals(302, login.statusCode());
        assertTrue(login.headers().firstValue("Location").orElseThrow().endsWith("/clients"));

        HttpResponse<String> created = post(
                "/clients",
                form("name", "Иван") + "&" + form("address", "ул. Ленина, 1")
                        + "&" + form("phones", "+7-900-111-22-33, +7-900-444-55-66"));
        assertEquals(302, created.statusCode());
        assertTrue(created.headers().firstValue("Location").orElseThrow().endsWith("/clients"));

        HttpResponse<String> page = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/clients")).GET().build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, page.statusCode());
        assertTrue(page.body().contains("Иван"));
        assertTrue(page.body().contains("ул. Ленина, 1"));
        assertTrue(page.body().contains("+7-900-111-22-33"));
        assertTrue(page.body().contains("+7-900-444-55-66"));
    }

    @Test
    void apiCreatesAndReturnsClients() throws Exception {
        post("/login", "login=admin&password=admin");

        HttpResponse<String> created = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/api/clients"))
                        .header("Content-Type", "application/json;charset=UTF-8")
                        .POST(HttpRequest.BodyPublishers.ofString("""
                                {"name":"Api Client","address":"Main street","phones":["100","200"]}
                                """))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(201, created.statusCode());
        assertTrue(created.body().contains("Api Client"));

        HttpResponse<String> list = client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + "/api/clients")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, list.statusCode());
        assertTrue(list.body().contains("Api Client"));
        assertTrue(list.body().contains("Main street"));
        assertFalse(list.body().contains("Некорректный JSON"));
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        return client.send(
                HttpRequest.newBuilder(URI.create(baseUrl + path))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static String form(String name, String value) {
        return name + "=" + URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static final class InMemoryDbServiceClient implements DbServiceClient {

        private final List<Client> clients = new CopyOnWriteArrayList<>();

        @Override
        public Client saveClient(Client client) {
            clients.add(client);
            return client;
        }

        @Override
        public Optional<Client> getClient(long id) {
            return clients.stream()
                    .filter(client -> client.getId() != null && client.getId() == id)
                    .findFirst();
        }

        @Override
        public List<Client> findAll() {
            return new ArrayList<>(clients);
        }
    }
}
