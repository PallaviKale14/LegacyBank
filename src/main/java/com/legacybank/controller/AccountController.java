package com.legacybank.controller;

import com.legacybank.dto.AccountBalanceResponseDTO;
import com.legacybank.dto.AccountCreateDTO;
import com.legacybank.dto.AccountResponseDTO;
import com.legacybank.exception.AccountNotFoundException;
import com.legacybank.exception.AccountValidationException;
import com.legacybank.exception.CustomerNotFoundException;
import com.legacybank.exception.PersistenceUnavailableException;
import com.legacybank.service.AccountService;
import org.springframework.beans.TypeMismatchException;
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
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @RequestMapping(method = RequestMethod.POST,
            consumes = "application/json", produces = "application/json")
    @ResponseBody
    public ResponseEntity<AccountResponseDTO> createAccount(
            @RequestBody AccountCreateDTO accountCreateDTO) {
        return new ResponseEntity<AccountResponseDTO>(
                accountService.createAccount(accountCreateDTO), HttpStatus.CREATED);
    }

    @RequestMapping(value = "/customer/{customerId}", method = RequestMethod.GET,
            produces = "application/json")
    @ResponseBody
    public List<AccountResponseDTO> getAccountsByCustomerId(
            @PathVariable("customerId") Long customerId) {
        return accountService.getAccountsByCustomerId(customerId);
    }

    @RequestMapping(value = "/{accountId}/balance", method = RequestMethod.GET,
            produces = "application/json")
    @ResponseBody
    public AccountBalanceResponseDTO getBalanceByAccountId(
            @PathVariable("accountId") Long accountId) {
        AccountBalanceResponseDTO response = new AccountBalanceResponseDTO();
        response.setAccountId(accountId);
        response.setBalance(accountService.getBalanceByAccountId(accountId));
        return response;
    }

    @ExceptionHandler(AccountValidationException.class)
    @ResponseBody
    public ResponseEntity<Map<String, String>> handleValidation(
            AccountValidationException exception) {
        return errorResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(TypeMismatchException.class)
    @ResponseBody
    public ResponseEntity<Map<String, String>> handleInvalidId(TypeMismatchException exception) {
        return errorResponse(HttpStatus.BAD_REQUEST, "Account and customer IDs must be numeric.");
    }

    @ExceptionHandler(AccountNotFoundException.class)
    @ResponseBody
    public ResponseEntity<Map<String, String>> handleAccountNotFound(
            AccountNotFoundException exception) {
        return errorResponse(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    @ResponseBody
    public ResponseEntity<Map<String, String>> handleCustomerNotFound(
            CustomerNotFoundException exception) {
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
