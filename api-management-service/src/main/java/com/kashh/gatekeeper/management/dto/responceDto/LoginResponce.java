package com.kashh.gatekeeper.management.dto.responceDto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponce {
	private String token ; 
	private String tokenType ; 
	private Long expiresInSecond ; 
	private String role ; 
	private Long organizationId ; 
	
}
