package com.kashh.gatekeeper.management.dto.responceDto;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorResponse {
	private int status ; 
	private String message ; 
	private Map<String, String> errors ; 
	private LocalDateTime timestamp ; 
}
