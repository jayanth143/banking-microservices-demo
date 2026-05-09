package com.bank.kyc.service;

import com.bank.kyc.dto.KycRequest;
import com.bank.kyc.entity.KycRecord;
import com.bank.kyc.mapper.KycMapper;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KycService {

    private final KycMapper kycMapper;
    private final JdbcTemplate jdbcTemplate;
    private final EntityManager entityManager;

    @Transactional
    public KycRecord submitKyc(KycRequest request) {
        KycRecord record = new KycRecord();
        record.setCustomerId(request.getCustomerId());
        record.setPanNumber(request.getPanNumber());
        record.setAadhaarNumber(request.getAadhaarNumber());
        record.setFullName(request.getFullName());
        record.setDateOfBirth(request.getDateOfBirth());
        record.setAddress(request.getAddress());
        record.setRiskCategory(request.getRiskCategory());
        record.setVerificationStatus("PENDING");
        record.setSubmittedAt(LocalDateTime.now());
        record.setExpiryDate(LocalDate.now().plusYears(5));
        entityManager.persist(record);
        return record;
    }

    public KycRecord getKycRecord(Long kycId) {
        KycRecord r = entityManager.find(KycRecord.class, kycId);
        if (r == null) throw new RuntimeException("KYC record not found: " + kycId);
        return r;
    }

    public List<KycRecord> getKycByCustomer(Long customerId) {
        // Delegates to MyBatis mapper
        return kycMapper.findByCustomerId(customerId);
    }

    @Transactional
    public KycRecord verifyKyc(Long kycId, String status, String verifiedBy) {
        // Static SQL — extractable by JdbcTemplate analyzer
        jdbcTemplate.update(
            "UPDATE KYC_RECORDS SET VERIFICATION_STATUS = ?, VERIFIED_BY = ?, " +
            "VERIFIED_AT = CURRENT_TIMESTAMP WHERE KYC_ID = ?",
            status, verifiedBy, kycId);
        // Also update CUSTOMERS table — cross-service write
        jdbcTemplate.update(
            "UPDATE CUSTOMERS SET KYC_STATUS = ?, UPDATED_AT = CURRENT_TIMESTAMP " +
            "WHERE CUSTOMER_ID = (SELECT CUSTOMER_ID FROM KYC_RECORDS WHERE KYC_ID = ?)",
            status, kycId);
        return getKycRecord(kycId);
    }

    public Map<String, Object> getKycStatusByPan(String panNumber) {
        // Delegates to MyBatis mapper — cross-service: joins CUSTOMERS + PAYMENTS
        return kycMapper.findKycStatusByPan(panNumber);
    }

    public List<Map<String, Object>> getPendingVerifications(String riskCategory) {
        // Dynamic SQL — flagged
        StringBuilder sql = new StringBuilder(
            "SELECT K.KYC_ID, K.CUSTOMER_ID, K.PAN_NUMBER, K.FULL_NAME, " +
            "K.RISK_CATEGORY, K.SUBMITTED_AT " +
            "FROM KYC_RECORDS K WHERE K.VERIFICATION_STATUS = 'PENDING'");
        List<Object> params = new ArrayList<>();
        if (riskCategory != null) {
            sql.append(" AND K.RISK_CATEGORY = ?");
            params.add(riskCategory);
        }
        sql.append(" ORDER BY K.SUBMITTED_AT ASC");
        return jdbcTemplate.queryForList(sql.toString(), params.toArray());
    }

    @Transactional
    public KycRecord flagKyc(Long kycId, String reason) {
        jdbcTemplate.update(
            "UPDATE KYC_RECORDS SET VERIFICATION_STATUS = 'FLAGGED', VERIFIED_BY = 'SYSTEM' " +
            "WHERE KYC_ID = ?", kycId);
        return getKycRecord(kycId);
    }

    public List<Map<String, Object>> getExpiringKyc(int days) {
        // Static SQL — extractable
        return jdbcTemplate.queryForList(
            "SELECT K.KYC_ID, K.CUSTOMER_ID, K.PAN_NUMBER, K.FULL_NAME, " +
            "K.EXPIRY_DATE, C.EMAIL, C.MOBILE_NUMBER " +
            "FROM KYC_RECORDS K JOIN CUSTOMERS C ON K.CUSTOMER_ID = C.CUSTOMER_ID " +
            "WHERE K.EXPIRY_DATE BETWEEN CURRENT_DATE AND DATEADD('DAY', ?, CURRENT_DATE) " +
            "AND K.VERIFICATION_STATUS = 'VERIFIED' " +
            "ORDER BY K.EXPIRY_DATE ASC", days);
    }
}
