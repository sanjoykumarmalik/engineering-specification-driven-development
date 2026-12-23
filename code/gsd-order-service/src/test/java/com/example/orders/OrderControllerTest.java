package com.example.orders;

import com.example.orders.api.OrderController;
import com.example.orders.application.OrderService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.http.MediaType.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.mockito.Mockito.verifyNoInteractions;

@WebMvcTest(OrderController.class)
class OrderControllerTest {
    @MockitoBean OrderService service;

    @Test @DisplayName("NFR-01 reject empty lines before the service runs")
    void empty(@Autowired MockMvc mvc) throws Exception {
        mvc.perform(post("/api/orders").contentType(APPLICATION_JSON).content("""
                {"customerId":"11111111-1111-4111-8111-111111111111","lines":[]}"""))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("lines"));
        verifyNoInteractions(service);
    }
}
