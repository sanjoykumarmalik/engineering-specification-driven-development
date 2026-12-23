package com.example.orders;

import com.example.orders.order.persistence.OrderRepository;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;
import org.springframework.test.web.servlet.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderApiTest {
    static final TestDatabase db = new TestDatabase();
    @DynamicPropertySource static void connect(DynamicPropertyRegistry props) {
        props.add("spring.datasource.url", () -> db.url);
        props.add("spring.datasource.username", () -> db.user);
        props.add("spring.datasource.password", () -> db.password);
    }
    @AfterAll static void stop() throws Exception { db.close(); }
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate sql;
    @Autowired OrderRepository orders;
    @BeforeEach void reset() { sql.update("delete from orders"); }

    static final String BODY = """
        {"customerId":"C-100","items":[{"sku":"SKU-1","quantity":2,"unitPrice":10.00},
                                      {"sku":"SKU-2","quantity":1,"unitPrice":5.50}]}
        """;
    ResultActions submit(String body) throws Exception {
        return mvc.perform(post("/api/orders").contentType("application/json").content(body));
    }
    String place() throws Exception {
        return submit(BODY).andExpect(status().isCreated()).andExpect(jsonPath("$.total").value(25.5))
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andReturn().getResponse().getHeader("Location");
    }
    UUID key(String path) { return UUID.fromString(path.substring(path.lastIndexOf('/')+1)); }
    ResultActions cancel(String path,String reason) throws Exception {
        return mvc.perform(post(path+"/cancel").contentType("application/json")
                .content("{\"reason\":\"" + reason + "\"}"));
    }
    @Test void readBack() throws Exception {
        String path = place();
        mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(key(path).toString()))
                .andExpect(jsonPath("$.items[1].sku").value("SKU-2")).andExpect(jsonPath("$.total").value(25.5));
    }
    @Test void rejectBusinessErrors() throws Exception {
        submit(BODY.replace("C-100","C-999")).andExpect(status().is(422))
                .andExpect(jsonPath("$.detail").value("UNKNOWN_CUSTOMER"));
        submit(BODY.replace("SKU-2","SKU-1")).andExpect(status().is(422))
                .andExpect(jsonPath("$.type").value("https://example.com/problems/DUPLICATE_SKU"))
                .andExpect(jsonPath("$.detail").value("DUPLICATE_SKU"));
        submit(BODY.replace("10.00","99999999999999999.99")).andExpect(status().is(422))
                .andExpect(jsonPath("$.detail").value("TOTAL_OVERFLOW"));
        assertEquals(0,orders.count());
    }
    @Test void lineLimit() throws Exception {
        for (int n : new int[]{50,51}) {
            var lines = IntStream.range(0,n).mapToObj(i ->
                    "{\"sku\":\"A"+i+"\",\"quantity\":1,\"unitPrice\":1}").collect(Collectors.joining(","));
            submit("{\"customerId\":\"C-100\",\"items\":["+lines+"]}").andExpect(status().is(n==50?201:400));
        }
    }
    @Test void customerHistory() throws Exception {
        var first = key(place());
        sql.update("update orders set created_at = '2025-01-01' where id = ?",first);
        var second = key(place());
        submit(BODY.replace("C-100","C-200")).andExpect(status().isCreated());
        String url = "/api/customers/C-100/orders";
        mvc.perform(get(url+"?size=100")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[0].id").value(second.toString()));
        mvc.perform(get(url+"?page=1&size=1")).andExpect(jsonPath("$.content[0].id").value(first.toString()));
        for (String query : new String[]{"size=101","size=0","page=-1"})
            mvc.perform(get(url+"?"+query)).andExpect(status().isBadRequest());
    }
    @Test void cancelOnce() throws Exception {
        String url = place();
        cancel(url,"x".repeat(500)).andExpect(status().isOk()).andExpect(jsonPath("$.cancelledAt").exists());
        mvc.perform(get(url)).andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.cancelReason").value("x".repeat(500)));
    }
    @Test void retryKeepsReceipt() throws Exception {
        String url = place();
        String original = cancel(url,"original").andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        cancel(url,"different").andExpect(status().isOk()).andExpect(content().string(original));
    }
    @Test void rejectShipped() throws Exception {
        String url = place();
        sql.update("update orders set status='SHIPPED' where id=?",key(url));
        cancel(url,"late").andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("SHIPPED"));
        mvc.perform(get(url)).andExpect(jsonPath("$.status").value("SHIPPED"));
    }
    @Test void invalidReason() throws Exception {
        String url = place();
        for (String reason : new String[]{"  ","x".repeat(501)})
            cancel(url,reason).andExpect(status().isBadRequest());
        mvc.perform(get(url)).andExpect(jsonPath("$.status").value("PLACED"));
    }
    @Test void unknownOrder() throws Exception {
        cancel("/api/orders/"+UUID.randomUUID(),"lost").andExpect(status().isNotFound());
    }
    @Test void staleWriter() throws Exception {
        String url = place();
        var stale = orders.findById(key(url)).orElseThrow();
        cancel(url,"first").andExpect(status().isOk());
        stale.cancel("second",Instant.now());
        assertThrows(OptimisticLockingFailureException.class,() -> orders.saveAndFlush(stale));
        mvc.perform(get(url)).andExpect(jsonPath("$.cancelReason").value("first"));
    }
}
