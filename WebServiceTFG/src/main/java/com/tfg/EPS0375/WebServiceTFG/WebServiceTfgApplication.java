package com.tfg.EPS0375.WebServiceTFG;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WebServiceTfgApplication {

	public static void main(String[] args) {
		SpringApplication.run(WebServiceTfgApplication.class, args);
	}

}
