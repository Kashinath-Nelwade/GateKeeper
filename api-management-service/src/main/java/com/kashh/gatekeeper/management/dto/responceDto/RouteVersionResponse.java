package com.kashh.gatekeeper.management.dto.responceDto;

import java.time.LocalDateTime;

import com.kashh.gatekeeper.management.entity.RouteConfigurationVersion;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RouteVersionResponse {
	private long id;
	private String routeId;
	private long versionNumber;
	private String changeType;
	private String configurationSnapshot;
	private LocalDateTime createdAt;

	public static RouteVersionResponse from(RouteConfigurationVersion version) {
		return new RouteVersionResponse(version.getId(), version.getRouteId(), version.getVersionNumber(),
				version.getChangeType(), version.getConfigurationSnapshot(), version.getCreatedAt());
	}
}
