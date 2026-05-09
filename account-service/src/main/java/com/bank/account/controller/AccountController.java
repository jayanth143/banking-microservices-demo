package com.bank.account.controller;

import com.bank.account.dto.AccountRequest;
import com.bank.account.entity.Account;
import com.bank.account.service.AccountService;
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
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Management", description = "APIs for opening and managing bank accounts")
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/open")
    @Operation(summary = "Open a new bank account")
    @ApiResponse(responseCode = "200", description = "Account opened successfully")
    @ApiResponse(responseCode = "400", description = "Invalid account details")
    public ResponseEntity<Account> openAccount(@Valid @RequestBody AccountRequest request) {
        return ResponseEntity.ok(accountService.openAccount(request));
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Get account details by ID")
    @ApiResponse(responseCode = "200", description = "Account found")
    public ResponseEntity<Account> getAccount(
            @Parameter(description = "Account ID") @PathVariable Long accountId) {
        return ResponseEntity.ok(accountService.getAccount(accountId));
    }

    @GetMapping("/number/{accountNumber}")
    // missing @Operation — for swagger compliance testing
    public ResponseEntity<Account> getByAccountNumber(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getByAccountNumber(accountNumber));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all accounts for a customer")
    @ApiResponse(responseCode = "200", description = "Accounts retrieved")
    public ResponseEntity<List<Account>> getAccountsByCustomer(
            @Parameter(description = "Customer ID") @PathVariable Long customerId) {
        return ResponseEntity.ok(accountService.getAccountsByCustomer(customerId));
    }

    @PostMapping("/{accountId}/deposit")
    @Operation(summary = "Deposit amount into account")
    @ApiResponse(responseCode = "200", description = "Deposit successful")
    public ResponseEntity<Account> deposit(
            @PathVariable Long accountId,
            @RequestParam java.math.BigDecimal amount) {
        return ResponseEntity.ok(accountService.deposit(accountId, amount));
    }

    @PostMapping("/{accountId}/withdraw")
    // missing @Operation — for swagger compliance testing
    public ResponseEntity<Account> withdraw(
            @PathVariable Long accountId,
            @RequestParam java.math.BigDecimal amount) {
        return ResponseEntity.ok(accountService.withdraw(accountId, amount));
    }

    @GetMapping("/{accountId}/statement")
    @Operation(summary = "Get account statement")
    @ApiResponse(responseCode = "200", description = "Statement retrieved")
    public ResponseEntity<List<Map<String, Object>>> getStatement(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(accountService.getStatement(accountId, days));
    }

    @GetMapping("/ifsc/{ifscCode}/balance-summary")
    // missing @Operation — for swagger compliance testing
    public ResponseEntity<Map<String, Object>> getBalanceSummaryByIfsc(
            @PathVariable String ifscCode) {
        return ResponseEntity.ok(accountService.getBalanceSummaryByIfsc(ifscCode));
    }

    @PostMapping("/{accountId}/close")
    @Operation(summary = "Close a bank account")
    @ApiResponse(responseCode = "200", description = "Account closed")
    public ResponseEntity<Account> closeAccount(@PathVariable Long accountId) {
        return ResponseEntity.ok(accountService.closeAccount(accountId));
    }
}
