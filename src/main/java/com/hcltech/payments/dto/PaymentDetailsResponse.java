package com.hcltech.payments.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Payment details response")
public class PaymentDetailsResponse {
    
    @Schema(description = "Payment unique identifier")
    private String paymentId;
    
    @Schema(description = "Order identifier")
    private String orderId;
    
    @Schema(description = "Transaction reference")
    private String transactionReference;
    
    @Schema(description = "Payment status")
    private String paymentStatus;
    
    @Schema(description = "Customer identifier")
    private String customerId;
    
    @Schema(description = "Product identifier")
    private String productId;
    
    @Schema(description = "Merchant identifier")
    private String merchantId;
    
    @Schema(description = "Payment amount")
    private BigDecimal amount;
    
    @Schema(description = "Wallet fee")
    private BigDecimal walletFee;
    
    @Schema(description = "Net amount")
    private BigDecimal netAmount;
    
    @Schema(description = "Currency code")
    private String currencyCode;
    
    @Schema(description = "Order date")
    private LocalDateTime orderDate;
    
    @Schema(description = "Processing timestamp")
    private LocalDateTime processedAt;
}