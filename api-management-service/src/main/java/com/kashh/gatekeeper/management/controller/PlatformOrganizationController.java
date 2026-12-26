 package com.kashh.gatekeeper.management.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kashh.gatekeeper.management.dto.requestDto.OrganizationRequest;
import com.kashh.gatekeeper.management.dto.requestDto.OrganizationStatusRequest;
import com.kashh.gatekeeper.management.dto.requestDto.TenantAdminRequest;
import com.kashh.gatekeeper.management.dto.responceDto.OrganizationResponce;
import com.kashh.gatekeeper.management.dto.responceDto.TenantAdminResponce;
import com.kashh.gatekeeper.management.service.OrganizationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/platform/organizations")
public class PlatformOrganizationController {

	private final OrganizationService organizationService;

	public PlatformOrganizationController(OrganizationService organizationService) {
		this.organizationService = organizationService;
	}

	// 1. create
	@PostMapping
	public ResponseEntity<OrganizationResponce> createOrganization(@Valid @RequestBody OrganizationRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.create(request));
	}

	// 2. get all

	@GetMapping
	public ResponseEntity<List<OrganizationResponce>> findAll() {
		return ResponseEntity.ok(organizationService.findAll());
	}

	// 3. get one
	@GetMapping("/{id}")
	public ResponseEntity<OrganizationResponce> findById(@PathVariable Long id) {
		return ResponseEntity.ok(organizationService.findById(id));
	}
	// 4.update

	@PutMapping("/{id}")
	public ResponseEntity<OrganizationResponce> update(@PathVariable Long id,
			@Valid @RequestBody OrganizationRequest request) {
		return ResponseEntity.ok(organizationService.update(id, request));
	}

	// 5.patch

	@PatchMapping("/{id}/status")
	public ResponseEntity<OrganizationResponce> changeStatus(@PathVariable Long id,
			@Valid @RequestBody OrganizationStatusRequest statusRequest) {
		return ResponseEntity.ok(organizationService.changeStatus(id, statusRequest));
	}

	// 6.soft(delete)

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		organizationService.delete(id);
		return ResponseEntity.noContent().build();
	}

	// CRUD -> Tenant Admin

	// create Tenant
	@PostMapping("/{organizationId}/tenant-admin")
	public ResponseEntity<TenantAdminResponce> create(@PathVariable Long organizationId,
			@Valid @RequestBody TenantAdminRequest tenantAdminRequest) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(organizationService.createTenantAdmin(organizationId, tenantAdminRequest));
	}

	// get Tenant Admin
	@GetMapping("/{organizationId}/tenant-admin")
	public ResponseEntity<TenantAdminResponce> getTenantAdmin(@PathVariable Long organizationId) {
		return ResponseEntity.ok(organizationService.getTenantAdmin(organizationId));
	}

	@PutMapping("/{organizationId}/tenant-admin")
	public ResponseEntity<TenantAdminResponce> updateTenantAdmin(@PathVariable Long organizationId ,
																@Valid @RequestBody TenantAdminRequest request){
		return ResponseEntity.ok(organizationService.updateTenantAdmin(organizationId,request));
		
	}
	
	@DeleteMapping("/{organizationId}/tenant-admin")
	public ResponseEntity<Void> deleteTenantAdmin(@PathVariable Long organizationId){
		organizationService.deleteTenantAdmin(organizationId);
		return ResponseEntity.noContent().build();
	}

}
