package com.example.Dipl;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DiplApplication {

	public static void main(String[] args) {
		SpringApplication.run(DiplApplication.class, args);
	}


}
