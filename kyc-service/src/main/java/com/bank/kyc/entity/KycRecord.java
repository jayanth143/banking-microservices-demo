package com.bank.kyc.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "KYC_RECORDS", indexes = {
    @Index(name = "idx_kyc_customer",   columnList = "CUSTOMER_ID"),
    @Index(name = "idx_kyc_pan",        columnList = "PAN_NUMBER"),
    @Index(name = "idx_kyc_status",     columnList = "VERIFICATION_STATUS"),
    @Index(name = "idx_kyc_aadhaar",    columnList = "AADHAAR_NUMBER", unique = true)
})
public class KycRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "KYC_ID")
    private Long kycId;

    @Column(name = "CUSTOMER_ID", nullable = false)
    private Long customerId;

    @Column(name = "PAN_NUMBER", nullable = false, length = 10)
    private String panNumber;

    @Column(name = "AADHAAR_NUMBER", length = 12, unique = true)
    private String aadhaarNumber;

    @Column(name = "FULL_NAME", nullable = false, length = 100)
    private String fullName;

    @Column(name = "DATE_OF_BIRTH")
    private java.time.LocalDate dateOfBirth;

    @Column(name = "ADDRESS", length = 500)
    private String address;

    @Column(name = "VERIFICATION_STATUS", length = 20)
    private String verificationStatus;

    @Column(name = "RISK_CATEGORY", length = 20)
    private String riskCategory;

    @Column(name = "VERIFIED_BY", length = 50)
    private String verifiedBy;

    @Column(name = "SUBMITTED_AT")
    private LocalDateTime submittedAt;

    @Column(name = "VERIFIED_AT")
    private LocalDateTime verifiedAt;

    @Column(name = "EXPIRY_DATE")
    private java.time.LocalDate expiryDate;
}
