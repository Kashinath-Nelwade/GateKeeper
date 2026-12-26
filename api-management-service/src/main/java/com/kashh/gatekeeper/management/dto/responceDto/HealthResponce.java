package com.kashh.gatekeeper.management.dto.responceDto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor 
public class HealthResponce {
	private String serviceStatus ; 
	private String dbStatus; 
	private LocalDateTime timeStamp ; 
}
