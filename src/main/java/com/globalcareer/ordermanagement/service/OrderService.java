package com.globalcareer.ordermanagement.service;

import com.globalcareer.ordermanagement.entity.Order;
import com.globalcareer.ordermanagement.entity.OrderStatus;
import com.globalcareer.ordermanagement.entity.Product;
import com.globalcareer.ordermanagement.entity.User;
import com.globalcareer.ordermanagement.repository.OrderRepository;
import com.globalcareer.ordermanagement.repository.ProductRepository;
import com.globalcareer.ordermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class OrderService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public Order createOrder(UUID userId, List<UUID> productIds) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        Map<UUID, Long> quantityByProductId = productIds.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        List<Product> products = productRepository.findAllById(quantityByProductId.keySet());

        if (products.size() != quantityByProductId.size()) {
            throw new IllegalArgumentException("One or more products were not found");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Product product : products) {
            int requestedQuantity = quantityByProductId.get(product.getId()).intValue();

            if (product.getStockQuantity() < requestedQuantity) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product: " + product.getName()
                );
            }

            totalAmount = totalAmount.add(
                    product.getPrice().multiply(BigDecimal.valueOf(requestedQuantity))
            );
            product.setStockQuantity(product.getStockQuantity() - requestedQuantity);
        }

        productRepository.saveAll(products);

        Order order = Order.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .totalAmount(totalAmount)
                .status(OrderStatus.CONFIRMED)
                .build();

        return orderRepository.save(order);
    }
}
