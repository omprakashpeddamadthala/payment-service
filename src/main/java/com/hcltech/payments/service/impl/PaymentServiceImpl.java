package com.hcltech.payments.service.impl;


import com.hcltech.payments.dto.PaymentDetailsResponse;
import com.hcltech.payments.dto.PaymentInitiateRequest;
import com.hcltech.payments.dto.PaymentInitiateResponse;
import com.hcltech.payments.enums.PaymentStatus;
import com.hcltech.payments.exceptions.InsufficientBalanceException;
import com.hcltech.payments.exceptions.PaymentNotFoundException;
import com.hcltech.payments.exceptions.ResourceNotFoundException;
import com.hcltech.payments.mapper.PaymentMapper;
import com.hcltech.payments.model.Customer;
import com.hcltech.payments.model.Merchant;
import com.hcltech.payments.model.Payment;
import com.hcltech.payments.model.Product;
import com.hcltech.payments.repository.CustomerRepository;
import com.hcltech.payments.repository.MerchantRepository;
import com.hcltech.payments.repository.PaymentRepository;
import com.hcltech.payments.repository.ProductRepository;
import com.hcltech.payments.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {
    
    private static final BigDecimal FEE_PERCENTAGE = BigDecimal.valueOf(100);
    private static final String ORDER_PREFIX = "ORD-";
    private static final String TXN_PREFIX = "TXN-";
    
    private final PaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final MerchantRepository merchantRepository;
    private final PaymentMapper paymentMapper;
    
    @Override
    @Transactional
    public PaymentInitiateResponse initiatePayment(PaymentInitiateRequest request) {
        log.info("Initiating payment for customer: {}, product: {}", 
                request.getCustomerId(), request.getProductId());
        
        // Fetch customer
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + request.getCustomerId()));
        
        // Fetch product
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + request.getProductId()));
        
        // Calculate amounts
        BigDecimal amount = product.getPrice();
        
        BigDecimal walletFee = amount.multiply(FEE_PERCENTAGE);
        
        BigDecimal totalAmount = amount.add(walletFee);
        
        // Check wallet balance
        if (customer.getWalletBalance().compareTo(totalAmount) < 0) {
            log.error("Insufficient balance for customer: {}. Required: {}, Available: {}", customer.getCustomerId(), totalAmount, customer.getWalletBalance());
            throw new InsufficientBalanceException(
                    "Insufficient wallet balance. Required: " + totalAmount + 
                    ", Available: " + customer.getWalletBalance());
        }
        
        // Deduct from wallet
        customer.setWalletBalance(customer.getWalletBalance().subtract(totalAmount));
        customerRepository.save(customer);
        
        // Get default merchant
        Merchant merchant = getDefaultMerchant();
        
        // Calculate net amount (amount minus fee)
        BigDecimal netAmount = amount.subtract(walletFee);
        
        // Create payment
        Payment payment = Payment.builder()
                .paymentId(UUID.randomUUID().toString())
                .orderId(generateOrderId())
                .transactionReference(generateTransactionReference())
                .customer(customer)
                .product(product)
                .merchant(merchant)
                .quantity(request.getQuantity())
                .amount(amount)
                .walletFee(walletFee)
                .totalAmount(totalAmount)
                .netAmount(netAmount)
                .currencyCode(product.getCurrencyCode())
                .paymentStatus(PaymentStatus.SUCCESS)
                .notes(request.getNotes())
                .orderDate(LocalDateTime.now())
                .processedAt(LocalDateTime.now())
                .build();
        
        Payment savedPayment = paymentRepository.save(payment);
        
        log.info("Payment initiated successfully. Payment ID: {}, Order ID: {}", 
                savedPayment.getPaymentId(), savedPayment.getOrderId());
        
        return paymentMapper.toInitiateResponse(savedPayment, customer.getWalletBalance());
    }
    
    @Override
    public PaymentDetailsResponse getPaymentDetails(String paymentId) {
        log.info("Fetching payment details for payment ID: {}", paymentId);
        
        Payment payment = paymentRepository.findById(paymentId).orElseThrow(
                () -> new PaymentNotFoundException("Payment not found with ID: " + paymentId));
        
        log.info("Payment details fetched successfully for payment ID: {}", paymentId);
        return paymentMapper.toDetailsResponse(payment);
    }
    
    private String generateOrderId() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
        return ORDER_PREFIX + LocalDateTime.now().format(formatter) + "-" + 
                UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
    
    private String generateTransactionReference() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
        return TXN_PREFIX + LocalDateTime.now().format(formatter) + "-" + 
                UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
    
    private Merchant getDefaultMerchant() {
        return merchantRepository.findAll().stream()
                .findFirst()
                .orElse(createDefaultMerchant());
    }
    
    private Merchant createDefaultMerchant() {
        Merchant merchant = Merchant.builder()
                .merchantId("m1e2r3c4-5h6a-7n8t-9i0d-1a2b3c4d5e6f")
                .name("Default Merchant")
                .email("merchant@example.com")
                .build();
        return merchantRepository.save(merchant);
    }
}