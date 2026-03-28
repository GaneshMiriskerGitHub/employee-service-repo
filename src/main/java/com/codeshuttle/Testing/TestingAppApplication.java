package com.codeshuttle.Testing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TestingAppApplication implements  CommandLineRunner{

	@Value("${my.variable}")
	public String myVariable;


	public static void main(String[] args) {
		SpringApplication.run(TestingAppApplication.class, args);
	}


	@Override
	public void run(String... args) throws Exception {

		System.out.println("myVariable = "+ myVariable);

	}

}
