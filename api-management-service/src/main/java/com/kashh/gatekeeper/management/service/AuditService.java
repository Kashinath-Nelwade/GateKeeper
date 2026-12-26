package com.kashh.gatekeeper.management.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.kashh.gatekeeper.management.entity.ControlPlaneAuditRecord;
import com.kashh.gatekeeper.management.entity.Organization;
import com.kashh.gatekeeper.management.repository.ControlPlaneAuditRecordRepository;

import jakarta.servlet.http.HttpServletRequest;
@Service
public class AuditService {
	private final ControlPlaneAuditRecordRepository auditRecordRepository;

	public AuditService(ControlPlaneAuditRecordRepository auditRecordRepository) {
		this.auditRecordRepository = auditRecordRepository;
	}

	public void record(Organization organization, String action, String resourceType, String resourceId, Long startedAt,
			String details) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		String actor = authentication == null ? "system" : authentication.getName();

		ControlPlaneAuditRecord record = new ControlPlaneAuditRecord();
		record.setOrganization(organization);
		record.setActor(actor);
		record.setAction(action);
		record.setResourceType(resourceType);
		record.setResourceId(resourceId);
		record.setCorrelationId(getCottelationId());
		record.setDurationMs((System.nanoTime() - startedAt) / 1000000);
		record.setResult("SUCCESS");
		record.setDetails(details);
		
		auditRecordRepository.save(record); 

	}

	private String getCottelationId() {
		if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes)) {
			return null;
		}

		HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
				.getRequest();
		return request.getHeader("X-Correlation-ID");
	}
}
