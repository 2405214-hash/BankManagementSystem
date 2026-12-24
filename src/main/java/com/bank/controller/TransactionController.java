package com.bank.controller;

import com.bank.BankService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin
public class TransactionController {

    private final BankService bankService;

    public TransactionController(BankService bankService) {
        this.bankService = bankService;
    }

    @GetMapping("/{accountNumber}")
    public List<Map<String, Object>> getHistory(
            @PathVariable int accountNumber) {

        return bankService.getTransactionHistory(accountNumber);
    }

    @GetMapping("/loan-eligibility/{accountNumber}")
    public Map<String, Object> checkLoanEligibility(
            @PathVariable int accountNumber) {

        return bankService.checkLoanEligibility(accountNumber);
    }

    @PostMapping("/deposit")
    public String deposit(
            @RequestParam int accountNumber,
            @RequestParam long amount) {

        boolean success = bankService.deposit(accountNumber, amount);

        if (success) {
            return "Amount deposited successfully!";
        }

        return "Deposit failed. Please check account number and amount.";
    }

    @PostMapping("/withdraw")
    public String withdraw(
            @RequestParam int accountNumber,
            @RequestParam long amount) {

        boolean success = bankService.withdraw(accountNumber, amount);

        if (success) {
            return "Amount withdrawn successfully!";
        }

        return "Withdrawal failed. Insufficient balance or invalid details.";
    }
}