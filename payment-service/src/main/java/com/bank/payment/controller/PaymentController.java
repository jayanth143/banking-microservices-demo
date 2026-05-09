package com.bank.payment.controller;

import com.bank.payment.dto.PaymentRequest;
import com.bank.payment.entity.Payment;
import com.bank.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Processing", description = "APIs for initiating and tracking payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate")
    @Operation(summary = "Initiate a new payment (NEFT/RTGS/IMPS/UPI)")
    @ApiResponse(responseCode = "200", description = "Payment initiated")
    @ApiResponse(responseCode = "400", description = "Validation error")
    public ResponseEntity<Payment> initiatePayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.initiatePayment(request));
    }

    @GetMapping("/{paymentId}")
    @Operation(summary = "Get payment details")
    @ApiResponse(responseCode = "200", description = "Payment details retrieved")
    public ResponseEntity<Payment> getPayment(
            @Parameter(description = "Payment ID") @PathVariable Long paymentId) {
        return ResponseEntity.ok(paymentService.getPayment(paymentId));
    }

    @GetMapping("/reference/{refNumber}")
    // missing @Operation — for swagger compliance testing
    public ResponseEntity<Payment> getByReference(@PathVariable String refNumber) {
        return ResponseEntity.ok(paymentService.getByReference(refNumber));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get payment history for a customer")
    @ApiResponse(responseCode = "200", description = "Payment history retrieved")
    public ResponseEntity<List<Payment>> getPaymentHistory(
            @Parameter(description = "Customer ID") @PathVariable Long customerId) {
        return ResponseEntity.ok(paymentService.getPaymentHistory(customerId));
    }

    @PostMapping("/{paymentId}/cancel")
    // missing @Operation — for swagger compliance testing
    public ResponseEntity<Payment> cancelPayment(@PathVariable Long paymentId) {
        return ResponseEntity.ok(paymentService.cancelPayment(paymentId));
    }

    @GetMapping("/ifsc/{ifscCode}/validate")
    @Operation(summary = "Validate IFSC code")
    @ApiResponse(responseCode = "200", description = "IFSC validation result")
    public ResponseEntity<Boolean> validateIfsc(
            @Parameter(description = "IFSC code to validate") @PathVariable String ifscCode) {
        return ResponseEntity.ok(paymentService.validateIfsc(ifscCode));
    }
}
