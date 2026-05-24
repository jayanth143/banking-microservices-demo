package com.bank.customer.service;

import com.bank.customer.dto.CustomerRequest;
import com.bank.customer.entity.Customer;
import com.bank.customer.repository.CustomerMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomerService {

    @PersistenceContext
    private EntityManager em;

    private final CustomerMapper customerMapper;

    @Transactional
    public Customer registerCustomer(CustomerRequest req) {
        Customer c = new Customer();
        c.setFullName(req.getFullName());
        c.setPanNumber(req.getPanNumber().toUpperCase());
        c.setAadhaarNumber(req.getAadhaarNumber());
        c.setDateOfBirth(req.getDateOfBirth());
        c.setMobileNumber(req.getMobileNumber());
        c.setEmail(req.getEmail());
        c.setAddress(req.getAddress());
        c.setCity(req.getCity());
        c.setPincode(req.getPincode());
        c.setCustomerType(req.getCustomerType());
        c.setKycStatus("PENDING");
        c.setCreditScore(650);
        em.persist(c);
        return c;
    }

    public Customer getCustomer(Long customerId) {
        Customer c = em.find(Customer.class, customerId);
        if (c == null) throw new RuntimeException("Customer not found: " + customerId);
        return c;
    }

    public Customer getCustomerByPan(String panNumber) {
        Customer c = customerMapper.findByPanNumber(panNumber.toUpperCase());
        if (c == null) throw new RuntimeException("Customer not found with PAN: " + panNumber);
        return c;
    }

    @Transactional
    public Customer updateCustomer(Long customerId, CustomerRequest req) {
        Customer c = getCustomer(customerId);
        c.setFullName(req.getFullName());
        c.setMobileNumber(req.getMobileNumber());
        c.setEmail(req.getEmail());
        c.setAddress(req.getAddress());
        c.setCity(req.getCity());
        c.setPincode(req.getPincode());
        return c;
    }

    public Map<String, Object> getCreditScore(Long customerId) {
        Map<String, Object> summary = customerMapper.getCustomerCreditSummary(customerId);
        if (summary == null) throw new RuntimeException("Customer not found: " + customerId);
        return summary;
    }

    public List<Customer> searchCustomers(String city, String customerType, String kycStatus) {
        return customerMapper.searchCustomers(city, customerType, kycStatus);
    }

    @Transactional
    public Customer updateKycStatus(Long customerId, String kycStatus) {
        customerMapper.updateKycStatus(customerId, kycStatus);
        return getCustomer(customerId);
    }
}
