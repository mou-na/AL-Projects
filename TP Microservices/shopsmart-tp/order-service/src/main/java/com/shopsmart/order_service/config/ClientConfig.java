package com.shopsmart.order_service.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientConfig {

	@Value("${produit.url}")
	private String produitUrl;

	@Bean
	public RestClient restClient() {

		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

		factory.setConnectTimeout(Duration.ofMillis(1000));
		factory.setReadTimeout(Duration.ofMillis(2000));

		return RestClient.builder().baseUrl(produitUrl).requestFactory(factory).build();
	}
}