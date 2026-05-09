package com.bank.loan.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "LOAN_APPLICATIONS", indexes = {
    @Index(name = "idx_loan_customer", columnList = "CUSTOMER_ID"),
    @Index(name = "idx_loan_pan",      columnList = "PAN_NUMBER"),
    @Index(name = "idx_loan_status",   columnList = "STATUS")
})
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LOAN_ID")
    private Long loanId;

    @Column(name = "CUSTOMER_ID", nullable = false)
    private Long customerId;

    @Column(name = "PAN_NUMBER", nullable = false, length = 10)
    private String panNumber;

    @Column(name = "IFSC_CODE", nullable = false, length = 11)
    private String ifscCode;

    @Column(name = "LOAN_AMOUNT", nullable = false, precision = 15, scale = 2)
    private BigDecimal loanAmount;

    @Column(name = "LOAN_TYPE", nullable = false, length = 20)
    private String loanType;

    @Column(name = "TENURE_MONTHS", nullable = false)
    private Integer tenureMonths;

    @Column(name = "INTEREST_RATE", precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Column(name = "STATUS", length = 20)
    private String status;

    @Column(name = "APPLIED_DATE")
    private LocalDate appliedDate;

    @Column(name = "ACCOUNT_NUMBER", length = 20)
    private String accountNumber;
}
