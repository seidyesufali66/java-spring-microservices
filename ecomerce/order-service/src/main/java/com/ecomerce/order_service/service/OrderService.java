package com.ecomerce.order_service.service;
import com.ecomerce.order_service.controller.InventoryOpenFeignClient;
import com.ecomerce.order_service.dto.OrderRequestDto;
import com.ecomerce.order_service.entity.OrderItemsEntity;
import com.ecomerce.order_service.entity.OrderStatus;
import com.ecomerce.order_service.entity.OrdersEntity;
import com.ecomerce.order_service.repository.OrderRepo;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepo orderRepo;
    private final ModelMapper modelMapper;
    private final InventoryOpenFeignClient inventoryOpenFeignClient;


    public List<OrderRequestDto> getAllOrders(){
        log.info("Fetching all orders");
        List<OrdersEntity> orders = orderRepo.findAll();
        return orders.stream()
                .map(order -> modelMapper.map(order, OrderRequestDto.class))
                .toList();
    }

    public OrderRequestDto getOrderById(Long id){
        log.info("Fetching order by id");
        OrdersEntity order = orderRepo.findById(id).orElseThrow(()->new RuntimeException("Order not found"));
        return modelMapper.map(order, OrderRequestDto.class);
    }
    @CircuitBreaker(name = "inventoryCircuitBreaker", fallbackMethod = "createOrderFallBack")
    //@RateLimiter(name = "inventoryRateLimiter", fallbackMethod = "createOrderFallBack")
   //@Retry(name = "inventoryRetry", fallbackMethod = "createOrderFallBack")
    public OrderRequestDto createOrder(OrderRequestDto orderRequestDto) {
       // log.info("Calling the createOrder method");
        Double totalPrice = inventoryOpenFeignClient.reduceStocks(orderRequestDto);

        //OrderEntity is already created inside the previous article.
        OrdersEntity orders = modelMapper.map(orderRequestDto,OrdersEntity.class);

        for(OrderItemsEntity orderItem: orders.getItems()){ //OrderItemsEntity is already created inside the previous article.
            orderItem.setOrder(orders);
        }
        orders.setTotalPrice(totalPrice);
        orders.setOrderStatus(OrderStatus.CONFIRMED); //OrderStatus is already created inside the previous article.

        OrdersEntity savedOrder = orderRepo.save(orders);
        return  modelMapper.map(savedOrder,OrderRequestDto.class);
    }
    //fallback method
    public OrderRequestDto createOrderFallBack(OrderRequestDto orderRequestDto, Throwable throwable) {
        log.error("Fallback occurred due to : {}", throwable.getMessage());
        return  new OrderRequestDto();
    }

}