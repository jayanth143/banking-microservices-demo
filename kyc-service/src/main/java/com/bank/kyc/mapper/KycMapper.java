package com.bank.kyc.mapper;

import com.bank.kyc.entity.KycRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface KycMapper {

    List<KycRecord> findByCustomerId(@Param("customerId") Long customerId);

    Map<String, Object> findKycStatusByPan(@Param("panNumber") String panNumber);

    List<Map<String, Object>> findHighRiskPendingWithPayments();

    List<Map<String, Object>> findKycSummaryByRiskCategory();

    List<Map<String, Object>> findCustomersWithMultipleKyc();
}
