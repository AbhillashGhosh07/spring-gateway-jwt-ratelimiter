package com.identity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class IdentityServicceApplication {

	public static void main(String[] args) {
		SpringApplication.run(IdentityServicceApplication.class, args);
	}

}
