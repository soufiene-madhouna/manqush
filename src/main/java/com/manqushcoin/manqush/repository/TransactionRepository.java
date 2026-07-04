package com.manqushcoin.manqush.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manqushcoin.manqush.entity.Transaction;

import java.util.List;
import com.manqushcoin.manqush.entity.Account;
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * 🔹 Récupère toutes les transactions où ce compte est le compte source
     */
    List<Transaction> findByFromAccount(Account fromAccount);

    /**
     * 🔹 Récupère toutes les transactions où ce compte est le compte destination
     */
    List<Transaction> findByToAccount(Account toAccount);

    /**
     * 🔹 Récupère toutes les transactions liées à un compte (soit source, soit destination)
     */
    List<Transaction> findByFromAccountOrToAccount(Account fromAccount, Account toAccount);

}