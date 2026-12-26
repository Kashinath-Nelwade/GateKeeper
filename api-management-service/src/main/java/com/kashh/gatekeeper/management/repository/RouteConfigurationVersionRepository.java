package com.kashh.gatekeeper.management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kashh.gatekeeper.management.entity.RouteConfigurationVersion;

public interface RouteConfigurationVersionRepository extends JpaRepository<RouteConfigurationVersion, Long> {

	List<RouteConfigurationVersion> findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(Long organizationId,
			String routeId);
}
