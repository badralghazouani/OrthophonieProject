package com.ortho.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableJpaAuditing
public class OrthoPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrthoPlatformApplication.class, args);
    }
}
