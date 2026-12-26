package com.kashh.gatekeeper.management.dto.responceDto;

import java.time.LocalDateTime;

import com.kashh.gatekeeper.management.entity.Organization;
import com.kashh.gatekeeper.management.enums.OrganizationStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
@Data
@AllArgsConstructor
public class OrganizationResponce {
	
	private Long id ; 
	private String name ; 
	private String slug ; 
	private OrganizationStatus status ;
	private LocalDateTime createdAt ; 
	private LocalDateTime updatedAt ;
	private LocalDateTime deletedAt ; 
	
	
	public static OrganizationResponce from(Organization organization) {
		return new OrganizationResponce(organization.getId(),
				organization.getName(),
				organization.getSlug(),
				organization.getStatus(),
				organization.getCreatedAt(),
				organization.getUpdatedAt(),
				organization.getDeletedAt()); 
	}
}
