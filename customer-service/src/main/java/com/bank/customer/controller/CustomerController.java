package com.bank.customer.controller;

import com.bank.customer.dto.CustomerRequest;
import com.bank.customer.entity.Customer;
import com.bank.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Management", description = "APIs for customer registration and profile management")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @Operation(summary = "Register a new customer")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Customer registered successfully"),
        @ApiResponse(responseCode = "400", description = "Validation failed"),
        @ApiResponse(responseCode = "409", description = "PAN already registered")
    })
    public ResponseEntity<Customer> registerCustomer(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.registerCustomer(request));
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get customer profile by ID")
    @ApiResponse(responseCode = "200", description = "Customer profile retrieved")
    public ResponseEntity<Customer> getCustomer(
            @Parameter(description = "Customer ID") @PathVariable Long customerId) {
        return ResponseEntity.ok(customerService.getCustomer(customerId));
    }

    @GetMapping("/pan/{panNumber}")
    @Operation(summary = "Get customer by PAN number")
    @ApiResponse(responseCode = "200", description = "Customer found")
    public ResponseEntity<Customer> getCustomerByPan(
            @Parameter(description = "PAN number") @PathVariable String panNumber) {
        return ResponseEntity.ok(customerService.getCustomerByPan(panNumber));
    }

    @PutMapping("/{customerId}")
    // missing @Operation — swagger compliance test
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable Long customerId,
            @Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(customerId, request));
    }

    @GetMapping("/{customerId}/credit-score")
    @Operation(summary = "Get customer credit score")
    public ResponseEntity<Map<String, Object>> getCreditScore(
            @Parameter(description = "Customer ID") @PathVariable Long customerId) {
        return ResponseEntity.ok(customerService.getCreditScore(customerId));
    }

    @GetMapping("/search")
    // missing @Operation and @Parameter docs — swagger compliance test
    public ResponseEntity<List<Customer>> searchCustomers(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String customerType,
            @RequestParam(required = false) String kycStatus) {
        return ResponseEntity.ok(customerService.searchCustomers(city, customerType, kycStatus));
    }

    @PatchMapping("/{customerId}/kyc-status")
    @Operation(summary = "Update KYC status of a customer")
    @ApiResponse(responseCode = "200", description = "KYC status updated")
    public ResponseEntity<Customer> updateKycStatus(
            @Parameter(description = "Customer ID") @PathVariable Long customerId,
            @RequestParam String kycStatus) {
        return ResponseEntity.ok(customerService.updateKycStatus(customerId, kycStatus));
    }
}
