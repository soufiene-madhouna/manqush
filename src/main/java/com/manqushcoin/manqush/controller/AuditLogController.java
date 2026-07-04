package com.manqushcoin.manqush.controller;

import com.manqushcoin.manqush.dto.request.AuditLogRequest;
import com.manqushcoin.manqush.entity.AuditLog;
import com.manqushcoin.manqush.service.AuditLogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @PostMapping("/create")
    public void createLog(@RequestBody AuditLogRequest request) {
        auditLogService.logAction(request);
    }
    @GetMapping("/user/{id}")
    public List<AuditLog> getLogsByUser(@PathVariable Long id) {
        return auditLogService.getLogsByUser(id);
    }
    @GetMapping
    public List<AuditLog> getAllLogs() {
        return auditLogService.getAllLogs();
    }
}