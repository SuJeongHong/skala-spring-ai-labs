package com.sk.skala.day01;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.sk.skala")
// Day 3는 day01의 형제 패키지이므로 Component뿐 아니라 JPA 탐색 범위도 명시한다.
@EntityScan(basePackages = "com.sk.skala")
@EnableJpaRepositories(basePackages = "com.sk.skala")
public class Day01Application {

	public static void main(String[] args) {
		SpringApplication.run(Day01Application.class, args);
	}

}
