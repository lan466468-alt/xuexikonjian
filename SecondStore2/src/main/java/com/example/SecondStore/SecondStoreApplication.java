package com.example.SecondStore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class SecondStoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecondStoreApplication.class, args);
	}

}