package com.hcltech.payments.service;


import com.hcltech.payments.dto.PaymentDetailsResponse;
import com.hcltech.payments.dto.PaymentInitiateRequest;
import com.hcltech.payments.dto.PaymentInitiateResponse;

public interface PaymentService {
    PaymentInitiateResponse initiatePayment(PaymentInitiateRequest request);
    PaymentDetailsResponse getPaymentDetails(String paymentId);
}