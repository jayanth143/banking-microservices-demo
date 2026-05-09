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
import java.time.LocalDateTime;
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
        // Static SQL — extractable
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
            ps.setString(6, request.getIfscCode());
            return ps;
        }, keyHolder);

        return getAccount(keyHolder.getKey().longValue());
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

    public Map<String, Object> getBalanceSummaryByIfsc(String ifscCode) {
        // Static SQL — aggregate cross-service
        List<Map<String, Object>> result = jdbcTemplate.queryForList(
            "SELECT A.IFSC_CODE, COUNT(*) AS TOTAL_ACCOUNTS, " +
            "SUM(A.BALANCE) AS TOTAL_BALANCE, AVG(A.BALANCE) AS AVG_BALANCE, " +
            "COUNT(CASE WHEN A.ACCOUNT_TYPE = 'SAVINGS' THEN 1 END) AS SAVINGS_COUNT, " +
            "COUNT(CASE WHEN A.ACCOUNT_TYPE = 'CURRENT' THEN 1 END) AS CURRENT_COUNT " +
            "FROM ACCOUNTS A WHERE A.IFSC_CODE = ? AND A.STATUS = 'ACTIVE' " +
            "GROUP BY A.IFSC_CODE", ifscCode);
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

    @Transactional
    public Account closeAccount(Long accountId) {
        jdbcTemplate.update(
            "UPDATE ACCOUNTS SET STATUS = 'CLOSED', CLOSED_AT = CURRENT_TIMESTAMP " +
            "WHERE ACCOUNT_ID = ?", accountId);
        return getAccount(accountId);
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

    private String generateAccountNumber(String accountType) {
        String prefix = switch (accountType) {
            case "SAVINGS" -> "SB";
            case "CURRENT" -> "CA";
            case "SALARY"  -> "SA";
            case "NRI"     -> "NR";
            case "FD"      -> "FD";
            default        -> "AC";
        };
        return prefix + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}
