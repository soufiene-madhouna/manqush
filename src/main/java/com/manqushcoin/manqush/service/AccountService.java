package com.manqushcoin.manqush.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.manqushcoin.manqush.dto.response.AccountResponse;
import com.manqushcoin.manqush.entity.Account;
import com.manqushcoin.manqush.mapper.AccountMapper;
import com.manqushcoin.manqush.repository.AccountRepository;
import com.manqushcoin.manqush.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AccountMapper accountMapper;

    /**
     * ✅ Créer un nouveau compte pour un utilisateur
     */
   /* @Transactional
    public AccountResponse createAccount(AccountRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l'id: " + request.getUserId()));

        Account account = new Account();
        account.setUser(user);
        account.setBalance(request.getBalance());
        account.setNumber("ACC-" + java.util.UUID.randomUUID().toString().substring(0, 8));
        account.setCreatedAt(new java.util.Date());

        Account saved = accountRepository.save(account);
        return accountMapper.toResponse(saved);
    }*/
    /**
     * ✅ Récupérer tous les comptes
     */
    public List<AccountResponse> getAllAccounts() {
        return accountMapper.toResponseList(accountRepository.findAll());
    }

    /**
     * ✅ Récupérer les comptes d’un utilisateur
     */
    public List<AccountResponse> getAccountsByUser(Long userId) {
        List<Account> accounts = accountRepository.findListByUserId(userId);
        return accountMapper.toResponseList(accounts);
    }

    /**
     * ✅ Détails d’un compte
     */
    public AccountResponse getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte introuvable"));
        return accountMapper.toResponse(account);
    }

    /**
     * ✅ Supprimer un compte
     */
    @Transactional
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte introuvable"));
        accountRepository.delete(account);
    }
}