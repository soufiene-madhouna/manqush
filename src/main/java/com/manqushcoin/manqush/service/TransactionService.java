package com.manqushcoin.manqush.service;


import com.manqushcoin.manqush.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


import com.manqushcoin.manqush.dto.response.TransactionResponse;
import com.manqushcoin.manqush.entity.Transaction;
import com.manqushcoin.manqush.entity.TypeAction;
import com.manqushcoin.manqush.entity.TypeTransaction;
import com.manqushcoin.manqush.entity.User;
import com.manqushcoin.manqush.entity.Account;
import com.manqushcoin.manqush.entity.EtatTransaction;
import com.manqushcoin.manqush.repository.AccountRepository;
import com.manqushcoin.manqush.repository.TransactionRepository;
import com.manqushcoin.manqush.util.SecurityUtils;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import com.manqushcoin.manqush.mapper.TransactionMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final UserRepository userRepository;
	private final AuditLogService auditLogService;
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionMapper transactionMapper;
    private final SecurityUtils securityUtils ;



    // 🔹 Dépôt
    @Transactional
    public ResponseEntity<Map<String, String>> deposit(double amount) {
        Map<String, String> response = new HashMap<>();

        Account account = accountRepository.findById(this.securityUtils.getCurrentUserId())
                .orElseThrow(() -> new RuntimeException("Compte introuvable"));

        account.setBalance(account.getBalance() + amount);

        Transaction tx = new Transaction();
        tx.setType(TypeTransaction.TypeDepot);
        tx.setAmount(amount);
        tx.setToAccount(account);
        tx.setCreatedAt(new java.util.Date());
        tx.setStatus(EtatTransaction.SUCCESS);
        tx.setTransactionHash(java.util.UUID.randomUUID().toString());

        transactionRepository.save(tx);
        accountRepository.save(account);

        // ✅ AuditLog
        auditLogService.logAction(
            this.securityUtils.getCurrentUserId(),
            TypeAction.DEPOSIT,
            "Dépôt de " + amount + "€ sur le compte #" + account.getId()
        );

        response.put("message", "✅ Dépôt de " + amount + " effectué avec succès !");
        return ResponseEntity.ok(response);
    }

    // 🔹 Retrait
    @Transactional
    public ResponseEntity<Map<String, String>> withdraw(double amount) {
        Map<String, String> response = new HashMap<>();

        Account account = accountRepository.findById(this.securityUtils.getCurrentUserId())
                .orElseThrow(() -> new RuntimeException("Compte introuvable"));

        if (account.getBalance() < amount) {
            // ✅ AuditLog échec
            auditLogService.logAction(
                this.securityUtils.getCurrentUserId(),
                TypeAction.WITHDRAW,
                "⚠️ Tentative retrait " + amount + "€ — Solde insuffisant"
            );
            response.put("message", "⚠️ Solde insuffisant sur le compte source !");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        account.setBalance(account.getBalance() - amount);

        Transaction tx = new Transaction();
        tx.setType(TypeTransaction.TypeRetrait);
        tx.setAmount(amount);
        tx.setFromAccount(account);
        tx.setCreatedAt(new java.util.Date());
        tx.setStatus(EtatTransaction.SUCCESS);
        tx.setTransactionHash(java.util.UUID.randomUUID().toString());

        transactionRepository.save(tx);
        accountRepository.save(account);

        // ✅ AuditLog succès
        auditLogService.logAction(
            this.securityUtils.getCurrentUserId(),
            TypeAction.WITHDRAW,
            "Retrait de " + amount + "€ depuis le compte #" + account.getId()
        );

        response.put("message", "✅ Retrait de " + amount + " effectué avec succès !");
        return ResponseEntity.ok(response);
    }

    // 🔹 Transfert
    @Transactional
    public ResponseEntity<Map<String, String>> transfer(Long toAccountId, double amount) {
        Map<String, String> response = new HashMap<>();

        Account from = accountRepository.findById(this.securityUtils.getCurrentUserId())
                .orElseThrow(() -> new RuntimeException("Compte source introuvable"));
        Account to = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new RuntimeException("Compte destination introuvable"));

        if (from.getBalance() < amount) {
            // ✅ AuditLog échec
            auditLogService.logAction(
                this.securityUtils.getCurrentUserId(),
                TypeAction.CREATE_TRANSACTION,
                "⚠️ Tentative transfert " + amount + "€ vers #" + toAccountId + " — Solde insuffisant"
            );
            response.put("message", "⚠️ Solde insuffisant sur le compte source !");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

        Transaction tx = new Transaction();
        tx.setType(TypeTransaction.TypeTranfer);
        tx.setAmount(amount);
        tx.setFromAccount(from);
        tx.setToAccount(to);
        tx.setCreatedAt(new java.util.Date());
        tx.setStatus(EtatTransaction.SUCCESS);
        tx.setTransactionHash(java.util.UUID.randomUUID().toString());

        transactionRepository.save(tx);
        accountRepository.save(from);
        accountRepository.save(to);

        // ✅ AuditLog succès
        auditLogService.logAction(
            SecurityUtils.getCurrentUserId(),
            TypeAction.CREATE_TRANSACTION,
            "Transfert de " + amount + "€ vers compte #" + toAccountId
        );

        response.put("message", "✅ Transfert de " + amount + " effectué avec succès !");
        return ResponseEntity.ok(response);
    }
    public List<TransactionResponse> getAll() {
        return this.transactionMapper.toResponseList(transactionRepository.findAll());
    }
}