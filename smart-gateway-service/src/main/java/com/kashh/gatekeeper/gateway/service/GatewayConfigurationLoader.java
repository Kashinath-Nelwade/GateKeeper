package com.kashh.gatekeeper.gateway.service;

import java.util.List;
import java.util.concurrent.ForkJoinPool;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.kashh.gatekeeper.gateway.client.ManagementApiClient;
import com.kashh.gatekeeper.gateway.dto.GatewayRoute;

@Component
public class GatewayConfigurationLoader implements ApplicationRunner {

	private ManagementApiClient managementApiClient;

	public GatewayConfigurationLoader(ManagementApiClient managementApiClient) {
		this.managementApiClient = managementApiClient;
	}

	@Override
	public void run(ApplicationArguments args) throws Exception {

	}

	public void refresh() {
		List<GatewayRoute> routes = managementApiClient.fetchActiveRoutes();

		for (GatewayRoute route : routes) {
			System.out.println("Route :" + route.getTargetPathPrefix());
		}
	}

}
