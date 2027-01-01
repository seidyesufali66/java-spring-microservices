package com.ecomerce.order_service.controller;

import com.ecomerce.order_service.dto.OrderRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "inventory-service", path = "/api/v1")
public interface InventoryOpenFeignClient {

    @PutMapping("/products/reduce-stocks")  //use same path and mapping
    Double reduceStocks(@RequestBody OrderRequestDto orderRequestDto);  //use same method as order-service


}