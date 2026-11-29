package com.klu.product_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klu.product_service.entity.Product;
import com.klu.product_service.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product sample(Long id, Long vendorId, String name) {
        return new Product(id, vendorId, name, "Good quality", 100.0, 5);
    }

    @Test
    void addProduct_savesAndReturnsProduct() {
        Product p = sample(1L, 10L, "Shirt");
        when(productRepository.save(p)).thenReturn(p);

        Product result = productService.addProduct(p);

        assertEquals("Shirt", result.getName());
        verify(productRepository).save(p);
    }

    @Test
    void getAllProducts_returnsList() {
        when(productRepository.findAll())
            .thenReturn(List.of(sample(1L, 10L, "Shirt"), sample(2L, 11L, "Shoes")));

        List<Product> result = productService.getAllProducts();

        assertEquals(2, result.size());
    }

    @Test
    void getProductsByVendor_returnsOnlyThatVendorsProducts() {
        when(productRepository.findByVendorId(10L))
            .thenReturn(List.of(sample(1L, 10L, "Shirt")));

        List<Product> result = productService.getProductsByVendor(10L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getVendorId());
    }

    @Test
    void getProductById_found_returnsProduct() {
        when(productRepository.findById(1L))
            .thenReturn(Optional.of(sample(1L, 10L, "Shirt")));

        Product result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals("Shirt", result.getName());
    }

    @Test
    void getProductById_notFound_returnsNull() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(productService.getProductById(99L));
    }

    @Test
    void updateProduct_existing_updatesFields() {
        Product existing = sample(1L, 10L, "Old name");
        Product update = new Product(null, 10L, "New name", "New desc", 250.0, 9);

        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        Product result = productService.updateProduct(1L, update);

        assertEquals("New name", result.getName());
        assertEquals(250.0, result.getPrice(), 0.001);
        assertEquals(9, result.getQuantity());
    }

    @Test
    void updateProduct_notFound_returnsNullAndDoesNotSave() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        Product result = productService.updateProduct(99L, sample(null, 10L, "X"));

        assertNull(result);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void deleteProduct_callsRepositoryDelete() {
        productService.deleteProduct(1L);

        verify(productRepository).deleteById(1L);
    }
}