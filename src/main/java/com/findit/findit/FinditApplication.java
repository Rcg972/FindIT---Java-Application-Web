package com.findit.findit;

import com.findit.findit.config.LocalPostgresBootstrapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FinditApplication {

	public static void main(String[] args) {
		LocalPostgresBootstrapper.ensurePostgresRunning();
		SpringApplication.run(FinditApplication.class, args);
	}

}
