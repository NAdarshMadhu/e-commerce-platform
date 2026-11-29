package com.klu.order_service.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.klu.order_service.entity.Order;
import com.klu.order_service.service.OrderService;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new OrderController(orderService))
                .build();
    }

    private Order sample(String status) {
        Order o = new Order(1L, 5L, "Ravi", 2, 998.0, status);
        o.setId(1L);
        return o;
    }

    @Test
    void createOrder_returns200() throws Exception {
        when(orderService.placeOrder(any(Order.class))).thenReturn(sample("PLACED"));

        String json = "{\"vendorId\":1,\"productId\":5,\"customerName\":\"Ravi\","
                    + "\"quantity\":2,\"totalAmount\":998.0}";

        mockMvc.perform(post("/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.status").value("PLACED"))
               .andExpect(jsonPath("$.customerName").value("Ravi"));
    }

    @Test
    void getAllOrders_returns200() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(sample("PLACED")));

        mockMvc.perform(get("/orders"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].customerName").value("Ravi"));
    }

    @Test
    void getOrderById_found_returns200() throws Exception {
        when(orderService.getOrderById(1L)).thenReturn(sample("PLACED"));

        mockMvc.perform(get("/orders/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getOrdersByCustomer_returns200() throws Exception {
        when(orderService.getOrdersByCustomer("Ravi")).thenReturn(List.of(sample("PLACED")));

        mockMvc.perform(get("/orders/customer/Ravi"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].customerName").value("Ravi"));
    }

    @Test
    void getOrdersByVendor_returns200() throws Exception {
        when(orderService.getOrdersByVendor(1L)).thenReturn(List.of(sample("PLACED")));

        mockMvc.perform(get("/orders/vendor/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].vendorId").value(1));
    }

    @Test
    void updateOrderStatus_existing_returns200() throws Exception {
        when(orderService.updateStatus(1L, "SHIPPED")).thenReturn(sample("SHIPPED"));

        mockMvc.perform(put("/orders/1/status").param("status", "SHIPPED"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.status").value("SHIPPED"));
    }

    @Test
    void updateOrderStatus_notFound_returns404() throws Exception {
        when(orderService.updateStatus(99L, "SHIPPED")).thenReturn(null);

        mockMvc.perform(put("/orders/99/status").param("status", "SHIPPED"))
               .andExpect(status().isNotFound());
    }
}