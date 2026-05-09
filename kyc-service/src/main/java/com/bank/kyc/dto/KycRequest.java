package com.bank.kyc.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Schema(description = "KYC submission request")
public class KycRequest {

    @NotNull
    @Schema(description = "Customer ID", example = "1001")
    private Long customerId;

    @NotBlank
    @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN format")
    @Schema(description = "PAN card number", example = "ABCDE1234F")
    private String panNumber;

    @NotBlank
    @Pattern(regexp = "[0-9]{12}", message = "Aadhaar must be 12 digits")
    @Schema(description = "Aadhaar number", example = "123456789012")
    private String aadhaarNumber;

    @NotBlank
    @Size(min = 3, max = 100)
    @Schema(description = "Full name as per PAN", example = "Rajesh Kumar Sharma")
    private String fullName;

    @NotNull
    @Schema(description = "Date of birth (YYYY-MM-DD)", example = "1985-06-15")
    private java.time.LocalDate dateOfBirth;

    @Size(max = 500)
    private String address;

    @NotBlank
    @Pattern(regexp = "LOW|MEDIUM|HIGH", message = "Risk category must be LOW, MEDIUM, or HIGH")
    @Schema(description = "Customer risk category", example = "LOW")
    private String riskCategory;
}
