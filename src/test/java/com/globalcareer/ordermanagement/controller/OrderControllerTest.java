package com.globalcareer.ordermanagement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.globalcareer.ordermanagement.dto.CreateOrderRequest;
import com.globalcareer.ordermanagement.entity.Order;
import com.globalcareer.ordermanagement.entity.OrderStatus;
import com.globalcareer.ordermanagement.entity.Role;
import com.globalcareer.ordermanagement.entity.User;
import com.globalcareer.ordermanagement.repository.UserRepository;
import com.globalcareer.ordermanagement.service.JwtService;
import com.globalcareer.ordermanagement.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockBean
    private OrderService orderService;

    private User authenticatedUser;
    private String validJwtToken;
    private UUID productId;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        authenticatedUser = new User();
        authenticatedUser.setEmail("test@example.com");
        authenticatedUser.setPassword(passwordEncoder.encode("password123"));
        authenticatedUser.setRole(Role.USER);
        authenticatedUser = userRepository.save(authenticatedUser);

        validJwtToken = jwtService.generateToken(authenticatedUser);
        productId = UUID.randomUUID();
    }

    @Test
    void shouldRejectUnauthenticatedUsers() throws Exception {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setProductIds(List.of(productId));

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(orderService);
    }

    @Test
    void shouldCreateOrderSuccessfully() throws Exception {
        Order savedOrder = new Order();
        savedOrder.setId(UUID.randomUUID());
        savedOrder.setUser(authenticatedUser);
        savedOrder.setOrderDate(LocalDateTime.of(2026, 6, 6, 12, 0));
        savedOrder.setTotalAmount(new BigDecimal("29.99"));
        savedOrder.setStatus(OrderStatus.CONFIRMED);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setProductIds(List.of(productId));

        when(orderService.createOrder(eq(authenticatedUser.getId()), anyList()))
                .thenReturn(savedOrder);

        mockMvc.perform(post("/api/v1/orders")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + validJwtToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(savedOrder.getId().toString()))
                .andExpect(jsonPath("$.userId").value(authenticatedUser.getId().toString()))
                .andExpect(jsonPath("$.totalAmount").value(29.99))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        verify(orderService).createOrder(authenticatedUser.getId(), request.getProductIds());
    }
}
