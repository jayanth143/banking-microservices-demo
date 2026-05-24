package com.bank.payment.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerResponse(
    Long customerId,
    String fullName,
    String kycStatus
) {}
