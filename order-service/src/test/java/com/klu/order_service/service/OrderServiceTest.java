package com.klu.order_service.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klu.order_service.client.ProductClient;
import com.klu.order_service.client.VendorClient;
import com.klu.order_service.dto.ProductResponse;
import com.klu.order_service.dto.VendorResponse;
import com.klu.order_service.entity.Order;
import com.klu.order_service.repository.OrderRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private VendorClient vendorClient;

    @Mock
    private ProductClient productClient;

    @InjectMocks
    private OrderService orderService;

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

    private Order newOrder(String status) {
        return new Order(1L, 5L, "Ravi", 2, 998.0, status);
    }

    @Test
    void placeOrder_valid_savesWithDefaultPlacedStatus() {
        when(vendorClient.getVendorById(1L)).thenReturn(vendor(1L));
        when(productClient.getProductById(5L)).thenReturn(product(5L, 1L));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = orderService.placeOrder(newOrder(null));

        assertEquals("PLACED", result.getStatus());
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void placeOrder_existingStatus_isKept() {
        when(vendorClient.getVendorById(1L)).thenReturn(vendor(1L));
        when(productClient.getProductById(5L)).thenReturn(product(5L, 1L));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = orderService.placeOrder(newOrder("CONFIRMED"));

        assertEquals("CONFIRMED", result.getStatus());
    }

    @Test
    void placeOrder_vendorNotFound_throwsAndDoesNotSave() {
        when(vendorClient.getVendorById(1L)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.placeOrder(newOrder(null)));

        assertEquals("Vendor not found", ex.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrder_productNotFound_throwsAndDoesNotSave() {
        when(vendorClient.getVendorById(1L)).thenReturn(vendor(1L));
        when(productClient.getProductById(5L)).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.placeOrder(newOrder(null)));

        assertEquals("Product not found", ex.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void placeOrder_productBelongsToOtherVendor_throws() {
        when(vendorClient.getVendorById(1L)).thenReturn(vendor(1L));
        when(productClient.getProductById(5L)).thenReturn(product(5L, 2L));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.placeOrder(newOrder(null)));

        assertEquals("Product does not belong to this vendor", ex.getMessage());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void getAllOrders_returnsList() {
        when(orderRepository.findAll()).thenReturn(List.of(newOrder("PLACED"), newOrder("SHIPPED")));

        assertEquals(2, orderService.getAllOrders().size());
    }

    @Test
    void getOrderById_found_returnsOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(newOrder("PLACED")));

        assertEquals("Ravi", orderService.getOrderById(1L).getCustomerName());
    }

    @Test
    void getOrderById_notFound_returnsNull() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(orderService.getOrderById(99L));
    }

    @Test
    void getOrdersByCustomer_returnsCustomersOrders() {
        when(orderRepository.findByCustomerName("Ravi")).thenReturn(List.of(newOrder("PLACED")));

        assertEquals(1, orderService.getOrdersByCustomer("Ravi").size());
    }

    @Test
    void getOrdersByVendor_returnsVendorsOrders() {
        when(orderRepository.findByVendorId(1L)).thenReturn(List.of(newOrder("PLACED")));

        assertEquals(1, orderService.getOrdersByVendor(1L).size());
    }

    @Test
    void updateStatus_existing_updatesAndSaves() {
        Order existing = newOrder("PLACED");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(orderRepository.save(existing)).thenReturn(existing);

        Order result = orderService.updateStatus(1L, "SHIPPED");

        assertEquals("SHIPPED", result.getStatus());
    }

    @Test
    void updateStatus_notFound_returnsNullAndDoesNotSave() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(orderService.updateStatus(99L, "SHIPPED"));
        verify(orderRepository, never()).save(any(Order.class));
    }
}