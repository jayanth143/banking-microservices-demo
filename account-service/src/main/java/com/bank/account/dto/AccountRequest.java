package com.bank.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Account opening request")
public class AccountRequest {

    @NotNull
    @Schema(description = "Customer ID", example = "1001")
    private Long customerId;

    // ── Singapore CDD — MAS Notice 626 ────────────────────────────────────────

    @NotBlank
    @Pattern(regexp = "[STFGM]\\d{7}[A-Z]",
             message = "Invalid Singapore NRIC/FIN — expected format: S1234567A")
    @Schema(description = "Singapore NRIC (citizens/PRs) or FIN (foreigners)", example = "S1234567A")
    private String nricFin;

    @NotNull
    @Past(message = "Date of birth must be in the past")
    @Schema(description = "Date of birth; customer must be 18 or older", example = "1990-06-15")
    private LocalDate dateOfBirth;

    @NotBlank
    @Pattern(regexp = "CITIZEN|PR|EP|SP|DP|WP|LTVP|TOURIST|OTHERS",
             message = "Invalid residential status for Singapore")
    @Schema(description = "Singapore residential/work pass status", example = "PR")
    private String residentialStatus;

    // ── Account type (MAS-approved product types) ──────────────────────────────

    @NotBlank
    @Pattern(regexp = "SAVINGS|CURRENT|FIXED_DEPOSIT|MULTIPLIER|PAYNOW_LINKED",
             message = "Invalid account type — must be one of: SAVINGS, CURRENT, FIXED_DEPOSIT, MULTIPLIER, PAYNOW_LINKED")
    @Schema(description = "Account product type", example = "SAVINGS")
    private String accountType;

    // ── Bank identifier (Singapore uses BIC/SWIFT, not IFSC) ──────────────────

    @NotBlank
    @Pattern(regexp = "[A-Z]{4}SG[A-Z0-9]{2,5}",
             message = "Invalid Singapore bank BIC — expected format: DBSSSGSG or OCBCSGSG")
    @Schema(description = "Singapore branch BIC/SWIFT code", example = "DBSSSGSG")
    private String bankBic;

    // ── Opening deposit (MAS minimum balance rules) ────────────────────────────

    @NotNull
    @DecimalMin(value = "0.00", inclusive = true,
                message = "Initial deposit cannot be negative")
    @DecimalMax(value = "9999999.99",
                message = "Initial cash deposit requires in-branch enhanced due diligence above this threshold")
    @Schema(description = "Opening deposit amount", example = "1000.00")
    private BigDecimal initialDeposit;

    // ── Currency (SGD default per MAS guidelines) ──────────────────────────────

    @NotBlank
    @Pattern(regexp = "SGD|USD|EUR|GBP|AUD|HKD|JPY|CNH",
             message = "Currency not supported for Singapore operations")
    @Schema(description = "Account currency (SGD for resident accounts)", example = "SGD")
    private String currency = "SGD";

    // ── MAS CDD — stated purpose of account ───────────────────────────────────

    @NotBlank
    @Size(min = 5, max = 255,
          message = "Purpose of account is mandatory under MAS Notice 626 CDD requirements")
    @Schema(description = "Purpose of account opening (MAS CDD)", example = "Personal savings and day-to-day transactions")
    private String purposeOfAccount;

    // ── AML — Politically Exposed Person declaration ───────────────────────────

    @NotNull(message = "PEP declaration is required under MAS AML/CFT guidelines")
    @Schema(description = "Declare if customer is a Politically Exposed Person (MAS AML requirement)", example = "false")
    private Boolean isPoliticallyExposedPerson = false;

    // ── Getters / Setters ──────────────────────────────────────────────────────

    public Long getCustomerId()                              { return customerId; }
    public void setCustomerId(Long customerId)               { this.customerId = customerId; }

    public String getNricFin()                               { return nricFin; }
    public void setNricFin(String nricFin)                   { this.nricFin = nricFin; }

    public LocalDate getDateOfBirth()                        { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth)        { this.dateOfBirth = dateOfBirth; }

    public String getResidentialStatus()                     { return residentialStatus; }
    public void setResidentialStatus(String s)               { this.residentialStatus = s; }

    public String getAccountType()                           { return accountType; }
    public void setAccountType(String accountType)           { this.accountType = accountType; }

    public String getBankBic()                               { return bankBic; }
    public void setBankBic(String bankBic)                   { this.bankBic = bankBic; }

    public BigDecimal getInitialDeposit()                    { return initialDeposit; }
    public void setInitialDeposit(BigDecimal d)              { this.initialDeposit = d; }

    public String getCurrency()                              { return currency; }
    public void setCurrency(String currency)                 { this.currency = currency; }

    public String getPurposeOfAccount()                      { return purposeOfAccount; }
    public void setPurposeOfAccount(String p)                { this.purposeOfAccount = p; }

    public Boolean getIsPoliticallyExposedPerson()           { return isPoliticallyExposedPerson; }
    public void setIsPoliticallyExposedPerson(Boolean pep)   { this.isPoliticallyExposedPerson = pep; }
}
