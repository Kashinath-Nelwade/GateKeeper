package com.kashh.gatekeeper.management.event;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GatewayConfigurationChangeEvent {
		private String eventId ; 
		private String eventType ; 
		private String changeType ; 
		private Long organiationId ; 
		private String routeId ; 
		private Long configurationVersion ; 
		private LocalDateTime  occurredAt ; 
}
