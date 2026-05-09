package com.bank.customer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Schema(description = "Customer registration request")
public class CustomerRequest {

    @NotBlank(message = "Full name is mandatory")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Schema(description = "Customer full name", example = "Rajesh Kumar")
    private String fullName;

    @NotBlank(message = "PAN number is mandatory")
    @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN format")
    @Schema(description = "PAN card number", example = "ABCDE1234F")
    private String panNumber;

    @Pattern(regexp = "[0-9]{12}", message = "Aadhaar must be 12 digits")
    private String aadhaarNumber;

    @NotNull(message = "Date of birth is mandatory")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Mobile number is mandatory")
    @Pattern(regexp = "[6-9][0-9]{9}", message = "Invalid Indian mobile number")
    @Schema(description = "10-digit mobile number", example = "9876543210")
    private String mobileNumber;

    @NotBlank(message = "Email is mandatory")
    @Email(message = "Invalid email address")
    private String email;

    @NotBlank(message = "Address is mandatory")
    private String address;

    @NotBlank(message = "City is mandatory")
    private String city;

    @NotBlank(message = "Pincode is mandatory")
    @Pattern(regexp = "[1-9][0-9]{5}", message = "Invalid pincode")
    private String pincode;

    @NotBlank(message = "Customer type is mandatory")
    private String customerType;
}
