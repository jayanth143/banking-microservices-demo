package com.bank.payment.service;

import com.bank.payment.dto.PaymentRequest;
import com.bank.payment.entity.Payment;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final JdbcTemplate jdbcTemplate;
    private final EntityManager entityManager;

    @Transactional
    public Payment initiatePayment(PaymentRequest request) {
        Payment payment = new Payment();
        payment.setCustomerId(request.getCustomerId());
        payment.setBeneficiaryAccount(request.getBeneficiaryAccount());
        payment.setBeneficiaryIfsc(request.getBeneficiaryIfsc());
        payment.setBeneficiaryName(request.getBeneficiaryName());
        payment.setAmount(request.getAmount());
        payment.setPaymentType(request.getPaymentType());
        payment.setSenderAccount(request.getSenderAccount());
        payment.setPanNumber(request.getPanNumber());
        payment.setCurrency("INR");
        payment.setStatus("PENDING");
        payment.setInitiatedAt(LocalDateTime.now());
        payment.setReferenceNumber(generateReference(request.getPaymentType()));
        entityManager.persist(payment);
        return payment;
    }

    public Payment getPayment(Long paymentId) {
        Payment p = entityManager.find(Payment.class, paymentId);
        if (p == null) throw new RuntimeException("Payment not found: " + paymentId);
        return p;
    }

    public Payment getByReference(String refNumber) {
        // Static SQL — extractable by JdbcTemplate analyzer
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT * FROM PAYMENTS WHERE REFERENCE_NUMBER = ?", refNumber);
        if (rows.isEmpty()) throw new RuntimeException("Payment not found: " + refNumber);
        return mapRowToPayment(rows.get(0));
    }

    public List<Payment> getPaymentHistory(Long customerId) {
        // Static SQL — extractable
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT * FROM PAYMENTS WHERE CUSTOMER_ID = ? ORDER BY INITIATED_AT DESC", customerId);
        return rows.stream().map(this::mapRowToPayment).toList();
    }

    @Transactional
    public Payment cancelPayment(Long paymentId) {
        // Static SQL — extractable
        jdbcTemplate.update(
            "UPDATE PAYMENTS SET STATUS = 'CANCELLED', COMPLETED_AT = CURRENT_TIMESTAMP " +
            "WHERE PAYMENT_ID = ? AND STATUS = 'PENDING'", paymentId);
        return getPayment(paymentId);
    }

    public boolean validateIfsc(String ifscCode) {
        // Static SQL — cross-service: queries BANK_BRANCHES table in account-service schema
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM BANK_BRANCHES WHERE IFSC_CODE = ? AND ACTIVE = TRUE",
            Integer.class, ifscCode);
        return count != null && count > 0;
    }

    public List<Map<String, Object>> searchPayments(Long customerId, String status,
                                                     String fromDate, String toDate,
                                                     String paymentType) {
        // Dynamic SQL — will be flagged by analyzer
        StringBuilder sql = new StringBuilder("SELECT * FROM PAYMENTS WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (customerId != null) {
            sql.append(" AND CUSTOMER_ID = ?");
            params.add(customerId);
        }
        if (status != null) {
            sql.append(" AND STATUS = ?");
            params.add(status);
        }
        if (fromDate != null) {
            sql.append(" AND INITIATED_AT >= ?");
            params.add(fromDate);
        }
        if (toDate != null) {
            sql.append(" AND INITIATED_AT <= ?");
            params.add(toDate);
        }
        if (paymentType != null) {
            sql.append(" AND PAYMENT_TYPE = ?");
            params.add(paymentType);
        }
        sql.append(" ORDER BY INITIATED_AT DESC");

        return jdbcTemplate.queryForList(sql.toString(), params.toArray());
    }

    public List<Map<String, Object>> getPaymentSummaryByType() {
        // Static SQL — aggregate by payment type joining PAYMENT_AUDIT_LOG
        return jdbcTemplate.queryForList(
            "SELECT P.PAYMENT_TYPE, COUNT(*) AS TOTAL_COUNT, SUM(P.AMOUNT) AS TOTAL_AMOUNT, " +
            "COUNT(CASE WHEN P.STATUS = 'COMPLETED' THEN 1 END) AS COMPLETED_COUNT " +
            "FROM PAYMENTS P " +
            "GROUP BY P.PAYMENT_TYPE " +
            "ORDER BY TOTAL_COUNT DESC");
    }

    public List<Map<String, Object>> getHighValuePendingPayments() {
        // Static SQL — cross-service join with CUSTOMERS
        return jdbcTemplate.queryForList(
            "SELECT P.PAYMENT_ID, P.REFERENCE_NUMBER, P.AMOUNT, P.PAYMENT_TYPE, " +
            "C.FULL_NAME AS CUSTOMER_NAME, C.PAN_NUMBER " +
            "FROM PAYMENTS P JOIN CUSTOMERS C ON P.CUSTOMER_ID = C.CUSTOMER_ID " +
            "WHERE P.AMOUNT >= 50000 AND P.STATUS = 'PENDING' " +
            "ORDER BY P.AMOUNT DESC");
    }

    private Payment mapRowToPayment(Map<String, Object> row) {
        Payment p = new Payment();
        p.setPaymentId(((Number) row.get("PAYMENT_ID")).longValue());
        p.setCustomerId(((Number) row.get("CUSTOMER_ID")).longValue());
        p.setReferenceNumber((String) row.get("REFERENCE_NUMBER"));
        p.setPaymentType((String) row.get("PAYMENT_TYPE"));
        p.setStatus((String) row.get("STATUS"));
        return p;
    }

    private String generateReference(String paymentType) {
        String prefix = switch (paymentType.toUpperCase()) {
            case "NEFT"  -> "NFT";
            case "RTGS"  -> "RTG";
            case "IMPS"  -> "IMP";
            case "UPI"   -> "UPI";
            default      -> "PAY";
        };
        return prefix + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now())
               + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}
