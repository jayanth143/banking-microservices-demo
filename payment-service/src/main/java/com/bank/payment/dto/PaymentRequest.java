package com.bank.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentRequest {

    @NotNull
    private Long customerId;

    @NotBlank
    @Pattern(regexp = "[A-Z]{4}0[A-Z0-9]{6}", message = "Invalid IFSC code")
    private String beneficiaryIfsc;

    @NotBlank
    @Size(min = 9, max = 18)
    private String beneficiaryAccount;

    @NotBlank
    @Size(max = 100)
    private String beneficiaryName;

    @NotNull
    @DecimalMin(value = "1.00", message = "Minimum payment is ₹1")
    @DecimalMax(value = "1000000.00", message = "Maximum single payment is ₹10,00,000")
    private BigDecimal amount;

    @NotBlank
    private String paymentType;

    @NotBlank
    private String senderAccount;

    @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN")
    private String panNumber;
}
