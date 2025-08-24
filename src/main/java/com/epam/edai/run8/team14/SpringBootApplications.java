package com.epam.edai.run8.team14;

import com.epam.edai.run8.team14.config.RsaConfigurationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication

@EnableConfigurationProperties(RsaConfigurationProperties.class)
public class SpringBootApplications {
    public static void main(String[] args) {
        SpringApplication.run(SpringBootApplications.class, args);    }
}
