package js.deichmann.bistroapi.controller;

import js.deichmann.bistroapi.exception.GlobalExceptionHandler;
import js.deichmann.bistroapi.exception.OrderNotFoundException;
import js.deichmann.bistroapi.exception.OrderValidationException;
import js.deichmann.bistroapi.model.Order;
import js.deichmann.bistroapi.model.responses.OrderDetailsResponse;
import js.deichmann.bistroapi.model.responses.OrderSuccess;
import js.deichmann.bistroapi.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderController Unit Tests")
public class OrderControllerUnitTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(orderController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }


    @Test
    @DisplayName("getDetails should return 200 and order details")
    void shouldGetOrderDetailsSuccessfully() throws Exception {
        long orderId = 1L;
        OrderDetailsResponse response = new OrderDetailsResponse(
                Order.builder().id(orderId).build(),
                "Receipt string"
        );

        Mockito.when(orderService.getOrderDetails(orderId)).thenReturn(response);

        mockMvc.perform(get("/orders/{id}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.order.id").value(orderId))
                .andExpect(jsonPath("$.receiptString").value("Receipt string"));

        verify(orderService).getOrderDetails(orderId);
    }

    @Test
    @DisplayName("getDetails should return 404 when order not found")
    void shouldReturn404WhenOrderNotFound() throws Exception {
        long orderId = 999L;
        Mockito.when(orderService.getOrderDetails(orderId))
                .thenThrow(new OrderNotFoundException("Invalid order id: " + orderId));

        mockMvc.perform(get("/orders/{id}", orderId))
                .andExpect(status().isNotFound());

        verify(orderService).getOrderDetails(orderId);
    }

    @Test
    @DisplayName("postOrder should return 201 and order success")
    void shouldCreateOrderSuccessfully() throws Exception {
        LocalDateTime localDateTime = LocalDateTime.of(2025, 1, 1, 1, 1);
        OrderSuccess response = new OrderSuccess(1L, "Order created successfully", localDateTime);
        Mockito.when(orderService.createOrder(any(Order.class))).thenReturn(response);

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
                .andExpect(jsonPath("$.orderId").value(1L))
                .andExpect(jsonPath("$.message").value("Order created successfully"));

        verify(orderService).createOrder(any(Order.class));
    }

    @Test
    @DisplayName("postOrder should return 422 when validation fails")
    void shouldReturn422WhenValidationFails() throws Exception {
        Mockito.when(orderService.createOrder(any(Order.class)))
                .thenThrow(new OrderValidationException("Product not found with ID: 999"));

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
                .andExpect(status().isUnprocessableEntity());

        verify(orderService).createOrder(any(Order.class));
    }

}
