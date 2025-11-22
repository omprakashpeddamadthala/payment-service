package com.hcltech.payments.controller;

import com.hcltech.payments.dto.ApiResponse;
import com.hcltech.payments.dto.PaymentInitiateRequest;
import com.hcltech.payments.dto.PaymentInitiateResponse;
import com.hcltech.payments.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payment", description = "Payment management APIs")
public class PaymentController {
    
    private final PaymentService paymentService;
    
    @PostMapping("/initiate")
    @Operation(
            summary = "Initiate a payment",
            description = "Initiates a new payment transaction for a customer purchasing a product"
    )
    public ResponseEntity<ApiResponse<PaymentInitiateResponse>> initiatePayment(@Valid @RequestBody PaymentInitiateRequest request) {
        log.info("Received payment initiation request for customer: {}", request.getCustomerId());
        PaymentInitiateResponse response = paymentService.initiatePayment(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

}