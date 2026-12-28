package com.ecommerce.auditservice.controller;

import com.ecommerce.auditservice.entity.AuditLog;
import com.ecommerce.auditservice.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @GetMapping
    public ResponseEntity<Page<AuditLog>> getAllLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AuditLog> logs = auditLogRepository.findAll(PageRequest.of(page, size, Sort.by("timestamp").descending()));
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/user/{user}")
    public ResponseEntity<Page<AuditLog>> getLogsByUser(
            @PathVariable String user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(auditLogRepository.findByUser(user, PageRequest.of(page, size, Sort.by("timestamp").descending())));
    }
}
