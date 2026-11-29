package com.klu.vendor_service.controller;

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

import com.klu.vendor_service.entity.Vendor;
import com.klu.vendor_service.service.VendorService;

@ExtendWith(MockitoExtension.class)
class VendorControllerTest {

    @Mock
    private VendorService vendorService;

    private MockMvc mockMvc;

    private static final String VENDOR_JSON =
            "{\"name\":\"Ravi\",\"email\":\"ravi@shop.com\",\"phone\":\"9876543210\","
          + "\"businessName\":\"Ravi Traders\",\"status\":\"ACTIVE\"}";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new VendorController(vendorService))
                .build();
    }

    private Vendor sample() {
        Vendor v = new Vendor("Ravi", "ravi@shop.com", "9876543210",
                "Ravi Traders", "ACTIVE");
        v.setId(1L);
        return v;
    }

    @Test
    void createVendor_returns200() throws Exception {
        when(vendorService.createVendor(any(Vendor.class))).thenReturn(sample());

        mockMvc.perform(post("/api/vendors")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(VENDOR_JSON))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.name").value("Ravi"))
               .andExpect(jsonPath("$.businessName").value("Ravi Traders"));
    }

    @Test
    void getAllVendors_returns200() throws Exception {
        when(vendorService.getAllVendors()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/vendors"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$[0].email").value("ravi@shop.com"));
    }

    @Test
    void getVendorById_found_returns200() throws Exception {
        when(vendorService.getVendorById(1L)).thenReturn(sample());

        mockMvc.perform(get("/api/vendors/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void getVendorById_notFound_returns404() throws Exception {
        when(vendorService.getVendorById(99L)).thenReturn(null);

        mockMvc.perform(get("/api/vendors/99"))
               .andExpect(status().isNotFound());
    }

    @Test
    void updateVendor_existing_returns200() throws Exception {
        when(vendorService.updateVendor(any(Long.class), any(Vendor.class))).thenReturn(sample());

        mockMvc.perform(put("/api/vendors/1")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(VENDOR_JSON))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.name").value("Ravi"));
    }

    @Test
    void updateVendor_notFound_returns404() throws Exception {
        when(vendorService.updateVendor(any(Long.class), any(Vendor.class))).thenReturn(null);

        mockMvc.perform(put("/api/vendors/99")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(VENDOR_JSON))
               .andExpect(status().isNotFound());
    }

    @Test
    void deleteVendor_returns204() throws Exception {
        mockMvc.perform(delete("/api/vendors/1"))
               .andExpect(status().isNoContent());

        verify(vendorService).deleteVendor(1L);
    }
}