package com.ecomerce.order_service.repository;

import com.ecomerce.order_service.entity.OrdersEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepo extends JpaRepository<OrdersEntity,Long> {
}