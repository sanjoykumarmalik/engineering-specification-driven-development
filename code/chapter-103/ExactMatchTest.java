package com.example.orders;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ExactMatchTest {
    private static final TestDatabase DB = new TestDatabase();

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> DB.url);
        registry.add("spring.datasource.username", () -> DB.user);
        registry.add("spring.datasource.password", () -> DB.password);
    }

    @AfterAll static void close() throws Exception { DB.close(); }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private UUID place(String customer, JsonNode lines) throws Exception {
        var request = Map.of("customerId", customer, "lines", lines);
        var response = mvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(request)))
            .andExpect(status().isCreated())
            .andReturn().getResponse();
        var body = mapper.readTree(response.getContentAsByteArray());
        assertThat(body.path("customerId").asText()).isEqualTo(customer);
        return UUID.fromString(body.path("id").asText());
    }

    private JsonNode list(String customer) throws Exception {
        var response = mvc.perform(get("/orders").param("customerId", customer))
            .andExpect(status().isOk())
            .andReturn().getResponse();
        var body = mapper.readTree(response.getContentAsByteArray());
        assertThat(body.isArray()).isTrue();
        return body;
    }

    @Test
    void exactCustomerAndOriginalLines() throws Exception {
        var lines = mapper.readTree("""
            [{"sku":"PEN","quantity":2},
             {"sku":"INK","quantity":1},
             {"sku":"PEN","quantity":7}]
            """);
        var first = place("C1", lines);
        var second = place("C10", lines);
        assertThat(first).isNotEqualTo(second);
        var longer = list("C10");
        assertThat(longer.size()).isEqualTo(1);
        assertThat(longer.get(0).path("id").asText()).isEqualTo(second.toString());
        var shorter = list("C1");
        assertThat(shorter.size()).as("C1 must exclude C10").isEqualTo(1);
        var order = shorter.get(0);
        assertThat(order.path("id").asText()).isEqualTo(first.toString());
        assertThat(order.path("customerId").asText()).isEqualTo("C1");
        assertThat(order.path("lines")).isEqualTo(lines);
    }
}
