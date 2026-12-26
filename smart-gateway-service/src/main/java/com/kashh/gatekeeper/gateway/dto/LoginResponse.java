package com.kashh.gatekeeper.gateway.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {
	private String token ; 
	private String tokenType ; 
	private Long expiresInSecond ; 
	private String role ; 
	private Long organizationId ; 
	
}
