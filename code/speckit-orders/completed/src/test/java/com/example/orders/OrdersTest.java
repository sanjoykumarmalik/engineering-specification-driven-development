package com.example.orders;

import com.fasterxml.jackson.databind.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.http.MediaType.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrdersTest {
    private static final TestDatabase DB = new TestDatabase();
    private static final String PEN = """
            {"sku":"PEN","quantity":2}""";

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> DB.url);
        registry.add("spring.datasource.username", () -> DB.user);
        registry.add("spring.datasource.password", () -> DB.password);
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach void reset() {
        jdbc.execute("truncate order_lines, orders");
    }

    @AfterAll static void stop() throws Exception {
        DB.close();
    }

    String body(String customer, String items) {
        return """
                {"customerId":"%s","lines":[%s]}""".formatted(customer, items);
    }

    JsonNode place(String customer, String items) throws Exception {
        var result = mvc.perform(post("/orders").contentType(APPLICATION_JSON)
                .content(body(customer, items))).andExpect(status().isCreated()).andReturn();
        return mapper.readTree(result.getResponse().getContentAsByteArray());
    }

    JsonNode list(String customer) throws Exception {
        var result = mvc.perform(get("/orders").param("customerId", customer))
                .andExpect(status().isOk()).andReturn();
        return mapper.readTree(result.getResponse().getContentAsByteArray());
    }

    @Test void placeOrder() throws Exception {
        var items = PEN + ",{\"sku\":\"INK\",\"quantity\":999}," + PEN;
        var order = place("C1", items);
        UUID.fromString(order.required("id").asText());
        assertThat(order.required("customerId").asText()).isEqualTo("C1");
        assertThat(order.required("status").asText()).isEqualTo("PLACED");
        assertThat(order.required("lines")).isEqualTo(mapper.readTree("[" + items + "]"));
        assertThat(list("C1").required(0)).isEqualTo(order);
        assertThat(place("C1", String.join(",", Collections.nCopies(50, PEN)))
                .required("lines").size()).isEqualTo(50);
    }

    @Test void rejectInvalid() throws Exception {
        for (var items : List.of("", "null", PEN.replace("\"PEN\"", "123"), PEN + "," + PEN.replace("2", "0"), PEN.replace("2", "0"), PEN.replace("2", "1000"),
                PEN.replace("2", "1.5"), PEN.replace("2", "\"2\""), PEN.replace("PEN", "bad"),
                String.join(",", Collections.nCopies(51, PEN)))) {
            mvc.perform(post("/orders").contentType(APPLICATION_JSON).content(body("C1", items)))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
        }
        mvc.perform(post("/orders").contentType(APPLICATION_JSON).content(body("bad", PEN)))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/orders")).andExpect(status().isBadRequest());
        mvc.perform(get("/orders").param("customerId", "bad")).andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("select count(*) from orders", Long.class)).isZero();
    }

    @Test void listOrders() throws Exception {
        assertThat(list("C1").isArray()).isTrue();
        assertThat(list("C1").size()).isZero();
        var first = place("C1", PEN);
        var second = place("C1", PEN);
        var found = list("C1");
        var ids = List.of(first.get("id").asText(), second.get("id").asText());
        assertThat(ids).doesNotHaveDuplicates();
        assertThat(found.size()).isEqualTo(2);
        assertThat(List.of(found.get(0).get("id").asText(), found.get(1).get("id").asText()))
                .isEqualTo(ids.stream().sorted().toList());
    }

    @Test void isolateCustomers() throws Exception {
        var own = place("C1", PEN);
        place("C10", PEN);
        var other = place("C1", PEN);
        var result = list("C1");
        assertThat(result.size()).isEqualTo(2);
        assertThat(List.of(result.get(0).get("id").asText(), result.get(1).get("id").asText()))
                .isEqualTo(List.of(own.get("id").asText(), other.get("id").asText()).stream().sorted().toList());
        assertThat(list("C2").size()).isZero();
    }

    @Autowired OrderRepository orders;

    String newId() throws Exception {
        return place("C1", PEN).get("id").asText();
    }

    org.springframework.test.web.servlet.ResultActions cancel(String id, String reason) throws Exception {
        return mvc.perform(post("/orders/{id}/cancel", id).contentType(APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(Map.of("reason", reason))));
    }

    @Test void cancelOnce() throws Exception {
        var id = newId();
        var result = cancel(id, "duplicate").andExpect(status().isOk()).andReturn();
        var receipt = mapper.readTree(result.getResponse().getContentAsByteArray());
        assertThat(receipt.required("status").asText()).isEqualTo("CANCELLED");
        assertThat(receipt.required("id").asText()).isEqualTo(id);
        assertThat(receipt.required("reason").asText()).isEqualTo("duplicate");
        java.time.Instant.parse(receipt.required("cancelledAt").asText());
        assertThat(list("C1").required(0)).isEqualTo(receipt);
        assertThat(receipt.required("lines").required(0)).isEqualTo(mapper.readTree(PEN));
    }

    @Test void retryKeepsReceipt() throws Exception {
        var id = newId();
        var first = cancel(id, "duplicate").andExpect(status().isOk()).andReturn();
        var again = cancel(id, "other").andExpect(status().isOk()).andReturn();
        assertThat(mapper.readTree(again.getResponse().getContentAsByteArray()))
                .isEqualTo(mapper.readTree(first.getResponse().getContentAsByteArray()));
        assertThat(jdbc.queryForObject("select version from orders", Long.class)).isEqualTo(1L);
    }

    @Test void rejectShipped() throws Exception {
        var id = newId();
        jdbc.update("update orders set status='SHIPPED', version=version+1 where id=?", UUID.fromString(id));
        cancel(id, "duplicate").andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
        assertThat(list("C1").required(0).required("status").asText()).isEqualTo("SHIPPED");
    }

    @Test void invalidReason() throws Exception {
        var id = newId();
        for (var reason : List.of("", "   ", "x".repeat(501), "bad" + (char) 0 + "value")) {
            cancel(id, reason).andExpect(status().isBadRequest());
        }
        assertThat(list("C1").required(0).required("status").asText()).isEqualTo("PLACED");
        cancel(id, "x".repeat(500)).andExpect(status().isOk());
        cancel(id, " ").andExpect(status().isBadRequest());
    }

    @Test void unknownOrder() throws Exception {
        cancel(UUID.randomUUID().toString(), "duplicate").andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Order not found."))
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
    }

    @Test void staleWriter() throws Exception {
        var id = UUID.fromString(newId());
        var stale = orders.findById(id).orElseThrow();
        cancel(id.toString(), "duplicate").andExpect(status().isOk());
        stale.status = "SHIPPED";
        assertThatThrownBy(() -> orders.saveAndFlush(stale))
                .isInstanceOf(org.springframework.dao.OptimisticLockingFailureException.class);
        assertThat(list("C1").required(0).required("status").asText()).isEqualTo("CANCELLED");
    }
}
