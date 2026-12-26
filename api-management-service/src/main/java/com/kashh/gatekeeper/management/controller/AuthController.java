package com.kashh.gatekeeper.management.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kashh.gatekeeper.management.dto.requestDto.LoginRequest;
import com.kashh.gatekeeper.management.dto.responceDto.LoginResponce;
import com.kashh.gatekeeper.management.service.AuthenticationService;

@RestController
@RequestMapping("/api/auth/login")
public class AuthController {
	private AuthenticationService authenticationService;

	public AuthController(AuthenticationService authenticationService) {
		this.authenticationService = authenticationService;
	}
	
	
	@PostMapping
	public ResponseEntity<LoginResponce> login(@RequestBody LoginRequest loginRequest) {
		return ResponseEntity.ok(authenticationService.login(loginRequest));
	}

}
