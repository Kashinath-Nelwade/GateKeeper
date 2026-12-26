package com.kashh.gatekeeper.management.exception;

import org.springframework.http.HttpStatus;

@SuppressWarnings("serial")
public class ApiException extends RuntimeException {
	
	private final HttpStatus status; 
	
	public ApiException(HttpStatus status , String message) {
		super(message) ; 
		this.status = status ; 
	}
	
	public HttpStatus getStatus() {
		return status ; 
	}

}
