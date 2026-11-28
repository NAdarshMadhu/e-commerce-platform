package com.klu.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klu.order_service.dto.VendorResponse;

@FeignClient(name = "vendor-service")
public interface VendorClient {

    @GetMapping("/vendors/{id}")
    VendorResponse getVendorById(@PathVariable("id") Long id);
}