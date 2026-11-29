package com.klu.order_service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.klu.order_service.client.ProductClient;
import com.klu.order_service.client.VendorClient;
import com.klu.order_service.dto.ProductResponse;
import com.klu.order_service.dto.VendorResponse;
import com.klu.order_service.repository.OrderRepository;

@SpringBootTest
class OrderIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private OrderRepository orderRepository;

    @MockitoBean
    private VendorClient vendorClient;

    @MockitoBean
    private ProductClient productClient;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        orderRepository.deleteAll();
    }

    private VendorResponse vendor(Long id) {
        VendorResponse v = new VendorResponse();
        v.setId(id);
        v.setName("Vendor " + id);
        return v;
    }

    private ProductResponse product(Long id, Long vendorId) {
        ProductResponse p = new ProductResponse();
        p.setId(id);
        p.setVendorId(vendorId);
        p.setName("Shirt");
        p.setPrice(499.0);
        p.setQuantity(10);
        return p;
    }

    private static final String ORDER_JSON =
            "{\"vendorId\":1,\"productId\":5,\"customerName\":\"Ravi\","
          + "\"quantity\":2,\"totalAmount\":998.0}";

    @Test
    void placeAndTrackOrderFlow() throws Exception {
        when(vendorClient.getVendorById(1L)).thenReturn(vendor(1L));
        when(productClient.getProductById(5L)).thenReturn(product(5L, 1L));

        mockMvc.perform(post("/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(ORDER_JSON))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.status").value("PLACED"));

        Long id = orderRepository.findAll().get(0).getId();

        mockMvc.perform(get("/orders/vendor/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/orders/customer/Ravi"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(put("/orders/" + id + "/status").param("status", "SHIPPED"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.status").value("SHIPPED"));

        mockMvc.perform(get("/orders/" + id))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.status").value("SHIPPED"));
    }

    @Test
    void productFromAnotherVendor_isRejectedAndNotSaved() throws Exception {
        when(vendorClient.getVendorById(1L)).thenReturn(vendor(1L));
        when(productClient.getProductById(5L)).thenReturn(product(5L, 2L));

        assertThrows(Exception.class, () ->
            mockMvc.perform(post("/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(ORDER_JSON)));

        assertEquals(0, orderRepository.count());
    }
}