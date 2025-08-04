package js.deichmann.bistroapi.service;

import js.deichmann.bistroapi.entity.OrderEntity;
import js.deichmann.bistroapi.entity.OrderItemEntity;
import js.deichmann.bistroapi.exception.OrderNotFoundException;
import js.deichmann.bistroapi.exception.OrderValidationException;
import js.deichmann.bistroapi.model.Order;
import js.deichmann.bistroapi.model.OrderItem;
import js.deichmann.bistroapi.model.PriceCalculation;
import js.deichmann.bistroapi.model.responses.OrderDetailsResponse;
import js.deichmann.bistroapi.model.responses.OrderSuccess;
import js.deichmann.bistroapi.repository.OrderItemRepository;
import js.deichmann.bistroapi.repository.OrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
public class OrderServiceUnitTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private ProductService productService;
    @Mock
    private PriceCalculatorService priceCalculatorService;

    @InjectMocks
    private OrderService orderService;

    private static final Long ORDER_ID = 1L;
    private static final Long PRODUCT_ID = 1L;
    private static final LocalDateTime ORDER_TIME = LocalDateTime.of(2025, 1, 15, 18, 0);

    @Test
    @DisplayName("Should return order details when order exists")
    void shouldGetOrderDetailsWhenOrderExists() {
        OrderEntity orderEntity = new OrderEntity(ORDER_TIME);
        orderEntity.setId(ORDER_ID);

        OrderItemEntity orderItemEntity = new OrderItemEntity(1L, ORDER_ID, 2, PRODUCT_ID);
        List<OrderItemEntity> orderItems = List.of(orderItemEntity);

        PriceCalculation priceCalculation = new PriceCalculation();
        priceCalculation.setOrderId(ORDER_ID);

        Mockito.when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderEntity));
        Mockito.when(orderItemRepository.findByOrderId(ORDER_ID)).thenReturn(orderItems);
        Mockito.when(priceCalculatorService.calculatePrice(any(Order.class))).thenReturn(priceCalculation);

        OrderDetailsResponse result = orderService.getOrderDetails(ORDER_ID);

        assertThat(result).isNotNull();
        assertThat(result.getOrder()).isNotNull();
        assertThat(result.getReceiptString()).isNotNull();

        verify(orderRepository).findById(ORDER_ID);
        verify(orderItemRepository).findByOrderId(ORDER_ID);
        verify(priceCalculatorService).calculatePrice(any(Order.class));
    }

    @Test
    @DisplayName("Should throw OrderNotFoundException when order does not exist")
    void shouldThrowExceptionWhenOrderNotFound() {
        Mockito.when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderDetails(ORDER_ID))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessage("Invalid order id: " + ORDER_ID);

        verify(orderRepository).findById(ORDER_ID);
        verifyNoInteractions(orderItemRepository, priceCalculatorService);
    }

    @Test
    @DisplayName("Should create order successfully with valid input")
    void shouldCreateOrderWithValidInput() {
        Order inputOrder = Order.builder()
                .orderItems(List.of(OrderItem.builder()
                        .id(1L)
                        .quantity(2)
                        .productId(PRODUCT_ID)
                        .build()))
                .build();

        OrderEntity savedOrderEntity = new OrderEntity(ORDER_TIME);
        savedOrderEntity.setId(ORDER_ID);

        Mockito.when(productService.existsById(PRODUCT_ID)).thenReturn(true);
        Mockito.when(orderRepository.save(any(OrderEntity.class))).thenReturn(savedOrderEntity);
        Mockito.when(orderItemRepository.saveAll(any())).thenReturn(List.of());

        OrderSuccess result = orderService.createOrder(inputOrder);

        assertThat(result).isNotNull();
        assertThat(result.getOrderId()).isEqualTo(ORDER_ID);
        assertThat(result.getMessage()).isEqualTo("Order created successfully");
        assertThat(result.getTimestamp()).isNotNull();

        verify(productService).existsById(PRODUCT_ID);
        verify(orderRepository).save(any(OrderEntity.class));
        verify(orderItemRepository).saveAll(any());
    }

    @Test
    @DisplayName("Should throw OrderValidationException when product does not exist")
    void shouldThrowExceptionWhenProductNotFound() {
        Order invalidOrder = Order.builder()
                .orderItems(List.of(OrderItem.builder()
                        .id(1L)
                        .quantity(2)
                        .productId(PRODUCT_ID)
                        .build()))
                .build();

        Mockito.when(productService.existsById(PRODUCT_ID)).thenReturn(false);

        assertThatThrownBy(() -> orderService.createOrder(invalidOrder))
                .isInstanceOf(OrderValidationException.class)
                .hasMessage("Product not found with ID: " + PRODUCT_ID);

        verify(productService).existsById(PRODUCT_ID);
        verifyNoInteractions(orderRepository, orderItemRepository);
    }

    @Test
    @DisplayName("Should throw OrderValidationException when quantity is invalid")
    void shouldThrowExceptionWhenQuantityIsInvalid() {
        Order invalidOrder = Order.builder()
                .orderItems(List.of(OrderItem.builder()
                        .id(1L)
                        .quantity(0)
                        .productId(PRODUCT_ID)
                        .build()))
                .build();

        Mockito.when(productService.existsById(PRODUCT_ID)).thenReturn(true);

        assertThatThrownBy(() -> orderService.createOrder(invalidOrder))
                .isInstanceOf(OrderValidationException.class)
                .hasMessageContaining("Invalid quantity 0 for product ID: " + PRODUCT_ID);

        verify(productService).existsById(PRODUCT_ID);
        verifyNoInteractions(orderRepository, orderItemRepository);
    }

}