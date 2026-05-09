package com.bank.payment.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "PAYMENTS", indexes = {
    @Index(name = "idx_payment_customer",  columnList = "CUSTOMER_ID"),
    @Index(name = "idx_payment_status",    columnList = "STATUS"),
    @Index(name = "idx_payment_ref",       columnList = "REFERENCE_NUMBER", unique = true),
    @Index(name = "idx_payment_ifsc",      columnList = "BENEFICIARY_IFSC")
})
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PAYMENT_ID")
    private Long paymentId;

    @Column(name = "CUSTOMER_ID", nullable = false)
    private Long customerId;

    @Column(name = "REFERENCE_NUMBER", nullable = false, unique = true, length = 30)
    private String referenceNumber;

    @Column(name = "PAYMENT_TYPE", nullable = false, length = 20)
    private String paymentType;

    @Column(name = "AMOUNT", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "CURRENCY", length = 3)
    private String currency;

    @Column(name = "SENDER_ACCOUNT", nullable = false, length = 20)
    private String senderAccount;

    @Column(name = "BENEFICIARY_ACCOUNT", nullable = false, length = 20)
    private String beneficiaryAccount;

    @Column(name = "BENEFICIARY_IFSC", nullable = false, length = 11)
    private String beneficiaryIfsc;

    @Column(name = "BENEFICIARY_NAME", length = 100)
    private String beneficiaryName;

    @Column(name = "PAN_NUMBER", length = 10)
    private String panNumber;

    @Column(name = "STATUS", length = 20)
    private String status;

    @Column(name = "INITIATED_AT")
    private LocalDateTime initiatedAt;

    @Column(name = "COMPLETED_AT")
    private LocalDateTime completedAt;
}
