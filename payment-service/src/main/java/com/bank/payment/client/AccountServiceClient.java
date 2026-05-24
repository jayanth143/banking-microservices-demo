package com.bank.payment.client;

import com.bank.payment.client.dto.AccountResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class AccountServiceClient {

    private final RestClient restClient;

    public AccountServiceClient(@Value("${services.account.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public AccountResponse getByAccountNumber(String accountNumber) {
        try {
            return restClient.get()
                .uri("/api/v1/accounts/number/{accountNumber}", accountNumber)
                .retrieve()
                .body(AccountResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException("Sender account not found: " + accountNumber);
        } catch (Exception e) {
            log.error("[payment-validation] account-service call failed for accountNumber={}: {}", accountNumber, e.getMessage());
            throw new IllegalStateException("Unable to validate account — account-service unavailable");
        }
    }
}
