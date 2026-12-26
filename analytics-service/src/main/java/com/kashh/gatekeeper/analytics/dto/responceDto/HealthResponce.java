package com.kashh.gatekeeper.analytics.dto.responceDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor 
public class HealthResponce {
	private String serviceName ; 
	private String serviceDescription; 
	private String appStatus ; 
}
