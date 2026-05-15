package com.calzadosdlopez.calzados_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
public class CalzadosApiApplication {

	public static void main(String[] args) {

		SpringApplication.run(CalzadosApiApplication.class, args);
	}

}
