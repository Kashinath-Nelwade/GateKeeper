package com.kashh.gatekeeper.management.service;


import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import com.kashh.gatekeeper.management.entity.Organization;
import com.kashh.gatekeeper.management.enums.OrganizationStatus;
import com.kashh.gatekeeper.management.exception.ApiException;
import com.kashh.gatekeeper.management.repository.OrganizationRepository;

@Component
public class TenantContext {

	private final OrganizationRepository organizationRepository;

	public TenantContext(OrganizationRepository organizationRepository) {
		this.organizationRepository = organizationRepository;
	}

	public Organization getOrganization() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (!(authentication instanceof JwtAuthenticationToken)) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Tenant identity is missing");
		}

		Long organizationId = ((JwtAuthenticationToken) authentication).getToken().getClaim("organizationId");

		if (organizationId == null) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Tenant identity is missing");

		}

		Organization organization = organizationRepository.findById(organizationId)
				.orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Organization does not exist"));
		
		if(organization.getStatus() != OrganizationStatus.ACTIVE) {
			throw new ApiException(HttpStatus.FORBIDDEN, "Organization is not active");
		}
		
		return organization ; 
	}
	
}
