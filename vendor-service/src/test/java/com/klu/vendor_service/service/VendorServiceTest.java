package com.klu.vendor_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klu.vendor_service.entity.Vendor;
import com.klu.vendor_service.repository.VendorRepository;

@ExtendWith(MockitoExtension.class)
class VendorServiceTest {

    @Mock
    private VendorRepository vendorRepository;

    @InjectMocks
    private VendorService vendorService;

    private Vendor sample(String name) {
        return new Vendor(name, name.toLowerCase() + "@shop.com",
                "9876543210", name + " Pvt Ltd", "ACTIVE");
    }

    @Test
    void createVendor_savesAndReturnsVendor() {
        Vendor v = sample("Ravi");
        when(vendorRepository.save(v)).thenReturn(v);

        Vendor result = vendorService.createVendor(v);

        assertEquals("Ravi", result.getName());
        verify(vendorRepository).save(v);
    }

    @Test
    void getAllVendors_returnsList() {
        when(vendorRepository.findAll()).thenReturn(List.of(sample("Ravi"), sample("Anita")));

        assertEquals(2, vendorService.getAllVendors().size());
    }

    @Test
    void getVendorById_found_returnsVendor() {
        when(vendorRepository.findById(1L)).thenReturn(Optional.of(sample("Ravi")));

        Vendor result = vendorService.getVendorById(1L);

        assertNotNull(result);
        assertEquals("Ravi", result.getName());
    }

    @Test
    void getVendorById_notFound_returnsNull() {
        when(vendorRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(vendorService.getVendorById(99L));
    }

    @Test
    void updateVendor_existing_updatesAllFields() {
        Vendor existing = sample("Old");
        Vendor update = new Vendor("New Name", "new@shop.com", "1112223333",
                "New Business", "INACTIVE");

        when(vendorRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(vendorRepository.save(existing)).thenReturn(existing);

        Vendor result = vendorService.updateVendor(1L, update);

        assertEquals("New Name", result.getName());
        assertEquals("new@shop.com", result.getEmail());
        assertEquals("1112223333", result.getPhone());
        assertEquals("New Business", result.getBusinessName());
        assertEquals("INACTIVE", result.getStatus());
    }

    @Test
    void updateVendor_notFound_returnsNullAndDoesNotSave() {
        when(vendorRepository.findById(99L)).thenReturn(Optional.empty());

        Vendor result = vendorService.updateVendor(99L, sample("X"));

        assertNull(result);
        verify(vendorRepository, never()).save(any(Vendor.class));
    }

    @Test
    void deleteVendor_callsRepositoryDelete() {
        vendorService.deleteVendor(1L);

        verify(vendorRepository).deleteById(1L);
    }
}