package com.manqushcoin.manqush.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.manqushcoin.manqush.entity.AuditLog;
import com.manqushcoin.manqush.entity.User;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByUserId(User userId);
    @Query("SELECT a FROM AuditLog a WHERE a.user.id = :userId")
    List<AuditLog> getLogsByUserId(@Param("userId") Long userId);
    List<AuditLog> findByAction(String action);
    List<AuditLog> findByComplianceStatus(String complianceStatus);
}