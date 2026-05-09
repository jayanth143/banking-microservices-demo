package com.bank.loan.service;

import com.bank.loan.dto.LoanApplicationRequest;
import com.bank.loan.entity.LoanApplication;
import com.bank.loan.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final JdbcTemplate   jdbcTemplate;

    public LoanApplication applyLoan(LoanApplicationRequest req) {
        LoanApplication loan = new LoanApplication();
        loan.setCustomerId(req.getCustomerId());
        loan.setPanNumber(req.getPanNumber());
        loan.setIfscCode(req.getIfscCode());
        loan.setLoanAmount(req.getLoanAmount());
        loan.setLoanType(req.getLoanType());
        loan.setTenureMonths(req.getTenureMonths());
        loan.setAccountNumber(req.getAccountNumber());
        loan.setStatus("PENDING");
        loan.setAppliedDate(LocalDate.now());
        return loanRepository.save(loan);
    }

    public LoanApplication getLoan(Long loanId) {
        return loanRepository.findById(loanId).orElseThrow();
    }

    public List<LoanApplication> getLoansByCustomer(Long customerId) {
        return loanRepository.findByCustomerId(customerId);
    }

    public LoanApplication approveLoan(Long loanId, String remarks) {
        LoanApplication loan = getLoan(loanId);
        loan.setStatus("APPROVED");
        return loanRepository.save(loan);
    }

    public LoanApplication rejectLoan(Long loanId, String reason) {
        LoanApplication loan = getLoan(loanId);
        loan.setStatus("REJECTED");
        return loanRepository.save(loan);
    }

    public void cancelLoan(Long loanId) {
        loanRepository.deleteById(loanId);
    }

    public List<LoanApplication> getLoansByPan(String panNumber) {
        return loanRepository.findByPanNumber(panNumber);
    }

    public List<LoanApplication> getLoansByIfsc(String ifscCode) {
        return loanRepository.findByIfscCode(ifscCode);
    }

    // Static SQL — extractable by JdbcTemplateAnalyzer
    public List<Map<String, Object>> getLoanSummaryByStatus() {
        return jdbcTemplate.queryForList(
            "SELECT STATUS, COUNT(*) AS TOTAL, SUM(LOAN_AMOUNT) AS TOTAL_AMOUNT " +
            "FROM LOAN_APPLICATIONS GROUP BY STATUS");
    }

    public List<Map<String, Object>> getOverdueLoans() {
        return jdbcTemplate.queryForList(
            "SELECT L.LOAN_ID, L.CUSTOMER_ID, L.LOAN_AMOUNT, L.PAN_NUMBER, " +
            "C.FULL_NAME, C.EMAIL FROM LOAN_APPLICATIONS L " +
            "JOIN CUSTOMERS C ON L.CUSTOMER_ID = C.CUSTOMER_ID " +
            "WHERE L.STATUS = 'OVERDUE'");
    }

    // Dynamic SQL — flagged by JdbcTemplateAnalyzer as DYNAMIC
    public List<Map<String, Object>> searchLoans(String status, String loanType) {
        String sql = "SELECT * FROM LOAN_APPLICATIONS WHERE 1=1";
        if (status != null)   sql += " AND STATUS = '" + status + "'";
        if (loanType != null) sql += " AND LOAN_TYPE = '" + loanType + "'";
        return jdbcTemplate.queryForList(sql);
    }
}
