package com.manqushcoin.manqush.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.manqushcoin.manqush.entity.Account;

import java.util.Optional;
import java.util.List;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

//Optional<Account> findByUserId(Long userId);
    /**
     * Trouve un compte par l'ID de l'utilisateur
     * Utilisation d'une requête JPQL explicite pour éviter les ambiguïtés
     */
    @Query("SELECT a FROM Account a WHERE a.user.id = :userId")
    Optional<Account> findByUserId(@Param("userId") Long userId);
    List<Account> findListByUserId(@Param("userId") Long userId);
    List<Account> findByBalanceGreaterThan(double amount);
    
}