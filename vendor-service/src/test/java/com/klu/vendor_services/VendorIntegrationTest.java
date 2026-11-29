package com.klu.vendor_service;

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

import com.klu.vendor_service.entity.Vendor;
import com.klu.vendor_service.repository.VendorRepository;

@SpringBootTest
class VendorIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private VendorRepository vendorRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        vendorRepository.deleteAll();
    }

    @Test
    void registerMultipleVendors_eachCanBeFetched() throws Exception {
        String vendor1 = "{\"name\":\"Ravi\",\"email\":\"ravi@shop.com\",\"phone\":\"9876543210\","
                       + "\"businessName\":\"Ravi Traders\",\"status\":\"ACTIVE\"}";
        String vendor2 = "{\"name\":\"Anita\",\"email\":\"anita@shop.com\",\"phone\":\"9123456780\","
                       + "\"businessName\":\"Anita Fashions\",\"status\":\"ACTIVE\"}";

        mockMvc.perform(post("/api/vendors").contentType(MediaType.APPLICATION_JSON).content(vendor1))
               .andExpect(status().isOk());
        mockMvc.perform(post("/api/vendors").contentType(MediaType.APPLICATION_JSON).content(vendor2))
               .andExpect(status().isOk());

        mockMvc.perform(get("/api/vendors"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updateAndDeleteVendorFlow() throws Exception {
        Vendor saved = vendorRepository.save(
                new Vendor("Ravi", "ravi@shop.com", "9876543210", "Ravi Traders", "ACTIVE"));
        Long id = saved.getId();

        String updateJson = "{\"name\":\"Ravi Kumar\",\"email\":\"ravi@shop.com\",\"phone\":\"9876543210\","
                          + "\"businessName\":\"Ravi Traders\",\"status\":\"INACTIVE\"}";

        mockMvc.perform(put("/api/vendors/" + id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(updateJson))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.name").value("Ravi Kumar"))
               .andExpect(jsonPath("$.status").value("INACTIVE"));

        mockMvc.perform(get("/api/vendors/" + id))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.name").value("Ravi Kumar"));

        mockMvc.perform(delete("/api/vendors/" + id))
               .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/vendors/" + id))
               .andExpect(status().isNotFound());
    }
}