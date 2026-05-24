package com.bank.payment.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AccountResponse(
    Long accountId,
    Long customerId,
    String accountNumber,
    String status,
    BigDecimal balance,
    String currency
) {}
