package com.hcltech.payments.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payment initiation request")
public class PaymentInitiateRequest {
    
    @NotBlank(message = "Customer ID is required")
    @Schema(description = "Customer unique identifier")
    private String customerId;
    
    @NotBlank(message = "Product ID is required")
    @Schema(description = "Product unique identifier")
    private String productId;
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Schema(description = "Product quantity", example = "1")
    private Integer quantity;
    
    @Schema(description = "Additional notes", example = "Urgent delivery required")
    private String notes;
}