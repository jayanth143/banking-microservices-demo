package com.bank.loan.repository;

import com.bank.loan.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findByCustomerId(Long customerId);
    List<LoanApplication> findByPanNumber(String panNumber);
    List<LoanApplication> findByIfscCode(String ifscCode);
    List<LoanApplication> findByStatus(String status);
}
