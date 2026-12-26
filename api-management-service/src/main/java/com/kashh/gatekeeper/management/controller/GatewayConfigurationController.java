package com.kashh.gatekeeper.management.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

import com.kashh.gatekeeper.management.dto.responceDto.RouteResponse;
import com.kashh.gatekeeper.management.service.RouteService;

public class GatewayConfigurationController {
	private final RouteService routeService ; 
	
	public GatewayConfigurationController(RouteService routeService) {
		this.routeService = routeService ; 
	}
	
	@GetMapping 
	public ResponseEntity<List<RouteResponse>> getActiveRoutes(){
		return ResponseEntity.ok(routeService.findAllActiveForGateway());
	}
}
