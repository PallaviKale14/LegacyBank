package com.legacybank.controller;

import com.legacybank.dto.CustomerDTO;
import com.legacybank.exception.CustomerNotFoundException;
import com.legacybank.exception.CustomerValidationException;
import com.legacybank.exception.PersistenceUnavailableException;
import com.legacybank.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @RequestMapping(method = RequestMethod.POST, consumes = "application/json", produces = "application/json")
    @ResponseBody
    public ResponseEntity<CustomerDTO> createCustomer(@RequestBody CustomerDTO customerDTO) {
        return new ResponseEntity<CustomerDTO>(
                customerService.createCustomer(customerDTO), HttpStatus.CREATED);
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.GET, produces = "application/json")
    @ResponseBody
    public CustomerDTO getCustomer(@PathVariable("id") Long customerId) {
        return customerService.getCustomerById(customerId);
    }

    @RequestMapping(method = RequestMethod.GET, produces = "application/json")
    @ResponseBody
    public List<CustomerDTO> getCustomers() {
        return customerService.getAllCustomers();
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.PUT,
            consumes = "application/json", produces = "application/json")
    @ResponseBody
    public CustomerDTO updateCustomer(@PathVariable("id") Long customerId,
                                      @RequestBody CustomerDTO customerDTO) {
        return customerService.updateCustomer(customerId, customerDTO);
    }

    @ExceptionHandler(CustomerValidationException.class)
    @ResponseBody
    public ResponseEntity<Map<String, String>> handleValidation(CustomerValidationException exception) {
        return errorResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    @ResponseBody
    public ResponseEntity<Map<String, String>> handleNotFound(CustomerNotFoundException exception) {
        return errorResponse(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(PersistenceUnavailableException.class)
    @ResponseBody
    public ResponseEntity<Map<String, String>> handlePersistenceUnavailable(
            PersistenceUnavailableException exception) {
        return errorResponse(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage());
    }

    private ResponseEntity<Map<String, String>> errorResponse(HttpStatus status, String message) {
        Map<String, String> error = new LinkedHashMap<String, String>();
        error.put("error", message);
        return new ResponseEntity<Map<String, String>>(error, status);
    }
}
