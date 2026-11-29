package com.klu.product_services;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.klu.product_service.entity.Product;
import com.klu.product_service.repository.ProductRepository;

@SpringBootTest
class ProductIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ProductRepository productRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        productRepository.deleteAll();
    }

    @Test
    void multiVendorFlow_eachVendorSeesOnlyOwnProducts() throws Exception {
        String vendor1Product = "{\"vendorId\":1,\"name\":\"Shirt\",\"description\":\"Cotton\","
                              + "\"price\":499.0,\"quantity\":10}";
        String vendor2Product = "{\"vendorId\":2,\"name\":\"Shoes\",\"description\":\"Leather\","
                              + "\"price\":1999.0,\"quantity\":4}";

        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(vendor1Product))
               .andExpect(status().isOk());
        mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(vendor2Product))
               .andExpect(status().isOk());

        mockMvc.perform(get("/products"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/products/vendor/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(1))
               .andExpect(jsonPath("$[0].name").value("Shirt"));

        mockMvc.perform(get("/products/vendor/2"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(1))
               .andExpect(jsonPath("$[0].name").value("Shoes"));
    }

    @Test
    void updateAndDeleteFlow() throws Exception {
        Product saved = productRepository.save(new Product(null, 1L, "Shirt", "Cotton", 499.0, 10));
        Long id = saved.getId();

        String updateJson = "{\"vendorId\":1,\"name\":\"Premium Shirt\",\"description\":\"Cotton\","
                          + "\"price\":799.0,\"quantity\":8}";

        mockMvc.perform(put("/products/" + id).contentType(MediaType.APPLICATION_JSON).content(updateJson))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.name").value("Premium Shirt"));

        mockMvc.perform(delete("/products/" + id))
               .andExpect(status().isNoContent());

        mockMvc.perform(get("/products/" + id))
               .andExpect(status().isNotFound());
    }
}