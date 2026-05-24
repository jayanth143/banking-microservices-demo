package com.bank.account.service;

import com.bank.account.dto.AccountRequest;
import com.bank.account.entity.Account;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final JdbcTemplate jdbcTemplate;

    @Transactional
    public Account openAccount(AccountRequest request) {
        // MAS requirement: account holder must be at least 18 years old
        if (request.getDateOfBirth() != null) {
            int age = Period.between(request.getDateOfBirth(), LocalDate.now()).getYears();
            if (age < 18)
                throw new IllegalArgumentException("Customer must be at least 18 years old to open an account (MAS requirement)");
        }
        // MAS AML: flag PEP accounts for enhanced due diligence (business rule)
        if (Boolean.TRUE.equals(request.getIsPoliticallyExposedPerson()))
            throw new IllegalStateException("PEP accounts require in-branch enhanced due diligence — cannot open online");

        String accountNumber = generateAccountNumber(request.getAccountType());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO ACCOUNTS (CUSTOMER_ID, ACCOUNT_NUMBER, ACCOUNT_TYPE, BALANCE, " +
                "CURRENCY, IFSC_CODE, STATUS, OPENED_AT) VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE', CURRENT_TIMESTAMP)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, request.getCustomerId());
            ps.setString(2, accountNumber);
            ps.setString(3, request.getAccountType());
            ps.setBigDecimal(4, request.getInitialDeposit() != null ? request.getInitialDeposit() : BigDecimal.ZERO);
            ps.setString(5, request.getCurrency());
            ps.setString(6, request.getBankBic());
            return ps;
        }, keyHolder);

        Number key = (Number) keyHolder.getKeys().get("ACCOUNT_ID");
        return getAccount(key.longValue());
    }

    public Account getAccount(Long accountId) {
        // Static SQL — extractable
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT * FROM ACCOUNTS WHERE ACCOUNT_ID = ?", accountId);
        if (rows.isEmpty()) throw new RuntimeException("Account not found: " + accountId);
        return mapRowToAccount(rows.get(0));
    }

    public Account getByAccountNumber(String accountNumber) {
        // Static SQL — extractable
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT * FROM ACCOUNTS WHERE ACCOUNT_NUMBER = ?", accountNumber);
        if (rows.isEmpty()) throw new RuntimeException("Account not found: " + accountNumber);
        return mapRowToAccount(rows.get(0));
    }

    public List<Account> getAccountsByCustomer(Long customerId) {
        // Static SQL — cross-service join with CUSTOMERS
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT A.*, C.FULL_NAME, C.KYC_STATUS FROM ACCOUNTS A " +
            "JOIN CUSTOMERS C ON A.CUSTOMER_ID = C.CUSTOMER_ID " +
            "WHERE A.CUSTOMER_ID = ? AND A.STATUS = 'ACTIVE' " +
            "ORDER BY A.OPENED_AT DESC", customerId);
        return rows.stream().map(this::mapRowToAccount).toList();
    }

    @Transactional
    public Account deposit(Long accountId, BigDecimal amount) {
        // Static SQL — extractable
        jdbcTemplate.update(
            "UPDATE ACCOUNTS SET BALANCE = BALANCE + ? WHERE ACCOUNT_ID = ? AND STATUS = 'ACTIVE'",
            amount, accountId);
        // Insert transaction record
        jdbcTemplate.update(
            "INSERT INTO ACCOUNT_TRANSACTIONS (ACCOUNT_ID, TRANSACTION_TYPE, AMOUNT, " +
            "BALANCE_AFTER, TRANSACTION_AT) " +
            "SELECT ACCOUNT_ID, 'CREDIT', ?, BALANCE, CURRENT_TIMESTAMP " +
            "FROM ACCOUNTS WHERE ACCOUNT_ID = ?",
            amount, accountId);
        return getAccount(accountId);
    }

    @Transactional
    public Account withdraw(Long accountId, BigDecimal amount) {
        // Static SQL — extractable
        int updated = jdbcTemplate.update(
            "UPDATE ACCOUNTS SET BALANCE = BALANCE - ? " +
            "WHERE ACCOUNT_ID = ? AND STATUS = 'ACTIVE' AND BALANCE >= ?",
            amount, accountId, amount);
        if (updated == 0) throw new RuntimeException("Insufficient balance or inactive account");
        jdbcTemplate.update(
            "INSERT INTO ACCOUNT_TRANSACTIONS (ACCOUNT_ID, TRANSACTION_TYPE, AMOUNT, " +
            "BALANCE_AFTER, TRANSACTION_AT) " +
            "SELECT ACCOUNT_ID, 'DEBIT', ?, BALANCE, CURRENT_TIMESTAMP " +
            "FROM ACCOUNTS WHERE ACCOUNT_ID = ?",
            amount, accountId);
        return getAccount(accountId);
    }

    public List<Map<String, Object>> getStatement(Long accountId, int days) {
        // Static SQL — extractable
        return jdbcTemplate.queryForList(
            "SELECT T.TRANSACTION_ID, T.TRANSACTION_TYPE, T.AMOUNT, T.BALANCE_AFTER, " +
            "T.TRANSACTION_AT, T.DESCRIPTION " +
            "FROM ACCOUNT_TRANSACTIONS T " +
            "WHERE T.ACCOUNT_ID = ? " +
            "AND T.TRANSACTION_AT >= DATEADD('DAY', -?, CURRENT_TIMESTAMP) " +
            "ORDER BY T.TRANSACTION_AT DESC", accountId, days);
    }

    public Map<String, Object> getBalanceSummaryByBic(String bankBic) {
        // Static SQL — aggregate balance by Singapore branch BIC
        List<Map<String, Object>> result = jdbcTemplate.queryForList(
            "SELECT A.IFSC_CODE AS BANK_BIC, COUNT(*) AS TOTAL_ACCOUNTS, " +
            "SUM(A.BALANCE) AS TOTAL_BALANCE, AVG(A.BALANCE) AS AVG_BALANCE, " +
            "COUNT(CASE WHEN A.ACCOUNT_TYPE = 'SAVINGS' THEN 1 END) AS SAVINGS_COUNT, " +
            "COUNT(CASE WHEN A.ACCOUNT_TYPE = 'CURRENT' THEN 1 END) AS CURRENT_COUNT, " +
            "COUNT(CASE WHEN A.ACCOUNT_TYPE = 'FIXED_DEPOSIT' THEN 1 END) AS FD_COUNT " +
            "FROM ACCOUNTS A WHERE A.IFSC_CODE = ? AND A.STATUS = 'ACTIVE' " +
            "GROUP BY A.IFSC_CODE", bankBic);
        return result.isEmpty() ? Map.of() : result.get(0);
    }

    public List<Map<String, Object>> searchAccounts(Long customerId, String accountType,
                                                     String status, String ifscCode) {
        // Dynamic SQL — flagged by analyzer
        StringBuilder sql = new StringBuilder(
            "SELECT A.*, C.FULL_NAME, C.KYC_STATUS FROM ACCOUNTS A " +
            "JOIN CUSTOMERS C ON A.CUSTOMER_ID = C.CUSTOMER_ID WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (customerId != null) {
            sql.append(" AND A.CUSTOMER_ID = ?");
            params.add(customerId);
        }
        if (accountType != null) {
            sql.append(" AND A.ACCOUNT_TYPE = ?");
            params.add(accountType);
        }
        if (status != null) {
            sql.append(" AND A.STATUS = ?");
            params.add(status);
        }
        if (ifscCode != null) {
            sql.append(" AND A.IFSC_CODE = ?");
            params.add(ifscCode);
        }
        return jdbcTemplate.queryForList(sql.toString(), params.toArray());
    }

    private Account mapRowToAccount(Map<String, Object> row) {
        Account a = new Account();
        a.setAccountId(((Number) row.get("ACCOUNT_ID")).longValue());
        a.setCustomerId(((Number) row.get("CUSTOMER_ID")).longValue());
        a.setAccountNumber((String) row.get("ACCOUNT_NUMBER"));
        a.setAccountType((String) row.get("ACCOUNT_TYPE"));
        a.setBalance((BigDecimal) row.get("BALANCE"));
        a.setCurrency((String) row.get("CURRENCY"));
        a.setIfscCode((String) row.get("IFSC_CODE"));
        a.setStatus((String) row.get("STATUS"));
        return a;
    }

    @Transactional
    public Account closeAccount(Long accountId) {
        // Business rule: account must have zero balance before closure
        Account account = getAccount(accountId);
        if (account.getBalance() != null && account.getBalance().compareTo(BigDecimal.ZERO) != 0)
            throw new IllegalStateException("Account cannot be closed — please withdraw remaining balance of "
                + account.getCurrency() + " " + account.getBalance() + " first");

        jdbcTemplate.update(
            "UPDATE ACCOUNTS SET STATUS = 'CLOSED', CLOSED_AT = CURRENT_TIMESTAMP " +
            "WHERE ACCOUNT_ID = ?", accountId);
        return getAccount(accountId);
    }

    private String generateAccountNumber(String accountType) {
        String prefix = switch (accountType) {
            case "SAVINGS"        -> "SB";
            case "CURRENT"        -> "CA";
            case "FIXED_DEPOSIT"  -> "FD";
            case "MULTIPLIER"     -> "MU";
            case "PAYNOW_LINKED"  -> "PN";
            default               -> "AC";
        };
        return prefix + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}
