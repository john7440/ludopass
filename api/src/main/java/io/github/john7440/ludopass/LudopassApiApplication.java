package io.github.john7440.ludopass;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class LudopassApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(LudopassApiApplication.class, args);
	}

}
