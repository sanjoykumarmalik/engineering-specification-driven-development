package com.example.orderflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RetryBaselineTest {
    private static final TestDatabase DB = new TestDatabase();

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> DB.url);
        registry.add("spring.datasource.username", () -> DB.user);
        registry.add("spring.datasource.password", () -> DB.password);
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> "https://issuer.invalid");
    }

    @AfterAll static void close() throws Exception { DB.close(); }

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    @Autowired ObjectMapper mapper;
    @MockitoBean JwtDecoder decoder;

    private UUID buy() throws Exception {
        var result = mvc.perform(post("/orders").with(jwt().jwt(j -> j.subject("maya")))
                .header("Idempotency-Key", "basket-42")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"lines":[{"sku":"A","quantity":1}]}
                    """)).andExpect(status().isCreated()).andReturn();
        return UUID.fromString(mapper.readTree(result.getResponse().getContentAsString())
                .get("id").asText());
    }

    @Test
    void repeatedHeaderStillCreatesTwoOrders() throws Exception {
        db.update("insert into stock(sku, available, active) values ('A',5,true)");
        UUID first = buy();
        UUID second = buy();
        assertThat(second).isNotEqualTo(first);
        assertThat(db.queryForObject("select available from stock where sku='A'", Integer.class))
                .isEqualTo(3);
        for (UUID id : new UUID[]{first, second}) {
            assertThat(db.queryForObject("""
                select count(*) from purchase_order p
                join order_line l on l.order_id=p.id
                join outbox e on e.order_id=p.id
                where p.id=? and p.owner_id='maya' and l.sku='A' and l.quantity=1
                and e.event_type='OrderCreated'
                """, Integer.class, id)).isEqualTo(1);
        }
    }
}
