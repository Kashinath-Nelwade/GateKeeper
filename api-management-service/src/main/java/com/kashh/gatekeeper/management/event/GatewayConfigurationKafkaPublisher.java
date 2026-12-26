package com.kashh.gatekeeper.management.event;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

@Component
public class GatewayConfigurationKafkaPublisher {
	private final KafkaTemplate<String, String> kafkaTemplate ; 
	private final ObjectMapper objectMapper ; 
	private final String topic ; 
	
	public GatewayConfigurationKafkaPublisher(KafkaTemplate<String, String> kafkaTemplate , 
			ObjectMapper objectMapper , 
		@Value("${gateway.kafka.configuration-topic}")String topic) {
		this.kafkaTemplate = kafkaTemplate ; 
		this.objectMapper = objectMapper ; 
		this.topic = topic ; 
	}
	
	public void publish(GatewayConfigurationChangeEvent  event) {
		String key = event.getOrganiationId() + ":" + 
				(event.getRouteId()==null ? "organization" : event.getRouteId());
		
		try {
			kafkaTemplate.send(topic	, key, objectMapper.writeValueAsString(event))
			.whenComplete((result,exception)->{});
		}catch (Exception e) {
			System.out.println("Could not create Gateway configuration Event" + event.getEventId());
		}
	}
	
	
}
