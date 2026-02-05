package com.beprocess.ged.ged_cloud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class GedCloudApplication {
	public static void main(String[] args) {
		SpringApplication.run(GedCloudApplication.class, args);
	}

}
