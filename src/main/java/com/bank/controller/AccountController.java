
package com.bank.controller;

import com.bank.BankAccount;
import com.bank.BankService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin
public class AccountController {

    private final BankService bankService;

    public AccountController(BankService bankService) {
        this.bankService = bankService;
    }

    @PostMapping
    public BankAccount createAccount(@RequestParam String name) {
        return bankService.createAccount(name);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<?> getAccount(@PathVariable int accountNumber) {

        if (accountNumber <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please enter a valid account number."));
        }

        BankAccount account = bankService.getAccount(accountNumber);

        if (account == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Account not found. Please check your account number."));
        }

        return ResponseEntity.ok(account);
    }
}
