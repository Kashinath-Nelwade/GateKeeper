package com.kashh.gatekeeper.management.service;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;



import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.kashh.gatekeeper.management.dto.requestDto.HeaderRuleRequest;
import com.kashh.gatekeeper.management.dto.requestDto.RouteRequest;
import com.kashh.gatekeeper.management.dto.requestDto.RouteStatusRequest;
import com.kashh.gatekeeper.management.dto.responceDto.AuditRecordResponse;
import com.kashh.gatekeeper.management.dto.responceDto.RouteResponse;
import com.kashh.gatekeeper.management.dto.responceDto.RouteVersionResponse;
import com.kashh.gatekeeper.management.entity.ApiRoute;
import com.kashh.gatekeeper.management.entity.ControlPlaneAuditRecord;
import com.kashh.gatekeeper.management.entity.Organization;
import com.kashh.gatekeeper.management.entity.RouteConfigurationVersion;
import com.kashh.gatekeeper.management.entity.RouteHeaderRule;
import com.kashh.gatekeeper.management.enums.OrganizationStatus;
import com.kashh.gatekeeper.management.event.GatewayConfigurationEventService;
import com.kashh.gatekeeper.management.exception.ApiException;
import com.kashh.gatekeeper.management.repository.ApiRouteRepository;
import com.kashh.gatekeeper.management.repository.ControlPlaneAuditRecordRepository;
import com.kashh.gatekeeper.management.repository.RouteConfigurationVersionRepository;

import tools.jackson.databind.ObjectMapper;

@Service
public class RouteService {

	private final TenantContext tenantContext;
	private final ApiRouteRepository apiRouteRepository;
	private final ObjectMapper objectMapper;
	private final RouteConfigurationVersionRepository versionRepository;
	private final AuditService auditService;
	private final ControlPlaneAuditRecordRepository auditRecordRepository;
	private final GatewayConfigurationEventService configurationEventService ; 

	public RouteService(TenantContext tenantContext,
			ApiRouteRepository apiRouteRepository, 
			ObjectMapper objectMapper,
			RouteConfigurationVersionRepository versionRepository, 
			AuditService auditService , 
			ControlPlaneAuditRecordRepository auditRecordRepository ,
			GatewayConfigurationEventService configurationEventService) {
		this.tenantContext = tenantContext;
		this.apiRouteRepository = apiRouteRepository;
		this.objectMapper = objectMapper;
		this.auditService = auditService;
		this.versionRepository = versionRepository;
		this.auditRecordRepository = auditRecordRepository ; 
		this.configurationEventService =  configurationEventService; 
	}

	@Transactional
	public RouteResponse create(RouteRequest request) {

		long startedAt = System.nanoTime();
		Organization organization = tenantContext.getOrganization();

		validate(request, organization);

		if (apiRouteRepository.existsByOrganizationIdAndRouteId(organization.getId(), request.getRouteId())) {
			throw new ApiException(HttpStatus.CONFLICT, "Route Id already exists for this organization");
		}

		ApiRoute route = new ApiRoute();
		route.setOrganization(organization);
		route.setConfigurationVersion(1L);
		route.setCreatedAt(LocalDateTime.now());
		apply(route, request);

		apiRouteRepository.save(route);
		saveVersion(route, "CREATED");

		auditService.record(organization, "CREATE_ROUTE", "API_ROUTE", route.getRouteId(), startedAt,
				"Route configuration version 1 created");
		
		configurationEventService.publish("CREATED", organization.getId(), route.getRouteId(), route.getConfigurationVersion());
		return RouteResponse.from(route);

	}

	@Transactional(readOnly = true)
	public List<RouteResponse> findAllForTenant() {
		Organization organization = tenantContext.getOrganization();
		return toResponse(apiRouteRepository.findAllByOrganizationId(organization.getId()));
	}

	@Transactional(readOnly = true)
	public RouteResponse findById(Long id) {
		Organization organization = tenantContext.getOrganization();
		return RouteResponse.from(getOwnRoute(id, organization.getId()));
	}

	@Transactional
	public RouteResponse update(Long id, RouteRequest request) {
		long startedAt = System.nanoTime();

		Organization organization = tenantContext.getOrganization();
		ApiRoute route = getOwnRoute(id, organization.getId());

		if (!route.getRouteId().equals(request.getRouteId())) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "route cannot be changed");
		}

		validate(request, organization);

		route.setConfigurationVersion(route.getConfigurationVersion() + 1);

		apply(route, request);
		saveVersion(route, "UPDATED");

		auditService.record(organization, "UPDATE_ROUTE", "API_ROUTE", route.getRouteId(), startedAt,
				"Route configuration version " + route.getConfigurationVersion() + " created");
		
		configurationEventService.publish("UPDATED", organization.getId(), route.getRouteId(), route.getConfigurationVersion());
		return RouteResponse.from(route);
	}

	@Transactional
	public RouteResponse changeStatus(Long id, RouteStatusRequest request) {
		long startedAt = System.nanoTime();

		Organization organization = tenantContext.getOrganization();

		ApiRoute route = getOwnRoute(id, organization.getId());

		route.setActive(request.getActive());
		route.setConfigurationVersion(route.getConfigurationVersion() + 1);

		route.setUpdatedAt(LocalDateTime.now());

		String changeType = request.getActive() ? "ACTIVATED" : "DEACTIVATED";
		String action = request.getActive() ? "ACTIVATE_ROUTE" : "DEACTIVATE_ROUTE";

		saveVersion(route, changeType);

		auditService.record(organization, action, "API_ROUTE", route.getRouteId(), startedAt,
				"Route configuration version " + route.getConfigurationVersion() + " created");
		configurationEventService.publish(changeType, organization.getId(), route.getRouteId(), route.getConfigurationVersion());

		return RouteResponse.from(route);
	}

	@Transactional
	public void delete(Long id) {
		long startedAt = System.nanoTime();
		Organization organization = tenantContext.getOrganization();

		ApiRoute route = getOwnRoute(id, organization.getId());
		route.setConfigurationVersion(route.getConfigurationVersion() + 1);
		route.setUpdatedAt(LocalDateTime.now());

		saveVersion(route, "DELETED");
		auditService.record(organization, "DELETE_ROUTE", "API_ROUTE", route.getRouteId(), startedAt,
				"Final configuration saved as version " + route.getConfigurationVersion());
		
		configurationEventService.publish("DELETED", organization.getId(), route.getRouteId(), route.getConfigurationVersion());
		apiRouteRepository.delete(route);

	}

	/*-------------------validation of the request and organization ------------------*/

	private void validate(RouteRequest request, Organization organization) {
		String tenantPrefix = "/" + organization.getSlug() + "/";

		if (!request.getPathPattern().startsWith(tenantPrefix)) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "pattern must start with the tenant prefix " + tenantPrefix);
		}

		if (!request.getTargetPathPrefix().startsWith("/")) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "target path must starts with /");
		}

		try {
			URI uri = URI.create(request.getTargetBaseUrl());
			if (!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())) {
				throw new IllegalArgumentException();
			}
		} catch (IllegalArgumentException exception) {

			throw new ApiException(HttpStatus.BAD_REQUEST, "targetBaseUrl must be HTTP or HTTPS URL");
		}

		normalizeMethods(request.getAllowedMethods());

		for (HeaderRuleRequest rule : request.getHeaderRules()) {
			String direction = rule.getDirection().toUpperCase(Locale.ENGLISH);
			String action = rule.getAction().toUpperCase(Locale.ENGLISH);

			if (!"REQUEST".equals(direction) && !"RESPONSE".equals(direction)) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "header direction should be REQUEST of RESPONSE");
			}

			if (!"ADD".equals(action) && !"REMOVE".equals(action)) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "header action should be ADD or REMOVE");
			}

			if ("ADD".equals(action) && (rule.getHeaderValue() == null || rule.getHeaderValue().trim().isEmpty())) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "ADD header rules require HeaderValue");
			}
		}

	}

	// normalize method helps to make all the method in uppercse like form get to
	// GET , post to POST like that .
	private Set<String> normalizeMethods(Set<String> methods) {
		Set<String> normalized = new HashSet<>();

		for (String method : methods) {
			String value = method.toUpperCase(Locale.ENGLISH);
			try {
				HttpMethod.valueOf(value);
			} catch (IllegalArgumentException argumentException) {
				throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported HTTP method: " + method);
			}
			normalized.add(value);
		}
		return normalized;
	}

	private ApiRoute getOwnRoute(Long id, Long organizationId) {
		return apiRouteRepository.findByIdAndOrganizationId(id, organizationId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Route not found "));
	}

	private void apply(ApiRoute route, RouteRequest request) {
		route.setRouteId(request.getRouteId());
		route.setName(request.getName());
		route.setPathPattern(request.getPathPattern());
		route.setTargetBaseUrl(request.getTargetBaseUrl());
		route.setTargetPathPrefix(request.getTargetPathPrefix());
		route.setRequestsPerMinute(request.getRequestsPerMinute());
		route.setResponseTimeoutMs(request.getResponseTimeoutMs());
		route.setIdempotencyEnabled(request.isIdempotencyEnabled());
		route.setActive(request.isActive());
		route.setUpdatedAt(LocalDateTime.now());
		route.setAllowedMethods(normalizeMethods(request.getAllowedMethods()));

		route.getHeaderRules().clear();

		for (HeaderRuleRequest ruleRequest : request.getHeaderRules()) {
			RouteHeaderRule rule = new RouteHeaderRule();
			rule.setRoute(route);
			rule.setDirection(ruleRequest.getDirection().toUpperCase(Locale.ENGLISH));
			rule.setAction(ruleRequest.getAction().toUpperCase(Locale.ENGLISH));
			rule.setHeaderName(ruleRequest.getHeaderName());
			rule.setHeaderValue(ruleRequest.getHeaderValue());
			rule.setCreatedAt(LocalDateTime.now());
			rule.setUpdatedAt(LocalDateTime.now());
			route.getHeaderRules().add(rule);
		}
	}

	// it basicalaly helps to convert api route into the responses route
	private List<RouteResponse> toResponse(List<ApiRoute> routes) {
		List<RouteResponse> response = new ArrayList<RouteResponse>();

		for (ApiRoute api : routes) {
			response.add(RouteResponse.from(api));
		}
		return response;
	}

	// GATEWAY METHODS

	public List<RouteResponse> findAllActiveForGateway() {
		return toResponse(apiRouteRepository.findAllByActiveTrueAndOrganizationStatus(OrganizationStatus.ACTIVE));
	}

	private void saveVersion(ApiRoute apiRoute, String changeType) {
		RouteConfigurationVersion version = new RouteConfigurationVersion();
		version.setOrganization(apiRoute.getOrganization());
		version.setRouteId(apiRoute.getRouteId());
		version.setVersionNumber(apiRoute.getConfigurationVersion());
		version.setChangeType(changeType);
		version.setConfigurationSnapshot(objectMapper.writeValueAsString(RouteResponse.from(apiRoute)));
		version.setCreatedAt(LocalDateTime.now());
		versionRepository.save(version);

	}

	public List<RouteVersionResponse> getVersions(String routeId) {
		Organization organization = tenantContext.getOrganization();

		List<RouteVersionResponse> response = new ArrayList<>();

		List<RouteConfigurationVersion> versions = versionRepository
				.findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(organization.getId(), routeId);

		for (RouteConfigurationVersion version : versions) {
			response.add(RouteVersionResponse.from(version));
		}
		return response;
	}

	@Transactional(readOnly = true)
	public List<AuditRecordResponse> getAuditRecords() {
		Organization organization = tenantContext.getOrganization() ; 
		
		List<AuditRecordResponse> response  = new ArrayList<AuditRecordResponse>();
		
		List<ControlPlaneAuditRecord> records = auditRecordRepository.findAllByOrganizationIdOrderByCreatedAtDesc(organization.getId());
		
		for(ControlPlaneAuditRecord record : records) {
			response.add(AuditRecordResponse.from(record));
			
		}
		return response ; 
	}

}
