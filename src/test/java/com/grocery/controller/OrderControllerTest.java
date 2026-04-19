package com.grocery.controller;

import com.grocery.dto.CustomerRequest;
import com.grocery.dto.GroceryItemRequest;
import com.grocery.dto.OrderRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class OrderControllerTest {

    @Autowired
        private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

        private MockMvc mockMvc;

        @BeforeEach
        void setUp() {
                mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        }

    @Test
    void shouldCreateOrderAndCalculateTotal() throws Exception {
        String customerResponse = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CustomerRequest(
                                "Bob",
                                "bob@example.com",
                                "45 Park Avenue",
                                "9999999999"
                        ))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long customerId = objectMapper.readTree(customerResponse).get("id").asLong();

        String itemOneResponse = mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new GroceryItemRequest(
                                "Apple",
                                "Fruits",
                                java.math.BigDecimal.valueOf(2.50),
                                50
                        ))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String itemTwoResponse = mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new GroceryItemRequest(
                                "Bread",
                                "Bakery",
                                java.math.BigDecimal.valueOf(3.75),
                                20
                        ))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long itemOneId = objectMapper.readTree(itemOneResponse).get("id").asLong();
        Long itemTwoId = objectMapper.readTree(itemTwoResponse).get("id").asLong();

        OrderRequest orderRequest = new OrderRequest(
                customerId,
                Set.of(itemOneId, itemTwoId),
                LocalDate.of(2026, 4, 19)
        );

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andExpect(jsonPath("$.totalPrice").value(6.25))
                .andExpect(jsonPath("$.items.length()").value(2));
    }
}
