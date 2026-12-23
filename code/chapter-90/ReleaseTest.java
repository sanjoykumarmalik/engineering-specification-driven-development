package com.example.orderflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.address=127.0.0.1")
class ReleaseTest {
    private static final TestDatabase DB = new TestDatabase();
    private static final String CART = """
        {"lines":[{"sku":"B","quantity":2},{"sku":"A","quantity":1}]}
        """;
    @LocalServerPort int port;
    @Autowired JdbcTemplate db;
    @Autowired ObjectMapper mapper;
    @MockitoBean JwtDecoder decoder;
    private final HttpClient client = HttpClient.newHttpClient();

    @DynamicPropertySource
    static void configuration(DynamicPropertyRegistry p) {
        p.add("spring.datasource.url", () -> DB.url);
        p.add("spring.datasource.username", () -> DB.user);
        p.add("spring.datasource.password", () -> DB.password);
        p.add("spring.security.oauth2.resourceserver.jwt.issuer-uri", () -> "https://issuer.invalid");
    }

    @AfterAll static void stop() throws Exception { DB.close(); }

    @BeforeEach
    void arrange() {
        db.execute("truncate outbox, order_line, purchase_order, stock");
        db.execute("insert into stock(sku,available,active) values ('A',5,true),('B',4,true)");
        // Fixed identities are understood only by this test-scoped decoder.
        for (String subject : List.of("maya","ravi")) {
            when(decoder.decode(subject)).thenReturn(Jwt.withTokenValue(subject)
                    .header("typ","JWT").subject(subject).build());
        }
    }

    private HttpResponse<String> call(String token, String path, String body) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(15));
        if (token != null) request.header("Authorization","Bearer " + token);
        if (body != null) request.header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private List<Integer> stock() {
        return db.queryForList("select available from stock order by sku", Integer.class);
    }

    private String buy() throws Exception {
        var answer = call("maya","/orders",CART);
        assertThat(answer.statusCode()).isEqualTo(201);
        var json = mapper.readTree(answer.body());
        assertThat(json.path("status").asText()).isEqualTo("PENDING_PAYMENT");
        return UUID.fromString(json.path("id").asText()).toString();
    }

    @Test
    void mixedCart() throws Exception {
        String id = buy();
        assertThat(stock()).containsExactly(4,2);
        var rows = db.queryForList("""
            select l.sku || ':' || l.quantity from order_line l
            join purchase_order p on p.id = l.order_id
            join outbox e on e.order_id = p.id
            where p.id=? and p.owner_id='maya' and p.status='PENDING_PAYMENT'
            and e.event_type='OrderCreated' order by l.sku
            """,String.class,UUID.fromString(id));
        assertThat(rows).containsExactly("A:1","B:2");
        assertThat(call("maya","/orders/"+id,null).statusCode()).isEqualTo(200);
        assertThat(call("ravi","/orders/"+id,null).statusCode()).isEqualTo(404);
        assertThat(call(null,"/orders/"+id,null).statusCode()).isEqualTo(401);
    }

    @Test
    void conflictPreservesPriorWork() throws Exception {
        String id = buy();
        db.update("update stock set available=1 where sku='B'");
        var result = call("maya","/orders",CART);
        assertThat(result.statusCode()).isEqualTo(409);
        assertThat(mapper.readTree(result.body()).path("sku").asText()).isEqualTo("B");
        assertThat(stock()).containsExactly(4,1);
        assertThat(db.queryForList("select id from purchase_order", UUID.class))
                .containsExactly(UUID.fromString(id));
        assertThat(db.queryForList("select order_id from outbox", UUID.class))
                .containsExactly(UUID.fromString(id));
        assertThat(db.queryForList("select order_id from order_line", UUID.class))
                .containsExactly(UUID.fromString(id), UUID.fromString(id));
    }

    @Test
    void repeatedPostIsANewPurchase() throws Exception {
        String first = buy();
        String second = buy();
        assertThat(first).isNotEqualTo(second);
        assertThat(stock()).containsExactly(3,0);
        assertThat(db.queryForList("select order_id from outbox", UUID.class))
                .containsExactlyInAnyOrder(UUID.fromString(first),UUID.fromString(second));
    }
}
