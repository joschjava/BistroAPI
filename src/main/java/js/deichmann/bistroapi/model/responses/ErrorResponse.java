package js.deichmann.bistroapi.model.responses;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
@Schema(
        name = "ErrorResponse",
        description = "Error response for failed requests",
        example = """
        {
          "message": "Product not found with ID: 999",
          "status": 404
        }
        """
)
public class ErrorResponse {
    @Schema(description = "Error description", example = "Product not found with ID: 999")
    private String message;
    @Schema(description = "HTTP status code", example = "404")
    private int status;
}
