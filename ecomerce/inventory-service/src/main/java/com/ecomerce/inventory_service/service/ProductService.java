package com.ecomerce.inventory_service.service;
import com.ecomerce.inventory_service.dto.OrderRequestDto;
import com.ecomerce.inventory_service.dto.OrderRequestItemDto;
import com.ecomerce.inventory_service.dto.ProductDto;
import com.ecomerce.inventory_service.entity.ProductEntity;
import com.ecomerce.inventory_service.repository.ProductRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepo productRepo;
    private final ModelMapper modelMapper;


    public List<ProductDto> getAllProducts() {
        log.info("Fetching all inventory items");
        List<ProductEntity> inventories = productRepo.findAll();
        return inventories.stream()
                .map(productEntity -> modelMapper.map(productEntity,ProductDto.class))
                //.collect(Collectors.toList());
                .toList();
    }

    public ProductDto createProduct(ProductDto productDto) {
        ProductEntity product = modelMapper.map(productDto, ProductEntity.class);
        ProductEntity savedProduct = productRepo.save(product);
        return modelMapper.map(savedProduct, ProductDto.class);
    }

    public ProductDto getProductById(Long id) {
        log.info("Fetching Product with Id: {}",id);
        Optional<ProductEntity> inventory = productRepo.findById(id);
        return inventory.map(item -> modelMapper.map(item,ProductDto.class))
                .orElseThrow(()->new RuntimeException("Inventory not found"));
    }
    @Transactional
    public Double reduceStocks(OrderRequestDto orderRequestDto) {
        log.info("Reducing the stocks");
        Double totalPrice = 0.0;
        for(OrderRequestItemDto orderRequestItemDto: orderRequestDto.getItems()){
            Long productId = orderRequestItemDto.getProductId();
            Integer quantity = orderRequestItemDto.getQuantity();

            ProductEntity product = productRepo.findById(productId)
                    .orElseThrow(()-> new RuntimeException("Product not found with id: "+productId));

            if(product.getStock() < quantity){
                throw new RuntimeException("Product cannot be fulfilled for given quantity");
            }

            product.setStock(product.getStock() - quantity);
            productRepo.save(product);
            totalPrice += quantity*product.getPrice();

        }

        return totalPrice;
    }

}