package com.ecommerce.auditservice.repository;

import com.ecommerce.auditservice.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByUser(String user, Pageable pageable);

    Page<AuditLog> findByEntityAndEntityId(String entity, String entityId, Pageable pageable);

    Page<AuditLog> findByService(String service, Pageable pageable);
}
