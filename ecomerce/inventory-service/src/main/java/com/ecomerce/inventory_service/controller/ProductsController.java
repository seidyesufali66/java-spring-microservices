package com.ecomerce.inventory_service.controller;
import com.ecomerce.inventory_service.dto.OrderRequestDto;
import com.ecomerce.inventory_service.dto.ProductDto;
import com.ecomerce.inventory_service.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/products")  //you have to add "/api/v1" before adding this endpoint
public class ProductsController {
    private final OrderFeignClient orderFeignClient;
    private final ProductService productService;


    //from "org.springframework.cloud.client.discovery.DiscoveryClient" package
    private final DiscoveryClient discoveryClient;
    // from "org.springframework.web.client.RestClient" package
    private final RestClient restClient;  // use
    @GetMapping("/fetchOrder")
    public String fetchFromOrderService(HttpServletRequest httpServletRequest) {
        log.info(httpServletRequest.getHeader("X-Custom-Header"));
        return orderFeignClient.helloOrders();  //instead of restClient we use orderFeignClient


//        ServiceInstance orderService = discoveryClient.getInstances("order-service").getFirst();
//        return restClient.get()
//                .uri(orderService.getUri() + "/api/v1/orders/helloOrders")
//                .retrieve()
//                .body(String.class);
    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDto) {
        return ResponseEntity.ok(productService.createProduct(productDto));
    }

    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts(){
        log.info("Fetching all products via controller");
        List<ProductDto> inventories = productService.getAllProducts();
        return ResponseEntity.ok(inventories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id){
        log.info("Fetching product by id via controller");
        ProductDto inventory = productService.getProductById(id);
        return ResponseEntity.ok(inventory);
    }
    @PutMapping("reduce-stocks")
    public ResponseEntity<Double> reduceStocks(@RequestBody OrderRequestDto orderRequestDto){
        Double totalPrice = productService.reduceStocks(orderRequestDto);
        return ResponseEntity.ok(totalPrice);
    }


}