package com.example.orders;

import com.example.orders.order.api.OrderController;
import com.example.orders.order.domain.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {
    @MockitoBean OrderService service;

    @Test void invalidLinesNeverReachService(@Autowired MockMvc mvc) throws Exception {
        for (String lines : new String[]{"[]","[null]",
                """
                [{"sku":"A","quantity":0,"unitPrice":1}]
                """,
                """
                [{"sku":"B","quantity":1.5,"unitPrice":1}]
                """,
                """
                [{"sku":"C","quantity":1,"unitPrice":0.001}]
                """}) {
            mvc.perform(post("/api/orders").contentType("application/json")
                    .content("{\"customerId\":\"C-100\",\"items\":" + lines + "}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
        }
        verifyNoInteractions(service);
    }

    @Test void staleConflict(@Autowired MockMvc mvc) throws Exception {
        var id = java.util.UUID.randomUUID();
        org.mockito.Mockito.when(service.cancel(id,"late"))
                .thenThrow(new org.springframework.dao.OptimisticLockingFailureException("changed"));
        mvc.perform(post("/api/orders/{id}/cancel",id).contentType("application/json")
                .content("{\"reason\":\"late\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("STALE_ORDER"));
    }
}
