package com.bank.kyc.controller;

import com.bank.kyc.dto.KycRequest;
import com.bank.kyc.entity.KycRecord;
import com.bank.kyc.service.KycService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/kyc")
@RequiredArgsConstructor
@Tag(name = "KYC Verification", description = "APIs for KYC submission and verification")
public class KycController {

    private final KycService kycService;

    @PostMapping("/submit")
    @Operation(summary = "Submit KYC documents for verification")
    @ApiResponse(responseCode = "200", description = "KYC submitted successfully")
    @ApiResponse(responseCode = "400", description = "Invalid KYC data")
    public ResponseEntity<KycRecord> submitKyc(@Valid @RequestBody KycRequest request) {
        return ResponseEntity.ok(kycService.submitKyc(request));
    }

    @GetMapping("/{kycId}")
    @Operation(summary = "Get KYC record by ID")
    @ApiResponse(responseCode = "200", description = "KYC record found")
    @ApiResponse(responseCode = "404", description = "KYC record not found")
    public ResponseEntity<KycRecord> getKycRecord(
            @Parameter(description = "KYC Record ID") @PathVariable Long kycId) {
        return ResponseEntity.ok(kycService.getKycRecord(kycId));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all KYC records for a customer")
    @ApiResponse(responseCode = "200", description = "KYC records retrieved")
    public ResponseEntity<List<KycRecord>> getKycByCustomer(
            @Parameter(description = "Customer ID") @PathVariable Long customerId) {
        return ResponseEntity.ok(kycService.getKycByCustomer(customerId));
    }

    @PutMapping("/{kycId}/verify")
    // missing @Operation — intentional for swagger compliance testing
    public ResponseEntity<KycRecord> verifyKyc(
            @PathVariable Long kycId,
            @RequestParam String status,
            @RequestParam String verifiedBy) {
        return ResponseEntity.ok(kycService.verifyKyc(kycId, status, verifiedBy));
    }

    @GetMapping("/pan/{panNumber}")
    @Operation(summary = "Get KYC status by PAN number")
    @ApiResponse(responseCode = "200", description = "KYC status retrieved")
    public ResponseEntity<Map<String, Object>> getKycStatusByPan(
            @Parameter(description = "PAN number") @PathVariable String panNumber) {
        return ResponseEntity.ok(kycService.getKycStatusByPan(panNumber));
    }

    @GetMapping("/pending")
    // missing @Operation — intentional for swagger compliance testing
    public ResponseEntity<List<Map<String, Object>>> getPendingVerifications(
            @RequestParam(required = false) String riskCategory) {
        return ResponseEntity.ok(kycService.getPendingVerifications(riskCategory));
    }

    @PostMapping("/{kycId}/flag")
    @Operation(summary = "Flag KYC record for manual review")
    @ApiResponse(responseCode = "200", description = "KYC flagged")
    public ResponseEntity<KycRecord> flagKyc(
            @PathVariable Long kycId,
            @RequestParam String reason) {
        return ResponseEntity.ok(kycService.flagKyc(kycId, reason));
    }

    @GetMapping("/expiring")
    @Operation(summary = "Get KYC records expiring within days")
    @ApiResponse(responseCode = "200", description = "Expiring KYC records")
    public ResponseEntity<List<Map<String, Object>>> getExpiringKyc(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(kycService.getExpiringKyc(days));
    }
}
