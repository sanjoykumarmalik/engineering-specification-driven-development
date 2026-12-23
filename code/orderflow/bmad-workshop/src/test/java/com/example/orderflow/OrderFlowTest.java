package com.example.orderflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.*;
import jakarta.servlet.ServletException;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderFlowTest {
    private static final TestDatabase DB = new TestDatabase();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> DB.url);
        registry.add("spring.datasource.username", () -> DB.user);
        registry.add("spring.datasource.password", () -> DB.password);
        registry.add("spring.datasource.hikari.maximum-pool-size", () -> 24);
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> "https://issuer.invalid");
    }

    @AfterAll static void close() throws Exception { DB.close(); }

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    @Autowired ObjectMapper json;
    @MockitoBean JwtDecoder decoder;

    @BeforeEach
    void seed() {
        db.execute("truncate table outbox, order_line, purchase_order, stock");
        db.execute("insert into stock(sku, available, active) values ('A',5,true),('B',0,true),('C',3,false)");
    }

    private static String line(String sku, int qty) {
        return """
            {"sku":"%s","quantity":%d}
            """.formatted(sku, qty).trim();
    }

    private ResultActions place(String... lines) throws Exception {
        String body = "{\"lines\":[" + String.join(",", lines) + "]}";
        return mvc.perform(post("/orders").with(jwt().jwt(j -> j.subject("maya")))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private int available() {
        return db.queryForObject("select available from stock where sku='A'", Integer.class);
    }

    private void counts(int expected) {
        for (String table : List.of("purchase_order", "order_line", "outbox")) {
            assertThat(db.queryForObject("select count(*) from " + table, Integer.class))
                    .as(table).isEqualTo(expected);
        }
    }

    @Test
    void ac1Reserves() throws Exception {
        String id = create();
        assertThat(available()).isEqualTo(2);
        counts(1);
        assertThat(db.queryForObject("""
            select count(*) from order_line l join outbox e on l.order_id=e.order_id
            where l.order_id=? and l.sku='A' and l.quantity=3 and e.event_type='OrderCreated'
            """, Integer.class, UUID.fromString(id))).isEqualTo(1);
    }

    private String create() throws Exception {
        var response = place(line("A",3)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"))
                .andReturn().getResponse();
        return json.readTree(response.getContentAsString()).get("id").asText();
    }

    @Test
    void ac2RollsBack() throws Exception {
        place(line("A",1), line("B",1)).andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.sku").value("B"));
        assertThat(available()).isEqualTo(5);
        counts(0);
    }

    @Test
    @Timeout(90)
    void ac3LastUnit() throws Exception {
        db.update("update stock set available=1 where sku='A'");
        var start = new CyclicBarrier(20);
        try (var pool = Executors.newFixedThreadPool(20)) {
            List<Future<Integer>> replies = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                replies.add(pool.submit(() -> {
                    start.await(30, TimeUnit.SECONDS);
                    return place(line("A",1)).andReturn().getResponse().getStatus();
                }));
            }
            var results = new ArrayList<Integer>();
            for (var result : replies) results.add(result.get(45, TimeUnit.SECONDS));
            assertThat(Collections.frequency(results, 201)).isEqualTo(1);
            assertThat(Collections.frequency(results, 409)).isEqualTo(19);
        }
        assertThat(available()).isZero();
        counts(1);
    }

    @Test
    void ac4OutboxFailure() {
        db.execute("alter table outbox add constraint inject_failure check (false)");
        try {
            assertThatThrownBy(() -> place(line("A",1)))
                    .isInstanceOf(ServletException.class)
                    .hasCauseInstanceOf(DataIntegrityViolationException.class)
                    .hasStackTraceContaining("inject_failure");
            assertThat(available()).isEqualTo(5);
            counts(0);
        } finally {
            db.execute("alter table outbox drop constraint inject_failure");
        }
    }

    @Test
    void ownership() throws Exception {
        String id = create();
        mvc.perform(get("/orders/{id}", id).with(jwt().jwt(j -> j.subject("maya"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        for (String other : List.of(id, UUID.randomUUID().toString())) {
            mvc.perform(get("/orders/{id}", other).with(jwt().jwt(j -> j.subject("ravi"))))
                    .andExpect(status().isNotFound());
        }
    }

    @Test
    void validation() throws Exception {
        place().andExpect(status().isBadRequest());
        place(line("A",1), line("A",2)).andExpect(status().isBadRequest());
        for (String bad : List.of(line("A",0), line("A",1001), line("a",1), "null",
                "{\"sku\":\"A\",\"quantity\":1.5}", "{\"sku\":\"A\",\"quantity\":\"2\"}")) {
            place(bad).andExpect(status().isBadRequest());
        }
        String[] many = IntStream.range(0,51).mapToObj(i -> line("S"+i,1)).toArray(String[]::new);
        place(many).andExpect(status().isBadRequest());
        counts(0);
    }

    @Test
    void unauthenticated() throws Exception {
        mvc.perform(get("/orders/{id}", UUID.randomUUID())).andExpect(status().isUnauthorized());
        mvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unavailableCatalog() throws Exception {
        for (String sku : List.of("C","Z")) {
            place(line(sku,1)).andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.sku").value(sku));
        }
        place(line("Z",1), line("B",1)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.sku").value("B"));
        counts(0);
    }
}
