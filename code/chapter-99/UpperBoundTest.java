package com.example.orderflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UpperBoundTest {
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
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate db;
    @MockitoBean JwtDecoder decoder;

    @Test
    void acceptsFiftyAndRefusesFiftyOne() throws Exception {
        List<Map<String,Object>> lines = new ArrayList<>();
        for (int i = 1; i <= 51; i++) {
            String sku = "P-" + i;
            db.update("insert into stock(sku,available,active) values (?,2,true)", sku);
            lines.add(Map.of("sku",sku,"quantity",1));
        }
        var response = mvc.perform(post("/orders").with(jwt().jwt(j -> j.subject("maya")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("lines",lines.subList(0,50)))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"))
                .andReturn().getResponse();
        UUID id = UUID.fromString(mapper.readTree(response.getContentAsString()).get("id").asText());
        checkState(id);
        mvc.perform(post("/orders").with(jwt().jwt(j -> j.subject("maya")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("lines",lines))))
                .andExpect(status().isBadRequest());
        checkState(id);
    }

    private void checkState(UUID id) {
        assertThat(db.queryForList("select id from purchase_order",UUID.class)).containsExactly(id);
        assertThat(db.queryForList("select order_id from outbox",UUID.class)).containsExactly(id);
        assertThat(db.queryForObject("select count(*) from order_line",Integer.class)).isEqualTo(50);
        assertThat(db.queryForObject("""
            select count(*) from order_line l join stock s on s.sku=l.sku
            where l.order_id=? and l.quantity=1 and s.available=1 and l.sku <> 'P-51'
            """,Integer.class,id)).isEqualTo(50);
        assertThat(db.queryForObject("select available from stock where sku='P-51'",Integer.class))
                .isEqualTo(2);
    }
}
