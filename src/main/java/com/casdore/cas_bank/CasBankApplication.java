package com.casdore.cas_bank;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
		info = @Info(
				title = "The Casdore Demo Bank App",
				description = "Bankend Rest APIs for Demo Bank",
				version = "v1.0",
				contact = @Contact(
						name="Dorcas OJ",
//						email = "hello@mail.com",
						url="https://github.com/DorcasOJ/mini-java-projects/tree/cas-bank/src/main/resources"
				),
				license = @License(
						name = "Casdore",
						url = "https://github.com/DorcasOJ/mini-java-projects/tree/cas-bank/src/main/resources"
				)

		),
		externalDocs = @ExternalDocumentation(
				description = "The Casdore Demo Bank App Documentation",
				url = "https://github.com/DorcasOJ/mini-java-projects/tree/cas-bank/src/main/resources"
		)
)
public class CasBankApplication {
	public static void main(String[] args) {
		SpringApplication.run(CasBankApplication.class, args);
	}

}
