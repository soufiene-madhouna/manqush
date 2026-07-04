package com.manqushcoin.manqush.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.manqushcoin.manqush.dto.request.AuditLogRequest;
import com.manqushcoin.manqush.entity.AuditLog;
import com.manqushcoin.manqush.entity.TypeAction;
import com.manqushcoin.manqush.entity.User;
import com.manqushcoin.manqush.mapper.AuditLogMapper;
import com.manqushcoin.manqush.repository.AuditLogRepository;
import com.manqushcoin.manqush.repository.UserRepository;
@Service
public class AuditLogService {
	private final AuditLogRepository auditLogRepository;
	private final UserRepository userRepository;
    private final AuditLogMapper auditLogMapper;

    public AuditLogService(AuditLogRepository auditLogRepository, UserRepository userRepository,AuditLogMapper auditLogMapper) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository=userRepository;
		this.auditLogMapper = auditLogMapper;
    }

    /**
     * Enregistre une nouvelle action d’audit.
     *
     * @param userId  ID de l’utilisateur ayant effectué l’action
     * @param action  Type d’action (enum TypeAction)
     * @param details Description ou contexte de l’action
     */
    public void logAction(AuditLogRequest request) {
        // Vérifier que l’utilisateur existe
        User user = this.userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable pour l’ID : " + request.getUserId()));
        AuditLog log = auditLogMapper.toEntity(request, user);


        this.auditLogRepository.save(log);
    }
    public void logAction(Long userId, TypeAction action, String details) {
        AuditLogRequest request = new AuditLogRequest();
        request.setUserId(userId);
        request.setAction(action);
        request.setDetails(details);
        logAction(request); // 👈 appelle ta méthode existante
    }
    /**
     * Récupère tous les logs.
     */
    public List<AuditLog> getAllLogs() {
        return this.auditLogRepository.findAll();
    }

    /**
     * Récupère tous les logs d’un utilisateur donné.
     */
    public List<AuditLog> getLogsByUser(User userId) {
        return this.auditLogRepository.findByUserId(userId);
    }
    public List<AuditLog> getLogsByUser(Long userId) {
        return this.auditLogRepository.getLogsByUserId(userId);
    }
    
    /**
     * Récupère tous les logs pour un type d’action donné.
     */
    public List<AuditLog> getLogsByAction(TypeAction action) {
        return this.auditLogRepository.findByAction(action.getDisplayName());
    }

}
