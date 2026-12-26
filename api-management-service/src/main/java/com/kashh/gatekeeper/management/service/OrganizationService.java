package com.kashh.gatekeeper.management.service;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.kashh.gatekeeper.management.dto.requestDto.OrganizationRequest;
import com.kashh.gatekeeper.management.dto.requestDto.OrganizationStatusRequest;
import com.kashh.gatekeeper.management.dto.requestDto.TenantAdminRequest;
import com.kashh.gatekeeper.management.dto.requestDto.TenantOrganizationRequest;
import com.kashh.gatekeeper.management.dto.responceDto.OrganizationResponce;
import com.kashh.gatekeeper.management.dto.responceDto.TenantAdminResponce;
import com.kashh.gatekeeper.management.dto.responceDto.TenantOrganizationResponce;
import com.kashh.gatekeeper.management.entity.ManagementUser;
import com.kashh.gatekeeper.management.entity.Organization;
import com.kashh.gatekeeper.management.entity.Role;
import com.kashh.gatekeeper.management.enums.OrganizationStatus;
import com.kashh.gatekeeper.management.event.GatewayConfigurationEventService;
import com.kashh.gatekeeper.management.exception.ApiException;
import com.kashh.gatekeeper.management.repository.ManagementUserRepository;
import com.kashh.gatekeeper.management.repository.OrganizationRepository;
import com.kashh.gatekeeper.management.repository.RoleRepository;

import jakarta.validation.Valid;

@Service
public class OrganizationService {

	private final OrganizationRepository organizationRepository;
	private final ManagementUserRepository managementUserRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	private final TenantContext tenantContext;
	private final AuditService auditService;
	private final GatewayConfigurationEventService configurationEventService ; 

	public OrganizationService(OrganizationRepository organizationRepository,
			ManagementUserRepository managementUserRepository, RoleRepository roleRepository,
			PasswordEncoder passwordEncoder, TenantContext tenantContext, AuditService auditService,
			GatewayConfigurationEventService configurationEventService) {
		this.organizationRepository = organizationRepository;
		this.managementUserRepository = managementUserRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
		this.tenantContext = tenantContext;
		this.auditService = auditService;
		this.configurationEventService = configurationEventService ; 
	}

	@Transactional
	public OrganizationResponce create(@Valid OrganizationRequest request) {
		long startedAt = System.nanoTime();

		checkUnique(request.getName(), request.getSlug(), null);

		Organization organization = new Organization();
		organization.setName(request.getName());
		organization.setSlug(request.getSlug());
		organization.setStatus(OrganizationStatus.PENDING);
		organization.setCreatedAt(LocalDateTime.now());
		organization.setUpdatedAt(LocalDateTime.now());
		// record( organization , action , resourceType , resourceId in the form of
		// string , startedAt , details).
		organizationRepository.save(organization);
		
		auditService.record(organization, "CREATE_ORGANIZTION", "ORGANIZATION", organization.getId().toString(),
				startedAt, "Organization crated in PENDING status");

		return OrganizationResponce.from(organization);

	}

	// find all
	@Transactional(readOnly = true)
	public List<OrganizationResponce> findAll() {

		List<OrganizationResponce> responce = new ArrayList<OrganizationResponce>();

		for (Organization organization : organizationRepository.findAllByStatusNot(OrganizationStatus.DELETED)) {
			responce.add(OrganizationResponce.from(organization));
		}
		return responce;
	}

	@Transactional(readOnly = true)
	public OrganizationResponce findById(Long id) {
		return OrganizationResponce.from(getOrganization(id));
	}

	// update the oranization
	@Transactional
	public OrganizationResponce update(Long id, OrganizationRequest request) {
		long startedAt = System.nanoTime();
		Organization organization = getOrganization(id);
		checkUnique(request.getName(), request.getSlug(), id);
		organization.setName(request.getName());
		organization.setSlug(request.getSlug());
		organization.setUpdatedAt(LocalDateTime.now());

		auditService.record(organization, "UPDATE_ORGANIZTION", "ORGANIZATION", id.toString(), startedAt,
				"organization name and slug updated");
		
		configurationEventService.publish("ORGANIZATION_UPDATED",organization.getId(), null, null);
		return OrganizationResponce.from(organization);
	}

	// change Status
	@Transactional
	public OrganizationResponce changeStatus(Long id, OrganizationStatusRequest request) {
		long startedAt = System.nanoTime();

		Organization organization = getOrganization(id);

		if (request.getStatus() == OrganizationStatus.DELETED) {
			throw new ApiException(HttpStatus.BAD_REQUEST, " use delete to softDelete an organization...!");
		}

		organization.setStatus(request.getStatus());
		organization.setUpdatedAt(LocalDateTime.now());

		auditService.record(organization, "CHANGE_ORGANIZATION_STATUS", "ORGANIZATION", id.toString(), startedAt,
				"Status changed to " + request.getStatus());
		
		configurationEventService.publish("ORGANIZATION_"+request.getStatus(), organization.getId(), null, null);

		return OrganizationResponce.from(organization);
	}

	@Transactional
	public OrganizationResponce delete(Long id) {
		long startedAt = System.nanoTime();

		Organization organization = getOrganization(id);
		organization.setStatus(OrganizationStatus.DELETED);
		organization.setUpdatedAt(LocalDateTime.now());
		organization.setDeletedAt(LocalDateTime.now());
		auditService.record(organization, "DELETE_ORGANIZATION", "ORGANIZATION", id.toString(), startedAt,
				"Organization soft-deleted");
		
		configurationEventService.publish("ORGANIZATION_DELETED", organization.getId(), null, null);
		return OrganizationResponce.from(organization);

	}

	private void checkUnique(String name, String slug, Long currentId) {
		if (organizationRepository.existsByNameIgnoreCase(name)) {
			Organization current = currentId == null ? null : organizationRepository.findById(currentId).orElse(null);

			if (current == null || !current.getName().equalsIgnoreCase(name)) {
				throw new ApiException(HttpStatus.CONFLICT, "Organization name already Exists ..!");
			}
		}

		if (organizationRepository.existsBySlugIgnoreCase(slug)) {
			Organization current = currentId == null ? null : organizationRepository.findById(currentId).orElse(null);
			if (current == null || !current.getName().equalsIgnoreCase(slug)) {
				throw new ApiException(HttpStatus.CONFLICT, "Organization Slug already Exists...!");
			}
		}
	}

	private Organization getOrganization(Long id) {
		return organizationRepository.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "organization not found"));

	}

	// Tenant Admin CRUD Operations

	public TenantAdminResponce createTenantAdmin(Long organizationId, @Valid TenantAdminRequest tenantAdminRequest) {
		long startedAt = System.nanoTime();

		Organization organization = getOrganization(organizationId);

		if (managementUserRepository.findByOrganizationId(organizationId).isPresent()) {
			throw new ApiException(HttpStatus.CONFLICT, "this organization already have a tenant administretor");
		}

		if (managementUserRepository.existsByUsername(tenantAdminRequest.getUsername())) {
			throw new ApiException(HttpStatus.CONFLICT, "Username already exists..!!");
		}

		Role role = roleRepository.findByName("TENANT_ADMIN")
				.orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "TENANT_ADMIN role is missing"));

		ManagementUser user = new ManagementUser();
		user.setOrganization(organization);
		user.setRole(role);
		user.setUsername(tenantAdminRequest.getUsername());
		user.setPasswordHash(passwordEncoder.encode(tenantAdminRequest.getPassword()));
		user.setEnabled(tenantAdminRequest.isEnabled());
		user.setCreatedAt(LocalDateTime.now());
		user.setUpdatedAt(LocalDateTime.now());
		managementUserRepository.save(user);
		auditService.record(organization, "CREATE_TENANT_ADMIN", "MANAGEMENT_USER", user.getId().toString(), startedAt,
				"Tenant Administrator crated");
		return TenantAdminResponce.from(user);

	}

	public TenantAdminResponce getTenantAdmin(Long organizationId) {
		ManagementUser user = getAdminTenantEntity(organizationId);
		return TenantAdminResponce.from(user);

	}

	@Transactional
	public TenantAdminResponce updateTenantAdmin(Long organizationId, @Valid TenantAdminRequest request) {
		long startedAt = System.nanoTime();

		ManagementUser user = getAdminTenantEntity(organizationId);

		if (!user.getUsername().equals(request.getUsername())) {
			throw new ApiException(HttpStatus.CONFLICT, "Username already present");
		}

		user.setUsername(request.getUsername());
		user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
		user.setEnabled(request.isEnabled());
		user.setUpdatedAt(LocalDateTime.now());
		auditService.record(user.getOrganization(), "UPDATE_TENANT_ADMIN", "MANAGEMENT_USER", user.getId().toString(),
				startedAt, "Tenant Adminisstrator updated");
		return TenantAdminResponce.from(user);
	}

	public void deleteTenantAdmin(Long organizationId) {
		long startedAt = System.nanoTime();

		ManagementUser managementUser = getAdminTenantEntity(organizationId);

		auditService.record(null, "DELETE_TENANT_ADMIN", "MANAGEMENT_USER", managementUser.getId().toString(),
				startedAt, "Tenant Administrator deleted");
		managementUserRepository.delete(managementUser);

	}

	private ManagementUser getAdminTenantEntity(Long organiztionId) {
		return managementUserRepository.findByOrganizationId(organiztionId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant Administrator not found..!"));
	}

	// methods for Tenant Admin

	@Transactional(readOnly = true)
	public OrganizationResponce getOwnOrganization() {
		return OrganizationResponce.from(tenantContext.getOrganization());
	}

	public TenantOrganizationResponce updateOwnOrganization(TenantOrganizationRequest request) {
		long startedAt = System.nanoTime();

		Organization organization = tenantContext.getOrganization();

		if (!organization.getName().equalsIgnoreCase(request.getName())
				&& organizationRepository.existsByNameIgnoreCase(request.getName())) {
			throw new ApiException(HttpStatus.CONFLICT, "organization name is already exists");
		}

		organization.setName(request.getName());
		organization.setUpdatedAt(LocalDateTime.now());

		auditService.record(organization, "UPDATE_OWN_ORGANIZATION", "ORGANIZATION", organization.getId().toString(),
				startedAt, "Tenant updated its organization name");

		return TenantOrganizationResponce.from(organization);
	}

}
