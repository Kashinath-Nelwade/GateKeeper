package com.kashh.gatekeeper.management.service;

import java.time.Instant;


import com.kashh.gatekeeper.management.exception.ApiException ;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kashh.gatekeeper.management.dto.requestDto.LoginRequest;
import com.kashh.gatekeeper.management.dto.responceDto.LoginResponce;
import com.kashh.gatekeeper.management.entity.ManagementUser;
import com.kashh.gatekeeper.management.enums.OrganizationStatus;
import com.kashh.gatekeeper.management.repository.ManagementUserRepository;




@Service
public class AuthenticationService {

	private final ManagementUserRepository managementUserRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtEncoder jwtEncoder;
	private final long expirationSeconds ; 

	public AuthenticationService(
			ManagementUserRepository managementUserRepository,
			PasswordEncoder passwordEncoder ,
			JwtEncoder jwtEncoder ,
			 @Value("${security.jwt.expiration.seconds}") long expirationSeconds
			) {
		
		this.managementUserRepository = managementUserRepository;
		this.passwordEncoder = passwordEncoder ; 
		this.jwtEncoder = jwtEncoder ; 
		this.expirationSeconds = expirationSeconds ; 
	}
		
	@Transactional(readOnly = true)
	public LoginResponce login(LoginRequest loginRequest) {
			ManagementUser user = managementUserRepository.findByUsername(loginRequest.getUsername())
								.orElseThrow(()-> new RuntimeException("user nahi aa raha hai re ..."));
			
			if(!user.isEnabled() || !passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())) {
				throw new ApiException(HttpStatus.BAD_REQUEST,"something went wrong"); 
			}
			
			if(user.getOrganization() != null && user.getOrganization().getStatus() != OrganizationStatus.ACTIVE) {
				throw new ApiException (HttpStatus.FORBIDDEN,"organization is not active");
			}
			
			Instant issuedAt = Instant.now() ; 
			String role  = user.getRole().getName() ; 
			Long organizationId  = user.getOrganization() == null ? null : user.getOrganization().getId() ; 
			
			
			JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
					.issuer("gatekeeper-api-management")
					.issuedAt(issuedAt)
					.expiresAt(issuedAt.plusSeconds(expirationSeconds))
					.subject(user.getUsername())
					.claim("role", role) ;
			
			if(organizationId !=null) {
				claims.claim("organizationId", organizationId);
			}
			
			JwsHeader header = 	JwsHeader.with(MacAlgorithm.HS256).build();
			
			String token = jwtEncoder.encode(
					JwtEncoderParameters.from(header,claims.build())).getTokenValue() ;
			
			return new LoginResponce(token, "Bearer", expirationSeconds, role, organizationId) ;
	}
	
	@Bean 
	public RuntimeException invalidCredentials() {
		return new ApiException(HttpStatus.BAD_REQUEST, "username or passaword is incorrect");
	}

}
