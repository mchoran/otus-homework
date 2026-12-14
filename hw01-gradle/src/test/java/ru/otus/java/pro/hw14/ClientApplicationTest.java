package ru.otus.java.pro.hw14;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import ru.otus.java.pro.hw14.repository.ClientRepository;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ClientApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void clean() {
        clientRepository.deleteAll();
    }

    @Test
    void homePageLinksToClientsWithoutLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/clients\"")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("action=\"/login\""))));
    }

    @Test
    void htmlCrudCreatesUpdatesAndDeletesClient() throws Exception {
        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "Иван")
                        .param("address", "ул. Ленина, 1")
                        .param("phones", "+7-900-111-22-33, +7-900-444-55-66"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"));

        String page = mockMvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Иван")))
                .andExpect(content().string(containsString("ул. Ленина, 1")))
                .andExpect(content().string(containsString("+7-900-111-22-33")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = clientRepository.findAll().iterator().next().getId();
        org.junit.jupiter.api.Assertions.assertTrue(page.contains("/clients/" + id + "/edit"));

        mockMvc.perform(post("/clients/" + id)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "Пётр")
                        .param("address", "пр. Мира, 2")
                        .param("phones", "+7-901-000-00-00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"));

        mockMvc.perform(get("/clients"))
                .andExpect(content().string(containsString("Пётр")))
                .andExpect(content().string(containsString("пр. Мира, 2")))
                .andExpect(content().string(containsString("+7-901-000-00-00")))
                .andExpect(content().string(org.hamcrest.Matchers.not(containsString("+7-900-111-22-33"))));

        org.junit.jupiter.api.Assertions.assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from address where client_id = ?", Integer.class, id));
        org.junit.jupiter.api.Assertions.assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from phone where client_id = ?", Integer.class, id));

        mockMvc.perform(post("/clients/" + id + "/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"));

        org.junit.jupiter.api.Assertions.assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from client", Integer.class));
        org.junit.jupiter.api.Assertions.assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from address", Integer.class));
        org.junit.jupiter.api.Assertions.assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from phone", Integer.class));
    }

    @Test
    void blankNameIsRejectedOnPage() throws Exception {
        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "  ")
                        .param("address", "ул. Ленина, 1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Имя и адрес обязательны")));
    }

    @Test
    void apiCrud() throws Exception {
        String created = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Анна","address":"Садовая 5","phones":["111","222"]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Анна"))
                .andExpect(jsonPath("$.address").value("Садовая 5"))
                .andExpect(jsonPath("$.phones[0]").value("111"))
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = JsonPath.parse(created).read("$.id", Long.class);

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Анна"));

        mockMvc.perform(put("/api/clients/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Анна Петрова","address":"Садовая 6","phones":["333"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Анна Петрова"))
                .andExpect(jsonPath("$.phones[0]").value("333"));

        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.address").value("Садовая 6"));

        mockMvc.perform(delete("/api/clients/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Клиент не найден: " + id));
    }

    @Test
    void apiRejectsInvalidJsonAndMissingFields() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Некорректный JSON"));

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","address":"дом"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Имя и адрес обязательны"));
    }

    @Test
    void missingClientRedirectsFromPage() throws Exception {
        mockMvc.perform(get("/clients/404/edit"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/clients"))
                .andExpect(header().string("Location", "/clients"));
    }
}
