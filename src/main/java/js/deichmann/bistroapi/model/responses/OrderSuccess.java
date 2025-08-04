package js.deichmann.bistroapi.model.responses;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@Schema(
        name = "OrderSuccess",
        description = "Success response returned after successfully creating an order",
        example = """
        {
          "orderId": 123,
          "message": "Order created successfully",
          "timestamp": "2024-01-15T18:30:00"
        }
        """
)
public class OrderSuccess {
    @Schema(
            description = "Id assigned to the newly created order",
            example = "123")
    private long orderId;
    @Schema(
            description = "Confirmation message indicating successful order creation",
            example = "Order created successfully"
    )
    private String message;

    @Schema(
            description = "Exact timestamp when the order was created",
            example = "2024-01-15T18:30:00",
            type = "string",
            format = "date-time"
    )
    private LocalDateTime timestamp;
}