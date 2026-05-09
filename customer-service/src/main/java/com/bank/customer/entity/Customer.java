package com.bank.customer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "CUSTOMERS", indexes = {
    @Index(name = "idx_customer_pan",    columnList = "PAN_NUMBER", unique = true),
    @Index(name = "idx_customer_mobile", columnList = "MOBILE_NUMBER"),
    @Index(name = "idx_customer_email",  columnList = "EMAIL")
})
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CUSTOMER_ID")
    private Long customerId;

    @Column(name = "FULL_NAME", nullable = false, length = 100)
    private String fullName;

    @Column(name = "PAN_NUMBER", nullable = false, length = 10, unique = true)
    private String panNumber;

    @Column(name = "AADHAAR_NUMBER", length = 12)
    private String aadhaarNumber;

    @Column(name = "DATE_OF_BIRTH")
    private LocalDate dateOfBirth;

    @Column(name = "MOBILE_NUMBER", nullable = false, length = 10)
    private String mobileNumber;

    @Column(name = "EMAIL", nullable = false, length = 100)
    private String email;

    @Column(name = "ADDRESS", length = 500)
    private String address;

    @Column(name = "CITY", length = 50)
    private String city;

    @Column(name = "PINCODE", length = 6)
    private String pincode;

    @Column(name = "KYC_STATUS", length = 20)
    private String kycStatus;

    @Column(name = "CREDIT_SCORE")
    private Integer creditScore;

    @Column(name = "CUSTOMER_TYPE", length = 20)
    private String customerType;
}
