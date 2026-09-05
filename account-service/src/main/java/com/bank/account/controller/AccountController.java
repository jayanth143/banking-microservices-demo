package com.bank.account.controller;

import com.bank.account.dto.AccountRequest;
import com.bank.account.entity.Account;
import com.bank.account.service.AccountService;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
//@Validated
@Tag(name = "Account Management", description = "APIs for opening and managing bank accounts (Singapore operations)")
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/open")
    @Operation(summary = "Open a new bank account",
               description = "Creates a new account after MAS CDD checks (NRIC/FIN, PEP declaration, purpose of account)")
    @ApiResponse(responseCode = "200", description = "Account opened successfully")
    @ApiResponse(responseCode = "400", description = "Validation error — check NRIC/FIN, BIC, or CDD fields")
    @ApiResponse(responseCode = "422", description = "Business rule violation — e.g. minimum age not met")
    public ResponseEntity<Account> openAccount(@Valid @RequestBody AccountRequest request) {
        return ResponseEntity.ok(accountService.openAccount(request));
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Get account details by ID")
    @ApiResponse(responseCode = "200", description = "Account found")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<Account> getAccount(
            @Parameter(description = "Account ID") @PathVariable @Positive Long accountId) {
        return ResponseEntity.ok(accountService.getAccount(accountId));
    }

    @GetMapping("/number/{accountNumber}")
    @Operation(summary = "Get account by account number",
               description = "Retrieves account details using the bank-assigned account number")
    @ApiResponse(responseCode = "200", description = "Account found")
    @ApiResponse(responseCode = "404", description = "Account not found")
    public ResponseEntity<Account> getByAccountNumber(
            @Parameter(description = "Bank-assigned account number")
            @PathVariable @NotBlank @Size(min = 5, max = 20) String accountNumber) {
        return ResponseEntity.ok(accountService.getByAccountNumber(accountNumber));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all accounts for a customer")
    @ApiResponse(responseCode = "200", description = "Accounts retrieved")
    public ResponseEntity<List<Account>> getAccountsByCustomer(
            @Parameter(description = "Customer ID") @PathVariable @Positive Long customerId) {
        return ResponseEntity.ok(accountService.getAccountsByCustomer(customerId));
    }

    @PostMapping("/{accountId}/deposit")
    @Operation(summary = "Deposit into account",
               description = "Credits the account. Amount must be positive and not exceed SGD 20,000 " +
                             "for cash deposits (MAS cash reporting threshold).")
    @ApiResponse(responseCode = "200", description = "Deposit successful")
    //@ApiResponse(responseCode = "400", description = "Invalid amount")
    public ResponseEntity<Account> deposit(
            @PathVariable @Positive Long accountId,
            @RequestParam
            @NotNull
            @DecimalMin(value = "0.01", message = "Deposit amount must be at least SGD 0.01")
            @DecimalMax(value = "200000.00", message = "Cash deposit above SGD 200,000 requires branch processing")
            BigDecimal amount) {
        return ResponseEntity.ok(accountService.deposit(accountId, amount));
    }

    @PostMapping("/{accountId}/withdraw")
    @Operation(summary = "Withdraw from account",
               description = "Debits the account. Withdrawal will fail if balance is insufficient or account is inactive.")
    @ApiResponse(responseCode = "200", description = "Withdrawal successful")
    @ApiResponse(responseCode = "400", description = "Invalid amount or insufficient balance")
    public ResponseEntity<Account> withdraw(
            @PathVariable @Positive Long accountId,
            @RequestParam
            @NotNull
            @DecimalMin(value = "0.01", message = "Withdrawal amount must be at least SGD 0.01")
            @DecimalMax(value = "200000.00", message = "Withdrawal above SGD 200,000 requires relationship manager approval")
            BigDecimal amount) {
        return ResponseEntity.ok(accountService.withdraw(accountId, amount));
    }

    @GetMapping("/{accountId}/statement")
    @Operation(summary = "Get account statement",
               description = "Returns transaction history. MAS requires 5-year record retention.")
    @ApiResponse(responseCode = "200", description = "Statement retrieved")
    public ResponseEntity<List<Map<String, Object>>> getStatement(
            @PathVariable @Positive Long accountId,
            @RequestParam(defaultValue = "30")
            @Min(value = 1, message = "Statement period must be at least 1 day")
            @Max(value = 1825, message = "Statement period cannot exceed 5 years (MAS record retention limit)")
            int days) {
        return ResponseEntity.ok(accountService.getStatement(accountId, days));
    }

    @GetMapping("/bic/{bankBic}/balance-summary")
    @Operation(summary = "Get balance summary by bank BIC",
               description = "Returns aggregate balance and account count for all active accounts under a Singapore branch BIC.")
    @ApiResponse(responseCode = "200", description = "Summary retrieved")
    //@ApiResponse(responseCode = "404", description = "No active accounts found for this BIC")
    public ResponseEntity<Map<String, Object>> getBalanceSummaryByBic(
            @Parameter(description = "Singapore bank BIC code (e.g. DBSSSGSG)")
            @PathVariable
            @NotBlank
            @Pattern(regexp = "[A-Z]{4}SG[A-Z0-9]{2,5}",
                     message = "Invalid Singapore bank BIC format")
            String bankBic) {
        return ResponseEntity.ok(accountService.getBalanceSummaryByBic(bankBic));
    }

    @PostMapping("/{accountId}/close")
    @Operation(summary = "Close a bank account",
               description = "Marks account as closed. Account must have zero balance before closure.")
    @ApiResponse(responseCode = "200", description = "Account closed")
    @ApiResponse(responseCode = "422", description = "Account cannot be closed — outstanding balance present")
    public ResponseEntity<Account> closeAccount(@PathVariable @Positive Long accountId) {
        return ResponseEntity.ok(accountService.closeAccount(accountId));
    }
}
