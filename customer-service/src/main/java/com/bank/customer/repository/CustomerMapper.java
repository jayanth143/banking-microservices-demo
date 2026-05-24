package com.bank.customer.repository;

import com.bank.customer.entity.Customer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface CustomerMapper {
    Customer findByPanNumber(@Param("panNumber") String panNumber);
    List<Customer> findByKycStatus(@Param("kycStatus") String kycStatus);
    List<Customer> findCustomersWithLoans(@Param("loanStatus") String loanStatus);
    List<Customer> findCustomersWithAccounts();
    List<Customer> searchCustomers(@Param("city") String city,
                                   @Param("customerType") String customerType,
                                   @Param("kycStatus") String kycStatus);
    Map<String, Object> getCustomerCreditSummary(@Param("customerId") Long customerId);
    int updateKycStatus(@Param("customerId") Long customerId, @Param("kycStatus") String kycStatus);
}
