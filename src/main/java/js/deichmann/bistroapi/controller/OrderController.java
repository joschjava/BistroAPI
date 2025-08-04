package js.deichmann.bistroapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import js.deichmann.bistroapi.model.*;
import js.deichmann.bistroapi.model.responses.ErrorResponse;
import js.deichmann.bistroapi.model.responses.OrderDetailsResponse;
import js.deichmann.bistroapi.model.responses.OrderSuccess;
import js.deichmann.bistroapi.service.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@AllArgsConstructor
@Tag(name = "Order Management", description = "APIs for managing bistro orders and retrieving order details")
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/{id}")
    @Operation(
        summary = "Retrieve order details by ID", 
        description = "Fetches a complete order all order items, and a formatted receipt string. "
    )
    @ApiResponses({
            @ApiResponse(
                responseCode = "200", 
                description = "Order found and retrieved successfully",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = OrderDetailsResponse.class),
                    examples = @ExampleObject(
                        name = "Successful Order Retrieval",
                        value = """
                        {
                          "order": {
                            "id": 12,
                            "orderTime": "2024-01-15T14:30:00",
                            "orderItems": [
                              {
                                "id": 1,
                                "quantity": 2,
                                "productId": 10
                              }
                            ]
                          },
                          "receiptString": "-------------------------\\nTable Nr. 12\\n-------------------------\\n2 x Meat Lovers @ 10.99 = 21.98\\n5 x Doner @ 8.09 = 40.45\\n-------------------------\\nSubtotal: 62.43\\nDiscount: 11%\\nTotal: 51.44\\n"
                        }
                        """
                    )
                )
            ),
            @ApiResponse(
                responseCode = "404", 
                description = "The specified order ID does not exist in the database",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(
                        name = "Order Not Found in database",
                        value = """
                        {
                          "message": "Invalid order id: 12",
                          "status": 404
                        }
                        """
                    )
                )
            )
    })
    public ResponseEntity<?> getOrderById(
        @Parameter(
            description = "Order id to retrieve", 
            example = "1",
            required = true
        )
        @PathVariable long id
    ) {
        OrderDetailsResponse orderDetails = orderService.getOrderDetails(id);
        return ResponseEntity.ok(orderDetails);
    }

    @PostMapping("")
    @Operation(
        summary = "Create a new order",
        description = "Post an order with multiple items. After validation you receive the orderId and timestamp"
    )
    @ApiResponses({
            @ApiResponse(
                responseCode = "201",
                description = "Order created successfully",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = OrderSuccess.class),
                    examples = @ExampleObject(
                        name = "Successful Order Creation",
                        value = """
                        {
                          "orderId": 15,
                          "message": "Order created successfully",
                          "timestamp": "2024-01-15T14:30:45.123",
                        }
                        """
                    )
                )
            ),
            @ApiResponse(
                responseCode = "422", 
                description = "Invalid order data - validation failed",
                content = @Content(
                    mediaType = "application/json", 
                    schema = @Schema(implementation = ErrorResponse.class),
                    examples = @ExampleObject(
                        name = "Validation Error",
                        value = """
                        {
                          "message": "Some products ids were not found or a quantity is <= 0",
                          "status": 422
                        }
                        """
                    )
                )
            )
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Order details including items to order",
        required = true,
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = Order.class),
            examples = @ExampleObject(
                name = "Sample Order Request",
                value = """
                {
                  "orderItems": [
                    {
                      "quantity": 2,
                      "productId": 10
                    },
                    {
                      "quantity": 1,
                      "productId": 20
                    }
                  ]
                }
                """
            )
        )
    )
    public ResponseEntity<?> postOrder(@RequestBody Order order) {
        OrderSuccess orderSuccess = orderService.createOrder(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderSuccess);
    }
}