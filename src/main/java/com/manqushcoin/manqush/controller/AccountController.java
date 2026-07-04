package com.manqushcoin.manqush.controller;
import com.manqushcoin.manqush.dto.response.AccountResponse;

import com.manqushcoin.manqush.dto.request.AccountRequest;
import com.manqushcoin.manqush.entity.Account;
import com.manqushcoin.manqush.repository.AccountRepository;
import com.manqushcoin.manqush.repository.AuditLogRepository;
import com.manqushcoin.manqush.service.AccountService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService ;

    /**
     * ✅ Créer un nouveau compte pour un utilisateur
     */
   /* @PostMapping("/create")
    public AccountResponse createAccount(@RequestBody AccountRequest userId) {
        return accountService.createAccount(userId);
    }*/

    /**
     * ✅ Récupérer tous les comptes
     */
    @GetMapping("/all")
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    /**
     * ✅ Récupérer les comptes d’un utilisateur
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AccountResponse>> getAccountsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(accountService.getAccountsByUser(userId));
    }

    /**
     * ✅ Détails d’un compte
     */
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    /**
     * ✅ Supprimer un compte
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
}