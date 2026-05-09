package com.bank.loan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "Loan application request payload")
public class LoanApplicationRequest {

    @NotNull(message = "Customer ID is mandatory")
    @Schema(description = "Unique customer identifier", example = "1001")
    private Long customerId;

    @NotBlank(message = "PAN number is mandatory")
    @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN format")
    @Schema(description = "PAN card number", example = "ABCDE1234F")
    private String panNumber;

    @NotBlank(message = "IFSC code is mandatory")
    @Pattern(regexp = "[A-Z]{4}0[A-Z0-9]{6}", message = "Invalid IFSC format")
    @Schema(description = "Bank IFSC code", example = "HDFC0001234")
    private String ifscCode;

    @NotNull(message = "Loan amount is mandatory")
    @Min(value = 10000, message = "Minimum loan amount is 10,000")
    @Max(value = 50000000, message = "Maximum loan amount is 5,00,00,000")
    @Schema(description = "Requested loan amount in INR", example = "500000")
    private BigDecimal loanAmount;

    @NotBlank(message = "Loan type is mandatory")
    @Schema(description = "Type of loan: HOME, PERSONAL, VEHICLE, EDUCATION", example = "HOME")
    private String loanType;

    @NotNull(message = "Tenure is mandatory")
    @Min(value = 6,  message = "Minimum tenure is 6 months")
    @Max(value = 360, message = "Maximum tenure is 360 months")
    @Schema(description = "Loan tenure in months", example = "240")
    private Integer tenureMonths;

    @NotBlank(message = "Account number is mandatory")
    @Size(min = 9, max = 18, message = "Account number must be between 9 and 18 digits")
    private String accountNumber;
}
