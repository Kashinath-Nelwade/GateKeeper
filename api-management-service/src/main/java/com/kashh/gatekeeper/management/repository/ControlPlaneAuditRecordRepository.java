package com.kashh.gatekeeper.management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kashh.gatekeeper.management.entity.ControlPlaneAuditRecord;

public interface ControlPlaneAuditRecordRepository extends JpaRepository<ControlPlaneAuditRecord,Long> {
	   List<ControlPlaneAuditRecord> findAllByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
}
