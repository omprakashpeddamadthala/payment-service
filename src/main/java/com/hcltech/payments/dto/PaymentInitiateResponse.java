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
@Schema(description = "Payment initiation response")
public class PaymentInitiateResponse {
    
    @Schema(description = "Payment unique identifier")
    private String paymentId;
    
    @Schema(description = "Order identifier")
    private String orderId;
    
    @Schema(description = "Transaction reference")
    private String transactionReference;
    
    @Schema(description = "Payment status")
    private String paymentStatus;
    
    @Schema(description = "Customer details")
    private CustomerInfo customer;
    
    @Schema(description = "Product details")
    private ProductInfo product;
    
    @Schema(description = "Payment amount")
    private BigDecimal amount;
    
    @Schema(description = "Wallet fee")
    private BigDecimal walletFee;
    
    @Schema(description = "Total amount")
    private BigDecimal totalAmount;
    
    @Schema(description = "Currency code")
    private String currencyCode;
    
    @Schema(description = "Wallet balance information")
    private WalletBalanceInfo walletBalance;
    
    @Schema(description = "Order date")
    private LocalDateTime orderDate;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerInfo {
        private String customerId;
        private String name;
        private String email;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductInfo {
        private String productId;
        private String name;
        private BigDecimal price;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WalletBalanceInfo {
        private BigDecimal currentBalance;
    }
}