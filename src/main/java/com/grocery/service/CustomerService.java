package com.grocery.service;

import com.grocery.dto.CustomerRequest;
import com.grocery.dto.CustomerResponse;
import com.grocery.entity.Customer;
import com.grocery.exception.ResourceNotFoundException;
import com.grocery.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CustomerResponse getCustomerById(Long id) {
        return toResponse(findCustomer(id));
    }

    public CustomerResponse createCustomer(CustomerRequest request) {
        Customer customer = new Customer();
        updateEntity(customer, request);
        return toResponse(customerRepository.save(customer));
    }

    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = findCustomer(id);
        updateEntity(customer, request);
        return toResponse(customerRepository.save(customer));
    }

    public void deleteCustomer(Long id) {
        Customer customer = findCustomer(id);
        customerRepository.delete(customer);
    }

    public Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + id));
    }

    private void updateEntity(Customer customer, CustomerRequest request) {
        customer.setName(request.name());
        customer.setEmail(request.email());
        customer.setAddress(request.address());
        customer.setPhone(request.phone());
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getAddress(),
                customer.getPhone()
        );
    }
}
