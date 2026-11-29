package com.klu.product_service.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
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

import com.klu.product_service.entity.Product;
import com.klu.product_service.service.ProductService;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ProductController(productService))
                .build();
    }

    private Product sample() {
        return new Product(1L, 10L, "Shirt", "Cotton", 499.0, 10);
    }

    @Test
    void getAllProducts_returns200AndList() throws Exception {
        when(productService.getAllProducts()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/products"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].name").value("Shirt"));
    }

    @Test
    void getProductsByVendor_returns200() throws Exception {
        when(productService.getProductsByVendor(10L)).thenReturn(List.of(sample()));

        mockMvc.perform(get("/products/vendor/10"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].vendorId").value(10));
    }

    @Test
    void getProductById_found_returns200() throws Exception {
        when(productService.getProductById(1L)).thenReturn(sample());

        mockMvc.perform(get("/products/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.name").value("Shirt"));
    }

    @Test
    void getProductById_notFound_returns404() throws Exception {
        when(productService.getProductById(99L)).thenReturn(null);

        mockMvc.perform(get("/products/99"))
               .andExpect(status().isNotFound());
    }

    @Test
    void addProduct_returns200() throws Exception {
        when(productService.addProduct(any(Product.class))).thenReturn(sample());

        String json = "{\"vendorId\":10,\"name\":\"Shirt\",\"description\":\"Cotton\","
                    + "\"price\":499.0,\"quantity\":10}";

        mockMvc.perform(post("/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.name").value("Shirt"));
    }

    @Test
    void updateProduct_notFound_returns404() throws Exception {
        when(productService.updateProduct(any(Long.class), any(Product.class))).thenReturn(null);

        String json = "{\"vendorId\":10,\"name\":\"X\",\"description\":\"Y\","
                    + "\"price\":1.0,\"quantity\":1}";

        mockMvc.perform(put("/products/99")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
               .andExpect(status().isNotFound());
    }

    @Test
    void deleteProduct_returns204() throws Exception {
        mockMvc.perform(delete("/products/1"))
               .andExpect(status().isNoContent());

        verify(productService).deleteProduct(1L);
    }
}