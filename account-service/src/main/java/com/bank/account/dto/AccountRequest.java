package com.bank.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Account opening request")
public class AccountRequest {

    @NotNull
    @Schema(description = "Customer ID", example = "1001")
    private Long customerId;

    @NotBlank
    @Pattern(regexp = "SAVINGS|CURRENT|SALARY|NRI|FD", message = "Invalid account type")
    @Schema(description = "Type of account", example = "SAVINGS")
    private String accountType;

    @NotBlank
    @Pattern(regexp = "[A-Z]{4}0[A-Z0-9]{6}", message = "Invalid IFSC code")
    @Schema(description = "Branch IFSC code", example = "SBIN0001234")
    private String ifscCode;

    @DecimalMin(value = "500.00", message = "Minimum opening balance is ₹500")
    private java.math.BigDecimal initialDeposit;

    @Schema(description = "Currency (default INR)", example = "INR")
    private String currency = "INR";

    public Long getCustomerId()                        { return customerId; }
    public void setCustomerId(Long customerId)         { this.customerId = customerId; }
    public String getAccountType()                     { return accountType; }
    public void setAccountType(String accountType)     { this.accountType = accountType; }
    public String getIfscCode()                        { return ifscCode; }
    public void setIfscCode(String ifscCode)           { this.ifscCode = ifscCode; }
    public java.math.BigDecimal getInitialDeposit()    { return initialDeposit; }
    public void setInitialDeposit(java.math.BigDecimal d) { this.initialDeposit = d; }
    public String getCurrency()                        { return currency; }
    public void setCurrency(String currency)           { this.currency = currency; }
}
