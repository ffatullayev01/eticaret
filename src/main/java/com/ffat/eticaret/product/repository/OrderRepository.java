package com.ffat.eticaret.product.repository;

import com.ffat.eticaret.product.entity.Order;
import com.ffat.eticaret.product.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

  List<Order> findByUserEmailOrderByCreatedAtDesc(String userEmail);

  List<Order> findByStatus(OrderStatus status);

}
