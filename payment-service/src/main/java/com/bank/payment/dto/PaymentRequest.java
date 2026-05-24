package com.bank.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "Payment initiation request (Singapore operations)")
public class PaymentRequest {

    @NotNull
    @Positive(message = "Customer ID must be a positive number")
    @Schema(description = "Customer ID", example = "1001")
    private Long customerId;

    // ── Singapore KYC — replaces PAN (India-specific) ─────────────────────────

    @NotBlank
    @Pattern(regexp = "[STFGM]\\d{7}[A-Z]",
             message = "Invalid Singapore NRIC/FIN — expected format: S1234567A")
    @Schema(description = "Sender NRIC/FIN for MAS KYC verification", example = "S1234567A")
    private String senderNricFin;

    // ── Sender account ─────────────────────────────────────────────────────────

    @NotBlank
    @Size(min = 5, max = 20, message = "Sender account number must be 5–20 characters")
    @Schema(description = "Sender's bank account number", example = "SB17165432AB")
    private String senderAccount;

    // ── Beneficiary details ────────────────────────────────────────────────────

    @NotBlank
    @Size(min = 2, max = 100, message = "Beneficiary name must be 2–100 characters")
    @Schema(description = "Beneficiary full name as per bank records", example = "TAN AH KOW")
    private String beneficiaryName;

    @NotBlank
    @Size(min = 5, max = 34, message = "Beneficiary account number must be 5–34 characters")
    @Schema(description = "Beneficiary account number (local or IBAN for international)", example = "SB28765432CD")
    private String beneficiaryAccount;

    // ── Payment rail (Singapore) ───────────────────────────────────────────────

    @NotBlank
    @Pattern(regexp = "FAST|GIRO|PAYNOW|SWIFT|NETS|CHEQUE",
             message = "Invalid payment type — must be one of: FAST, GIRO, PAYNOW, SWIFT, NETS, CHEQUE")
    @Schema(description = "Singapore payment rail", example = "FAST")
    private String paymentType;

    // ── Amount and currency ────────────────────────────────────────────────────

    @NotNull
    @DecimalMin(value = "0.01", message = "Payment amount must be at least SGD 0.01")
    @DecimalMax(value = "200000.00",
                message = "Amount exceeds MAS single-transaction limit of SGD 200,000 for FAST/PayNow — use SWIFT for higher amounts")
    @Schema(description = "Payment amount", example = "1500.00")
    private BigDecimal amount;

    @NotBlank
    @Pattern(regexp = "SGD|USD|EUR|GBP|AUD|HKD|JPY|CNH",
             message = "Currency not supported for Singapore operations")
    @Schema(description = "Payment currency (SGD for domestic)", example = "SGD")
    private String currency = "SGD";

    // ── PayNow proxy (required when paymentType = PAYNOW) ─────────────────────
    // Accepts: Singapore mobile (+6591234567), NRIC/FIN, or UEN (business)

    @Pattern(regexp = "\\+65[689]\\d{7}|[STFGM]\\d{7}[A-Z]|\\d{8,10}[A-Z]",
             message = "Invalid PayNow proxy — must be a Singapore mobile (+6591234567), NRIC/FIN, or UEN")
    @Schema(description = "PayNow proxy: Singapore mobile, NRIC/FIN, or UEN (required for PAYNOW transfers)", example = "+6591234567")
    private String payNowProxy;

    // ── SWIFT/BIC (required when paymentType = SWIFT) ─────────────────────────

    @Pattern(regexp = "[A-Z]{4}[A-Z]{2}[A-Z0-9]{2}([A-Z0-9]{3})?",
             message = "Invalid SWIFT/BIC code — expected 8 or 11 character format (e.g. DBSSSGSG)")
    @Schema(description = "Beneficiary bank SWIFT/BIC code (required for international SWIFT transfers)", example = "DBSSSGSG")
    private String swiftBic;

    // ── Remittance purpose (MAS AML requirement for cross-border transfers) ────

    @Pattern(regexp = "TRADE|SALARY|DIVIDEND|INVESTMENT|FAMILY_SUPPORT|EDUCATION|MEDICAL|LOAN_REPAYMENT|OTHER",
             message = "Invalid remittance purpose code")
    @Schema(description = "Purpose of remittance — mandatory for SWIFT transfers (MAS AML Notice 626)", example = "SALARY")
    private String remittancePurpose;

    // ── MAS Travel Rule (FATF R.16): required for transfers >= SGD 1,500 ──────

    @Size(max = 100, message = "Beneficiary address must not exceed 100 characters")
    @Schema(description = "Beneficiary address — required under FATF Travel Rule for transfers ≥ SGD 1,500", example = "10 Raffles Place, Singapore 048621")
    private String beneficiaryAddress;
}
