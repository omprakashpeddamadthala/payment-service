package com.hcltech.payments.mapper;

import com.hcltech.payments.dto.PaymentDetailsResponse;
import com.hcltech.payments.dto.PaymentInitiateResponse;
import com.hcltech.payments.model.Payment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PaymentMapper {
    
    public PaymentInitiateResponse toInitiateResponse(Payment payment, BigDecimal currentBalance) {
        return PaymentInitiateResponse.builder()
                .paymentId(payment.getPaymentId())
                .orderId(payment.getOrderId())
                .transactionReference(payment.getTransactionReference())
                .paymentStatus(payment.getPaymentStatus().name())
                .customer(PaymentInitiateResponse.CustomerInfo.builder()
                        .customerId(payment.getCustomer().getCustomerId())
                        .name(payment.getCustomer().getName())
                        .email(payment.getCustomer().getEmail())
                        .build())
                .product(PaymentInitiateResponse.ProductInfo.builder()
                        .productId(payment.getProduct().getProductId())
                        .name(payment.getProduct().getName())
                        .price(payment.getProduct().getPrice())
                        .build())
                .amount(payment.getAmount())
                .walletFee(payment.getWalletFee())
                .totalAmount(payment.getTotalAmount())
                .currencyCode(payment.getCurrencyCode())
                .walletBalance(PaymentInitiateResponse.WalletBalanceInfo.builder()
                        .currentBalance(currentBalance)
                        .build())
                .orderDate(payment.getOrderDate())
                .build();
    }
    
    public PaymentDetailsResponse toDetailsResponse(Payment payment) {
        return PaymentDetailsResponse.builder()
                .paymentId(payment.getPaymentId())
                .orderId(payment.getOrderId())
                .transactionReference(payment.getTransactionReference())
                .paymentStatus(payment.getPaymentStatus().name())
                .customerId(payment.getCustomer().getCustomerId())
                .productId(payment.getProduct().getProductId())
                .merchantId(payment.getMerchant() != null ? 
                        payment.getMerchant().getMerchantId() : null)
                .amount(payment.getAmount())
                .walletFee(payment.getWalletFee())
                .netAmount(payment.getNetAmount())
                .currencyCode(payment.getCurrencyCode())
                .orderDate(payment.getOrderDate())
                .processedAt(payment.getProcessedAt())
                .build();
    }
}