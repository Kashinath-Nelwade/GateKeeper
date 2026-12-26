package com.kashh.gatekeeper.management.dto.responceDto;

import com.kashh.gatekeeper.management.entity.ManagementUser;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TenantAdminResponce {
	private Long id;
	private Long organizationId;
	private String username;
	private boolean enabled;

	public static TenantAdminResponce from(ManagementUser user) {
		return new TenantAdminResponce(user.getId(), user.getOrganization().getId(), user.getUsername(),
				user.isEnabled());
	}

}
