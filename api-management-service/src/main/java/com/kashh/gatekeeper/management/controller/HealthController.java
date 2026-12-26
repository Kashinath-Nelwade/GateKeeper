package com.kashh.gatekeeper.management.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kashh.gatekeeper.management.dto.responceDto.HealthResponce;
import com.kashh.gatekeeper.management.service.HealthService;

import java.time.LocalDateTime;


@RestController
@RequestMapping("/health")

public class HealthController {

		public final HealthService healthService ; 
		

		public HealthController(HealthService healthService) {
			this.healthService = healthService;
		}

	@GetMapping
	public ResponseEntity<HealthResponce> health() {
		String dbStatus = healthService.getHealth();
		return ResponseEntity.
				status(HttpStatus.OK)
				.body(new HealthResponce("UP", dbStatus, LocalDateTime.now()));
	}

}
