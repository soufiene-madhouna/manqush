package com.manqushcoin.manqush.controller;
import com.manqushcoin.manqush.dto.response.TransactionResponse;
import com.manqushcoin.manqush.entity.Transaction;
import com.manqushcoin.manqush.service.TransactionService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@CrossOrigin
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService ;

    @PostMapping("/deposit")
    public ResponseEntity<Map<String, String>> deposit(@RequestParam double amount) {
        return this.transactionService.deposit(amount);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Map<String, String>> withdraw( @RequestParam double amount) {
        return this.transactionService.withdraw( amount);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Map<String, String>> transfer(
            @RequestParam Long toAccountId,
            @RequestParam double amount
    ) {
        return this.transactionService.transfer(toAccountId, amount);
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getAll() {
        return ResponseEntity.ok(this.transactionService.getAll());
    }
}