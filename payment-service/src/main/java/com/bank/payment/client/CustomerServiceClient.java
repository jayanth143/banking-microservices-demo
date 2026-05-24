package com.bank.payment.client;

import com.bank.payment.client.dto.CustomerResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class CustomerServiceClient {

    private final RestClient restClient;

    public CustomerServiceClient(@Value("${services.customer.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public CustomerResponse getCustomer(Long customerId) {
        try {
            return restClient.get()
                .uri("/api/v1/customers/{id}", customerId)
                .retrieve()
                .body(CustomerResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException("Customer not found: " + customerId);
        } catch (Exception e) {
            log.error("[payment-validation] customer-service call failed for customerId={}: {}", customerId, e.getMessage());
            throw new IllegalStateException("Unable to validate customer — customer-service unavailable");
        }
    }
}
