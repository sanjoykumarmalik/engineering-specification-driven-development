package com.example.orders;

import com.example.orders.application.OutboxRelay;
import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;
import java.util.*;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.http.MediaType.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class OrderApiTest {
    static final TestDatabase database = new TestDatabase();
    static final UUID CUSTOMER = UUID.randomUUID();
    static final String PATH = "/api/orders";
    static final String LINE = """
            {"sku":"SKU-1","quantity":2,"unitPrice":"9.99","currency":"EUR"}""";

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> database.url);
        r.add("spring.datasource.username", () -> database.user);
        r.add("spring.datasource.password", () -> database.password);
    }
    @AfterAll static void close() throws Exception { database.close(); }

    private final MockMvc mvc;
    private final ObjectMapper json;
    private final JdbcTemplate db;
    private final OutboxRelay relay;

    @Autowired OrderApiTest(MockMvc mvc, ObjectMapper json, JdbcTemplate db, OutboxRelay relay) {
        this.mvc = mvc;
        this.json = json;
        this.db = db;
        this.relay = relay;
    }

    @BeforeEach void reset() { db.execute("truncate replay, outbox, order_lines, orders"); }

    String body(UUID customer, String items) {
        return """
                {"customerId":"%s","lines":[%s]}""".formatted(customer, items);
    }

    ResultActions send(String body, UUID key) throws Exception {
        var request = post(PATH).contentType(APPLICATION_JSON).content(body);
        if (key != null) request.header("Idempotency-Key", key);
        return mvc.perform(request);
    }

    JsonNode create(UUID customer, UUID key) throws Exception {
        var result = send(body(customer, LINE), key).andExpect(status().isCreated()).andReturn();
        var receipt = json.readTree(result.getResponse().getContentAsByteArray());
        assertThat(result.getResponse().getHeader("Location")).isEqualTo(PATH + "/" + receipt.required("id").asText());
        return receipt;
    }

    @Test @DisplayName("ORD-01 ORD-02 place, retrieve and reject a missing UUID")
    void fetch() throws Exception {
        var receipt = create(CUSTOMER, null);
        assertThat(receipt.required("total").asText()).isEqualTo("19.98");
        assertThat(receipt.required("currency").asText()).isEqualTo("EUR");
        mvc.perform(get(PATH + "/" + receipt.get("id").asText())).andExpect(status().isOk())
                .andExpect(jsonPath("$.lines[0].lineTotal").value(19.98));
        mvc.perform(get(PATH + "/" + UUID.randomUUID())).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Order not found."));
    }

    @Test @DisplayName("NFR-01 missing lines, invalid quantity, lower-case and mixed currencies")
    void problems() throws Exception {
        send(body(CUSTOMER,""), null).andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("lines"));
        for (String items : List.of(LINE.replace("EUR","eur"), LINE.replace("EUR","ZZZ"),
                LINE.replace(":2,",":0,"), LINE + "," + LINE.replace("EUR","USD"))) {
            send(body(CUSTOMER,items), null).andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
        }
        assertThat(db.queryForObject("select count(*) from orders", Long.class)).isZero();
    }

    @Test @DisplayName("ORD-03 placed and confirmed cancel once, shipped refuses")
    void transitions() throws Exception {
        for (String state : List.of("PLACED","CONFIRMED","SHIPPED")) {
            var id = UUID.fromString(create(CUSTOMER,null).get("id").asText());
            db.update("update orders set status=? where id=?", state,id);
            String path = PATH + "/" + id;
            if (state.equals("SHIPPED")) {
                mvc.perform(post(path + "/cancel")).andExpect(status().isConflict())
                        .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
                mvc.perform(get(path)).andExpect(jsonPath("$.status").value("SHIPPED"));
            } else {
                for (int i = 0; i < 2; i++) {
                    mvc.perform(post(path + "/cancel")).andExpect(status().isNoContent());
                }
                mvc.perform(get(path)).andExpect(jsonPath("$.status").value("CANCELLED"));
                assertThat(db.queryForObject("select version from orders where id=?", Long.class,id)).isEqualTo(1);
            }
        }
    }

    @Test @DisplayName("ORD-04 customer isolation, stable pages and size limit")
    void paging() throws Exception {
        var first = create(CUSTOMER, null).get("id").asText();
        var second = create(CUSTOMER, null).get("id").asText();
        create(UUID.randomUUID(),null);
        db.update("update orders set created_at=timestamp '2025-01-01' where id=?", UUID.fromString(first));
        var path = PATH + "?customerId=" + CUSTOMER;
        mvc.perform(get(path + "&size=1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2)).andExpect(jsonPath("$.items[0].id").value(second));
        mvc.perform(get(path + "&size=1&page=1")).andExpect(jsonPath("$.items[0].id").value(first));
        mvc.perform(get(path + "&size=101")).andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
        db.update("update orders set created_at=timestamp '2025-01-01'");
        mvc.perform(get(path + "&size=100")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(Collections.max(List.of(first,second))));
    }

    @Test @DisplayName("KEY-01 lost reply, changed payload, customer scope and expiry")
    void replay() throws Exception {
        var key = UUID.randomUUID();
        var receipt = create(CUSTOMER,key);
        mvc.perform(post(PATH + "/" + receipt.get("id").asText() + "/cancel")).andExpect(status().isNoContent());
        assertThat(create(CUSTOMER,key)).isEqualTo(receipt);
        send(body(CUSTOMER, LINE.replace("9.99","8.00")),key).andExpect(status().isUnprocessableEntity());
        assertThat(create(UUID.randomUUID(),key)).isNotEqualTo(receipt);
        db.update("update replay set expires_at=clock_timestamp()-interval '1 second'");
        assertThat(create(CUSTOMER,key)).isNotEqualTo(receipt);
    }

    @Test @DisplayName("KEY-01 concurrent attempts produce one order and one event")
    void race() throws Exception {
        var key = UUID.randomUUID();
        var start = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            Callable<JsonNode> call = () -> {
                start.await(5, TimeUnit.SECONDS);
                return create(CUSTOMER,key);
            };
            var a = pool.submit(call);
            var b = pool.submit(call);
            assertThat(a.get(15,TimeUnit.SECONDS)).isEqualTo(b.get(15,TimeUnit.SECONDS));
        }
        assertThat(db.queryForObject("select count(*) from orders", Long.class)).isOne();
        assertThat(db.queryForObject("select count(*) from outbox", Long.class)).isOne();
    }

    @Test @DisplayName("EVT-01 event failure rolls back the parent")
    void rollback() throws Exception {
        db.execute("alter table outbox add constraint stop_event check(false)");
        try {
            send(body(CUSTOMER,LINE),UUID.randomUUID()).andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
            assertThat(db.queryForObject("select count(*) from orders", Long.class)).isZero();
            assertThat(db.queryForObject("select count(*) from replay", Long.class)).isZero();
        } finally {
            db.execute("alter table outbox drop constraint stop_event");
        }
    }

    @Test @DisplayName("EVT-02 after lost acknowledgement reuse event ID")
    void redelivery() throws Exception {
        var id = create(CUSTOMER, null).get("id").asText();
        var payloads = new ArrayList<String>();
        assertThatThrownBy(() -> relay.publishOne((k,p) -> {
            payloads.add(p);
            throw new TimeoutException();
        })).isInstanceOf(TimeoutException.class);
        assertThat(relay.publishOne((k,p) -> {
            assertThat(k).isEqualTo(id);
            payloads.add(p);
        })).isTrue();
        assertThat(payloads).hasSize(2);
        assertThat(payloads.getFirst()).isEqualTo(payloads.getLast());
        assertThat(json.readTree(payloads.getFirst()).required("type").asText()).isEqualTo("OrderPlaced");
        assertThat(relay.publishOne((k,p) -> fail("Unexpected third delivery"))).isFalse();
    }

    @Test @DisplayName("ORD-02 actual HTTP request over a random port")
    void transport(@org.springframework.boot.test.web.server.LocalServerPort int port) throws Exception {
        var receipt = create(CUSTOMER,null);
        var uri = java.net.URI.create("http://127.0.0.1:" + port + PATH + "/" + receipt.get("id").asText());
        try (var client = java.net.http.HttpClient.newHttpClient()) {
            var result = client.send(java.net.http.HttpRequest.newBuilder(uri)
                    .timeout(java.time.Duration.ofSeconds(10)).GET().build(),
                    java.net.http.HttpResponse.BodyHandlers.ofString());
            assertThat(result.statusCode()).isEqualTo(200);
            assertThat(json.readTree(result.body())).isEqualTo(receipt);
        }
    }
}
