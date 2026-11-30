package com.legacybank.dao;

import com.legacybank.model.Customer;

import java.util.List;

public interface CustomerDAO {

    Customer save(Customer customer);

    Customer findById(Long customerId);

    List<Customer> findAll();

    Customer update(Customer customer);
}
