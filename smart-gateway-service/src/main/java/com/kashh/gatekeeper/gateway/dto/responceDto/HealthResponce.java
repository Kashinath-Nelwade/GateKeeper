package com.kashh.gatekeeper.gateway.dto.responceDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@AllArgsConstructor
@Getter
@Setter
public class HealthResponce {

	private String serviceName ; 
	private String serviceDescription; 
	private String appStatus ; 
	
}	
