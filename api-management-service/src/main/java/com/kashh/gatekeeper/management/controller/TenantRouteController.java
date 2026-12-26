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

import com.kashh.gatekeeper.management.dto.requestDto.RouteRequest;
import com.kashh.gatekeeper.management.dto.requestDto.RouteStatusRequest;
import com.kashh.gatekeeper.management.dto.responceDto.AuditRecordResponse;
import com.kashh.gatekeeper.management.dto.responceDto.RouteResponse;
import com.kashh.gatekeeper.management.dto.responceDto.RouteVersionResponse;
import com.kashh.gatekeeper.management.service.RouteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tenant")
public class TenantRouteController {

	private final RouteService routeService;

	public TenantRouteController(RouteService routeService) {
		this.routeService = routeService;
	}

	// CRUD operations

	// 1.create
	@PostMapping("/routes")
	public ResponseEntity<RouteResponse> create(@Valid @RequestBody RouteRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(routeService.create(request));
	}

	// 2.get , getAll
	@GetMapping("/routes/{id}")
	public ResponseEntity<RouteResponse> findbyId(@PathVariable Long id) {
		return ResponseEntity.ok(routeService.findById(id));
	}

	@GetMapping("/routes")
	public ResponseEntity<List<RouteResponse>> findAll() {
		return ResponseEntity.ok(routeService.findAllForTenant());
	}

	// 3.update
	@PutMapping("/routes/{id}")
	public ResponseEntity<RouteResponse> update(@PathVariable Long id, @RequestBody RouteRequest request) {
		return ResponseEntity.ok(routeService.update(id, request));
	}

	// 5.patch req
	@PatchMapping("routes/{id}/status")
	public ResponseEntity<RouteResponse> changeStatus(@PathVariable Long id,
			@Valid @RequestBody RouteStatusRequest request) {
		return ResponseEntity.ok(routeService.changeStatus(id, request));
	}

	// 4.delete
	@DeleteMapping("/routes/{id}")
	public ResponseEntity<RouteResponse> delete(@PathVariable Long id) {
		routeService.delete(id);
		return ResponseEntity.noContent().build();
	}
	
	// get all the routes to go to the previous version . if te user go for some new version andd it is not working well then he can do this 
	
	@GetMapping("/route-versions/{routeId}")
	public ResponseEntity<List<RouteVersionResponse>> getVersions(@PathVariable String routeId){
		return ResponseEntity.ok(routeService.getVersions(routeId));
	}
	
	
	@GetMapping("/audit-records")
	public ResponseEntity<List<AuditRecordResponse>> getAuditRecords(){
		return ResponseEntity.ok(routeService.getAuditRecords());
	}

}
