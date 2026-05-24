package com.bank.payment.controller;

import com.bank.payment.dto.PaymentRequest;
import com.bank.payment.entity.Payment;
import com.bank.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Validated
@Tag(name = "Payment Processing", description = "APIs for initiating and tracking payments on Singapore payment rails (FAST, GIRO, PayNow, SWIFT)")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initiate")
    @Operation(summary = "Initiate a payment",
               description = "Supports FAST, GIRO, PayNow, SWIFT, NETS and CHEQUE. " +
                             "SWIFT transfers require remittancePurpose (MAS AML). " +
                             "Transfers ≥ SGD 1,500 require beneficiaryAddress (FATF Travel Rule).")
    @ApiResponse(responseCode = "200", description = "Payment initiated successfully")
    @ApiResponse(responseCode = "400", description = "Validation error — check NRIC/FIN, PayNow proxy, or SWIFT/BIC fields")
    @ApiResponse(responseCode = "422", description = "Business rule violation — e.g. missing remittancePurpose for SWIFT")
    public ResponseEntity<Payment> initiatePayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.initiatePayment(request));
    }

    @GetMapping("/{paymentId}")
    @Operation(summary = "Get payment details by ID")
    @ApiResponse(responseCode = "200", description = "Payment details retrieved")
    @ApiResponse(responseCode = "404", description = "Payment not found")
    public ResponseEntity<Payment> getPayment(
            @Parameter(description = "Payment ID") @PathVariable @Positive Long paymentId) {
        return ResponseEntity.ok(paymentService.getPayment(paymentId));
    }

    @GetMapping("/reference/{refNumber}")
    @Operation(summary = "Get payment by reference number",
               description = "Looks up a payment using the bank-assigned reference (e.g. FST20240523ABCD)")
    @ApiResponse(responseCode = "200", description = "Payment found")
    @ApiResponse(responseCode = "404", description = "No payment found for this reference")
    public ResponseEntity<Payment> getByReference(
            @Parameter(description = "Bank-assigned payment reference number")
            @PathVariable @NotBlank @Size(min = 8, max = 30) String refNumber) {
        return ResponseEntity.ok(paymentService.getByReference(refNumber));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get payment history for a customer",
               description = "Returns all payments initiated by the customer, newest first.")
    @ApiResponse(responseCode = "200", description = "Payment history retrieved")
    public ResponseEntity<List<Payment>> getPaymentHistory(
            @Parameter(description = "Customer ID") @PathVariable @Positive Long customerId) {
        return ResponseEntity.ok(paymentService.getPaymentHistory(customerId));
    }

    @PostMapping("/{paymentId}/cancel")
    @Operation(summary = "Cancel a pending payment",
               description = "Only PENDING payments can be cancelled. FAST and PayNow payments " +
                             "cannot be cancelled once processed by the payment rail.")
    @ApiResponse(responseCode = "200", description = "Payment cancelled")
    @ApiResponse(responseCode = "422", description = "Payment cannot be cancelled — already processed or completed")
    public ResponseEntity<Payment> cancelPayment(
            @Parameter(description = "Payment ID") @PathVariable @Positive Long paymentId) {
        return ResponseEntity.ok(paymentService.cancelPayment(paymentId));
    }

    @GetMapping("/bic/{swiftBic}/validate")
    @Operation(summary = "Validate a SWIFT/BIC code",
               description = "Checks whether a SWIFT/BIC is registered and active for Singapore interbank routing.")
    @ApiResponse(responseCode = "200", description = "Validation result returned")
    @ApiResponse(responseCode = "400", description = "Invalid BIC format")
    public ResponseEntity<Boolean> validateSwiftBic(
            @Parameter(description = "SWIFT/BIC code to validate (8 or 11 characters)")
            @PathVariable
            @NotBlank
            @Pattern(regexp = "[A-Z]{4}[A-Z]{2}[A-Z0-9]{2}([A-Z0-9]{3})?",
                     message = "Invalid SWIFT/BIC format — expected 8 or 11 characters (e.g. DBSSSGSG)")
            String swiftBic) {
        return ResponseEntity.ok(paymentService.validateSwiftBic(swiftBic));
    }
}
