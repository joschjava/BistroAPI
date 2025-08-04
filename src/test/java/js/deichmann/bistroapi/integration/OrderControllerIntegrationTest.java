package js.deichmann.bistroapi.integration;

import js.deichmann.bistroapi.entity.OrderEntity;
import js.deichmann.bistroapi.entity.OrderItemEntity;
import js.deichmann.bistroapi.entity.ProductEntity;
import js.deichmann.bistroapi.model.ProductCategory;
import js.deichmann.bistroapi.repository.OrderItemRepository;
import js.deichmann.bistroapi.repository.OrderRepository;
import js.deichmann.bistroapi.repository.ProductRepository;
import js.deichmann.bistroapi.service.OrderService;
import js.deichmann.bistroapi.service.PriceCalculatorService;
import js.deichmann.bistroapi.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("ProductController Integration Tests")
@SpringBootTest(properties = {"spring.cache.type=none"})
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderRepository orderRepository;

    @MockBean
    private OrderItemRepository orderItemRepository;

    @MockBean
    private ProductRepository productRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductService productService;

    @Autowired
    private PriceCalculatorService priceCalculatorService;

    @BeforeEach
    void setUp() {
        Mockito.reset(orderRepository);
        Mockito.reset(orderItemRepository);
        Mockito.reset(productRepository);
    }

    @Test
    @DisplayName("postOrder should create order")
    void shouldCreateOrderThroughService() throws Exception {
        OrderEntity savedOrder = new OrderEntity(LocalDateTime.of(2025,5,4,17,3));
        savedOrder.setId(10L);

        Mockito.when(productRepository.existsById(1L)).thenReturn(true);
        Mockito.when(orderRepository.save(any(OrderEntity.class))).thenReturn(savedOrder);
        Mockito.when(orderItemRepository.saveAll(any())).thenReturn(List.of());

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "orderItems": [
                            {
                                "quantity": 2,
                                "productId": 1
                            }
                        ]
                    }
                    """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(10L))
                .andExpect(jsonPath("$.message").value("Order created successfully"));

        verify(productRepository).existsById(1L);
        verify(orderRepository).save(any(OrderEntity.class));
        verify(orderItemRepository).saveAll(any());
    }

    @Test
    @DisplayName("Get order id should return order details")
    void shouldGetOrderDetailsThroughService() throws Exception {
        Long orderId = 1L;
        LocalDateTime orderTime = LocalDateTime.of(2025,5,4,17,3);

        OrderEntity orderEntity = new OrderEntity(orderTime);
        orderEntity.setId(orderId);

        OrderItemEntity orderItem = new OrderItemEntity(1L, orderId, 2, 1L);
        ProductEntity product = new ProductEntity(1L, "Margherita",
                new BigDecimal("8.99"), ProductCategory.Pizza);

        Mockito.when(orderRepository.findById(orderId)).thenReturn(Optional.of(orderEntity));
        Mockito.when(orderItemRepository.findByOrderId(orderId)).thenReturn(List.of(orderItem));
        Mockito.when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(get("/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.order.id").value(orderId))
                .andExpect(jsonPath("$.receiptString").exists());

        verify(orderRepository).findById(orderId);
        verify(orderItemRepository).findByOrderId(orderId);
        verify(productRepository).findById(1L);
    }

    @Test
    @DisplayName("post orders should return 422 when product validation fails")
    void shouldReturn422WhenProductValidationFailsInService() throws Exception {
        Mockito.when(productRepository.existsById(999L)).thenReturn(false);

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "orderItems": [
                            {
                                "quantity": 2,
                                "productId": 999
                            }
                        ]
                    }
                    """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("Product not found with ID: 999"));

        verify(productRepository).existsById(999L);
    }

    @Test
    @DisplayName("get order ids should return 404 when order not found")
    void shouldReturn404WhenOrderNotFoundInService() throws Exception {
        Long orderId = 999L;
        Mockito.when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/orders/{id}", orderId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Invalid order id: " + orderId));

        verify(orderRepository).findById(orderId);
    }
}