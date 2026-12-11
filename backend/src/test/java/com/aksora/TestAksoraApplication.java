package com.aksora;

import org.springframework.boot.SpringApplication;

public class TestAksoraApplication {

	public static void main(String[] args) {
		SpringApplication.from(AksoraApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
