package com.manqushcoin.manqush;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@Configuration
@EnableAutoConfiguration
@ComponentScan(basePackages = {
        "com.manqushcoin.manqush",
        "com.manqushcoin.manqush.config",
        "com.manqushcoin.manqush.controller",
        "com.manqushcoin.manqush.dto.request",
        "com.manqushcoin.manqush.entity",
        "com.manqushcoin.manqush.filters",
        "com.manqushcoin.manqush.mapper",
        "com.manqushcoin.manqush.repository",
        "com.manqushcoin.manqush.service",
        "com.manqushcoin.manqush.util"
})
@EntityScan(basePackages = {
        "com.manqushcoin.manqush.entity"
})
@EnableJpaRepositories(basePackages = {
        "com.manqushcoin.manqush.repository"
})
public class Manqush1Application {

	public static void main(String[] args) {
		SpringApplication.run(Manqush1Application.class, args);
	}

}
