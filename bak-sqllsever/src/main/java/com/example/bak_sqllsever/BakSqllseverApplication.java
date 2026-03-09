package com.example.bak_sqllsever;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BakSqllseverApplication {

	public static void main(String[] args) {
		SpringApplication.run(BakSqllseverApplication.class, args);
	}
}
