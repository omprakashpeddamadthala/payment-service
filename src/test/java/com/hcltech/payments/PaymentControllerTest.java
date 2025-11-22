package com.hcltech.payments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcltech.payments.controller.PaymentController;
import com.hcltech.payments.dto.PaymentDetailsResponse;
import com.hcltech.payments.dto.PaymentInitiateRequest;
import com.hcltech.payments.dto.PaymentInitiateResponse;
import com.hcltech.payments.exceptions.InsufficientBalanceException;
import com.hcltech.payments.exceptions.PaymentNotFoundException;
import com.hcltech.payments.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
@DisplayName("Payment Controller Tests")
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PaymentService paymentService;

    private PaymentInitiateRequest paymentRequest;
    private PaymentInitiateResponse paymentResponse;
    private PaymentDetailsResponse paymentDetailsResponse;

    @BeforeEach
    void setUp() {
        // Setup test data
        paymentRequest = PaymentInitiateRequest.builder()
                .customerId("c1e2d3a4-5b6c-7d8e-9f0a-1b2c3d4e5f6a")
                .productId("pr2o3d4u-6c7t-8a9b-0c1d-2e3f4g5h6i7j")
                .quantity(1)
                .notes("Test payment")
                .build();

        paymentResponse = PaymentInitiateResponse.builder()
                .paymentId("p1q2w3e4-5r6t-7y8u-9i0o-1p2a3s4d5f6g")
                .orderId("ORD-20240120-001234")
                .transactionReference("TXN-20240120-103000-ABCD")
                .amount(new BigDecimal("5000.00"))
                .walletFee(new BigDecimal("11.99"))
                .totalAmount(new BigDecimal("5000.00"))
                .currencyCode("USD")
                .paymentStatus("SUCCESS")
                .build();

        paymentDetailsResponse = PaymentDetailsResponse.builder()
                .paymentId("p1q2w3e4-5r6t-7y8u-9i0o-1p2a3s4d5f6g")
                .orderId("ORD-20240120-001234")
                .transactionReference("TXN-20240120-103000-ABCD")
                .amount(new BigDecimal("5000.00"))
                .walletFee(new BigDecimal("11.99"))
                .netAmount(new BigDecimal("4850.00"))
                .currencyCode("USD")
                .paymentStatus("SUCCESS")
                .orderDate(LocalDateTime.now())
                .processedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should initiate payment successfully")
    void testInitiatePayment_Success() throws Exception {
        // Given
        when(paymentService.initiatePayment(any(PaymentInitiateRequest.class)))
                .thenReturn(paymentResponse);

        // When & Then
        mockMvc.perform(post("/api/v1/payments/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.paymentId", is("p1q2w3e4-5r6t-7y8u-9i0o-1p2a3s4d5f6g")))
                .andExpect(jsonPath("$.data.orderId", is("ORD-20240120-001234")))
                .andExpect(jsonPath("$.data.paymentStatus", is("SUCCESS")))
                .andExpect(jsonPath("$.data.amount", is(5000.00)))
                .andExpect(jsonPath("$.data.currencyCode", is("USD")))
                .andExpect(jsonPath("$.data.message", is("Payment processed successfully")));
    }

    @Test
    @DisplayName("Should return validation error when request is invalid")
    void testInitiatePayment_ValidationError() throws Exception {
        // Given - Invalid request (missing required fields)
        PaymentInitiateRequest invalidRequest = PaymentInitiateRequest.builder()
                .customerId("")  // Empty customerId
                .productId(null)  // Null productId
                .quantity(0)  // Invalid quantity
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/payments/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return error when customer has insufficient balance")
    void testInitiatePayment_InsufficientBalance() throws Exception {
        // Given
        when(paymentService.initiatePayment(any(PaymentInitiateRequest.class)))
                .thenThrow(new InsufficientBalanceException(
                        "Insufficient wallet balance. Required: 5000.00, Available: 3000.00"));

        // When & Then
        mockMvc.perform(post("/api/v1/payments/initiate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(paymentRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("Insufficient wallet balance")));
    }

    @Test
    @DisplayName("Should get payment details successfully")
    void testGetPaymentDetails_Success() throws Exception {
        // Given
        String paymentId = "p1q2w3e4-5r6t-7y8u-9i0o-1p2a3s4d5f6g";
        when(paymentService.getPaymentDetails(eq(paymentId)))
                .thenReturn(paymentDetailsResponse);

        // When & Then
        mockMvc.perform(get("/api/v1/payments/{paymentId}", paymentId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.paymentId", is(paymentId)))
                .andExpect(jsonPath("$.data.orderId", is("ORD-20240120-001234")))
                .andExpect(jsonPath("$.data.customerName", is("John Doe")))
                .andExpect(jsonPath("$.data.productName", is("Premium Gadget")))
                .andExpect(jsonPath("$.data.merchantName", is("Tech Store")))
                .andExpect(jsonPath("$.data.paymentStatus", is("SUCCESS")))
                .andExpect(jsonPath("$.data.amount", is(5000.00)));
    }

    @Test
    @DisplayName("Should return 404 when payment not found")
    void testGetPaymentDetails_PaymentNotFound() throws Exception {
        // Given
        String paymentId = "non-existent-payment-id";
        when(paymentService.getPaymentDetails(eq(paymentId)))
                .thenThrow(new PaymentNotFoundException("Payment not found with ID: " + paymentId));

        // When & Then
        mockMvc.perform(get("/api/v1/payments/{paymentId}", paymentId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("Payment not found")));
    }
}