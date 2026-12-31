package com.example.failure_museum.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "app.reset-db-on-start", havingValue = "true")
public class FlywayResetConfig {

	@Bean
	public FlywayMigrationStrategy resetStrategy() {
		return flyway -> {
			flyway.clean();
			flyway.migrate();
		};
	}
}