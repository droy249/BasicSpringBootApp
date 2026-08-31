package com.globalcareer.ordermanagement.service;

import com.globalcareer.ordermanagement.entity.Order;
import com.globalcareer.ordermanagement.entity.OrderStatus;
import com.globalcareer.ordermanagement.entity.Product;
import com.globalcareer.ordermanagement.entity.User;
import com.globalcareer.ordermanagement.repository.OrderRepository;
import com.globalcareer.ordermanagement.repository.ProductRepository;
import com.globalcareer.ordermanagement.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderService {
    
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public OrderService(UserRepository userRepository, ProductRepository productRepository,
                        OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order createOrder(UUID userId, List<UUID> productIds) {
        log.info("Processing order creation for user: {} with {} products", userId, productIds.size());
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        Map<UUID, Long> quantityByProductId = productIds.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        List<Product> products = productRepository.findAllById(quantityByProductId.keySet());

        if (products.size() != quantityByProductId.size()) {
            log.error("Product not found: expected {} products, found {}", quantityByProductId.size(), products.size());
            throw new IllegalArgumentException("One or more products were not found");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Product product : products) {
            int requestedQuantity = quantityByProductId.get(product.getId()).intValue();

            if (product.getStockQuantity() < requestedQuantity) {
                log.warn("Insufficient stock for product: {} (requested: {}, available: {})", 
                    product.getName(), requestedQuantity, product.getStockQuantity());
                throw new IllegalArgumentException(
                        "Insufficient stock for product: " + product.getName()
                );
            }

            totalAmount = totalAmount.add(
                    product.getPrice().multiply(BigDecimal.valueOf(requestedQuantity))
            );
            product.setStockQuantity(product.getStockQuantity() - requestedQuantity);
            log.debug("Deducted {} units of product: {}", requestedQuantity, product.getName());
        }

        productRepository.saveAll(products);

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.CONFIRMED);

        Order savedOrder = orderRepository.save(order);
        log.info("Order successfully created: {} with total amount: {}", savedOrder.getId(), totalAmount);
        return savedOrder;
    }

    public Order getOrder(UUID orderId) {
        log.debug("Retrieving order: {}", orderId);
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }
}
