package com.kashh.gatekeeper.management.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.kashh.gatekeeper.management.dto.requestDto.TenantOrganizationRequest;
import com.kashh.gatekeeper.management.dto.responceDto.OrganizationResponce;
import com.kashh.gatekeeper.management.dto.responceDto.TenantOrganizationResponce;
import com.kashh.gatekeeper.management.service.OrganizationService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/api/tenant/organization")
public class TenantOrganizationController {

	private final OrganizationService organizationService;

	public TenantOrganizationController(OrganizationService organizationService) {
		this.organizationService = organizationService;
	}
	/* operations */

	// 1. get organization

	@GetMapping
	public ResponseEntity<OrganizationResponce> getOwnOrganization() {
		return ResponseEntity.ok(organizationService.getOwnOrganization());
	}

	@PutMapping
	public ResponseEntity<TenantOrganizationResponce> updateOwnOrganization(
			@Valid @RequestBody TenantOrganizationRequest organizationRequest) {
			return ResponseEntity.ok(organizationService.updateOwnOrganization(organizationRequest));
	}

}
