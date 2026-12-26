package com.kashh.gatekeeper.gateway.event;

import org.springframework.kafka.annotation.KafkaListener;

import com.kashh.gatekeeper.gateway.service.GatewayConfigurationLoader;

public class ConfigurationEventConsumer {

	GatewayConfigurationLoader configurationLoader;

	public ConfigurationEventConsumer(GatewayConfigurationLoader configurationLoader) {
		this.configurationLoader = configurationLoader;

	}

	@KafkaListener(topics = "${gateway.kafka.configuration-topic}", groupId = "${gateway.kafka.configuration-group}")
	public void configurationChange(String event) {

		System.out.println("Gateway configuration notification recieved : " + event);

		configurationLoader.refresh();

		System.out.println("Gateway configuration Updated :" + event);
	}
}
