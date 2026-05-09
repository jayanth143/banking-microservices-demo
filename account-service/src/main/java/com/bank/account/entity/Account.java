package com.bank.account.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Account {

    private Long accountId;
    private Long customerId;
    private String accountNumber;
    private String accountType;
    private BigDecimal balance;
    private String currency;
    private String ifscCode;
    private String branchCode;
    private String status;
    private LocalDateTime openedAt;
    private LocalDateTime closedAt;

    public Long getAccountId()                     { return accountId; }
    public void setAccountId(Long accountId)       { this.accountId = accountId; }
    public Long getCustomerId()                    { return customerId; }
    public void setCustomerId(Long customerId)     { this.customerId = customerId; }
    public String getAccountNumber()               { return accountNumber; }
    public void setAccountNumber(String n)         { this.accountNumber = n; }
    public String getAccountType()                 { return accountType; }
    public void setAccountType(String t)           { this.accountType = t; }
    public BigDecimal getBalance()                 { return balance; }
    public void setBalance(BigDecimal balance)     { this.balance = balance; }
    public String getCurrency()                    { return currency; }
    public void setCurrency(String currency)       { this.currency = currency; }
    public String getIfscCode()                    { return ifscCode; }
    public void setIfscCode(String ifscCode)       { this.ifscCode = ifscCode; }
    public String getBranchCode()                  { return branchCode; }
    public void setBranchCode(String branchCode)   { this.branchCode = branchCode; }
    public String getStatus()                      { return status; }
    public void setStatus(String status)           { this.status = status; }
    public LocalDateTime getOpenedAt()             { return openedAt; }
    public void setOpenedAt(LocalDateTime t)       { this.openedAt = t; }
    public LocalDateTime getClosedAt()             { return closedAt; }
    public void setClosedAt(LocalDateTime t)       { this.closedAt = t; }
}
