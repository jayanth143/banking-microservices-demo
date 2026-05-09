package com.bank.loan.controller;

import com.bank.loan.dto.LoanApplicationRequest;
import com.bank.loan.entity.LoanApplication;
import com.bank.loan.service.LoanService;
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

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
@Tag(name = "Loan Management", description = "APIs for loan application lifecycle")
public class LoanController {

    private final LoanService loanService;

    @PostMapping("/apply")
    @Operation(summary = "Apply for a new loan",
               description = "Submit a new loan application with customer and financial details")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Loan application submitted successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request payload"),
        @ApiResponse(responseCode = "409", description = "Duplicate application exists")
    })
    public ResponseEntity<LoanApplication> applyLoan(@Valid @RequestBody LoanApplicationRequest request) {
        return ResponseEntity.ok(loanService.applyLoan(request));
    }

    @GetMapping("/{loanId}")
    @Operation(summary = "Get loan details by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Loan found"),
        @ApiResponse(responseCode = "404", description = "Loan not found")
    })
    public ResponseEntity<LoanApplication> getLoan(
            @Parameter(description = "Loan application ID") @PathVariable Long loanId) {
        return ResponseEntity.ok(loanService.getLoan(loanId));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all loans for a customer")
    @ApiResponse(responseCode = "200", description = "List of loans retrieved")
    public ResponseEntity<List<LoanApplication>> getLoansByCustomer(
            @Parameter(description = "Customer ID") @PathVariable Long customerId) {
        return ResponseEntity.ok(loanService.getLoansByCustomer(customerId));
    }

    // intentionally missing @Operation — for swagger compliance testing
    @PutMapping("/{loanId}/approve")
    public ResponseEntity<LoanApplication> approveLoan(
            @PathVariable Long loanId,
            @RequestParam String remarks) {
        return ResponseEntity.ok(loanService.approveLoan(loanId, remarks));
    }

    // intentionally missing @Operation and @ApiResponse — for swagger compliance testing
    @PutMapping("/{loanId}/reject")
    public ResponseEntity<LoanApplication> rejectLoan(
            @PathVariable Long loanId,
            @RequestParam String reason) {
        return ResponseEntity.ok(loanService.rejectLoan(loanId, reason));
    }

    @DeleteMapping("/{loanId}")
    // intentionally missing all swagger docs — for compliance testing
    public ResponseEntity<Void> cancelLoan(@PathVariable Long loanId) {
        loanService.cancelLoan(loanId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pan/{panNumber}")
    @Operation(summary = "Get loans by PAN number")
    @ApiResponse(responseCode = "200", description = "Loans retrieved")
    public ResponseEntity<List<LoanApplication>> getLoansByPan(
            @Parameter(description = "Customer PAN number") @PathVariable String panNumber) {
        return ResponseEntity.ok(loanService.getLoansByPan(panNumber));
    }

    @GetMapping("/ifsc/{ifscCode}")
    public ResponseEntity<List<LoanApplication>> getLoansByIfsc(@PathVariable String ifscCode) {
        return ResponseEntity.ok(loanService.getLoansByIfsc(ifscCode));
    }
}
