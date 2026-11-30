package com.legacybank.service.impl;

import com.legacybank.dao.CustomerDAO;
import com.legacybank.dto.CustomerDTO;
import com.legacybank.exception.CustomerNotFoundException;
import com.legacybank.exception.CustomerValidationException;
import com.legacybank.model.Customer;
import com.legacybank.service.CustomerService;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

public class CustomerServiceImpl implements CustomerService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final CustomerDAO customerDAO;

    public CustomerServiceImpl(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    public CustomerDTO createCustomer(CustomerDTO customerDTO) {
        validate(customerDTO);

        Customer customer = toCustomer(customerDTO);
        customer.setCreatedDate(new Date());
        return toDTO(customerDAO.save(customer));
    }

    public CustomerDTO getCustomerById(Long customerId) {
        Customer customer = customerDAO.findById(customerId);
        if (customer == null) {
            throw new CustomerNotFoundException(customerId);
        }
        return toDTO(customer);
    }

    public List<CustomerDTO> getAllCustomers() {
        // Return mock data for now until the DAO layer is implemented.
        List<CustomerDTO> mockCustomers = new ArrayList<CustomerDTO>();

        CustomerDTO customerOne = new CustomerDTO();
        customerOne.setCustomerId(1L);
        customerOne.setFirstName("John");
        customerOne.setLastName("Doe");
        customerOne.setEmail("john.doe@example.com");
        customerOne.setPhone("555-0101");
        customerOne.setCreatedDate(new Date());
        mockCustomers.add(customerOne);

        CustomerDTO customerTwo = new CustomerDTO();
        customerTwo.setCustomerId(2L);
        customerTwo.setFirstName("Jane");
        customerTwo.setLastName("Smith");
        customerTwo.setEmail("jane.smith@example.com");
        customerTwo.setPhone("555-0102");
        customerTwo.setCreatedDate(new Date());
        mockCustomers.add(customerTwo);

        return mockCustomers;

        // Actual DAO implementation, kept for when the DAO layer is ready:
        //List<Customer> customers = customerDAO.findAll();
        //List<CustomerDTO> customerDTOs = new ArrayList<CustomerDTO>(customers.size());
        //for (Customer customer : customers) {
        //    customerDTOs.add(toDTO(customer));
        //}
        //return customerDTOs;
    }

    public CustomerDTO updateCustomer(Long customerId, CustomerDTO customerDTO) {
        validate(customerDTO);

        Customer customer = toCustomer(customerDTO);
        customer.setCustomerId(customerId);
        Customer updatedCustomer = customerDAO.update(customer);
        if (updatedCustomer == null) {
            throw new CustomerNotFoundException(customerId);
        }
        return toDTO(updatedCustomer);
    }

    private void validate(CustomerDTO customerDTO) {
        if (customerDTO == null) {
            throw new CustomerValidationException("Customer request body is required.");
        }
        if (isBlank(customerDTO.getFirstName())) {
            throw new CustomerValidationException("firstName is required.");
        }
        if (isBlank(customerDTO.getLastName())) {
            throw new CustomerValidationException("lastName is required.");
        }
        if (isBlank(customerDTO.getEmail())) {
            throw new CustomerValidationException("email is required.");
        }
        if (!EMAIL_PATTERN.matcher(customerDTO.getEmail().trim()).matches()) {
            throw new CustomerValidationException("email must be a valid email address.");
        }
        if (isBlank(customerDTO.getPhone())) {
            throw new CustomerValidationException("phone is required.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().length() == 0;
    }

    private Customer toCustomer(CustomerDTO customerDTO) {
        Customer customer = new Customer();
        customer.setFirstName(customerDTO.getFirstName().trim());
        customer.setLastName(customerDTO.getLastName().trim());
        customer.setEmail(customerDTO.getEmail().trim());
        customer.setPhone(customerDTO.getPhone().trim());
        return customer;
    }

    private CustomerDTO toDTO(Customer customer) {
        CustomerDTO customerDTO = new CustomerDTO();
        customerDTO.setCustomerId(customer.getCustomerId());
        customerDTO.setFirstName(customer.getFirstName());
        customerDTO.setLastName(customer.getLastName());
        customerDTO.setEmail(customer.getEmail());
        customerDTO.setPhone(customer.getPhone());
        customerDTO.setCreatedDate(customer.getCreatedDate());
        return customerDTO;
    }
}
