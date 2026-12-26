package se.example.lingonris.claims;

import org.springframework.boot.SpringApplication;

public class TestClaimsApplication {

	public static void main(String[] args) {
		SpringApplication.from(ClaimsApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
