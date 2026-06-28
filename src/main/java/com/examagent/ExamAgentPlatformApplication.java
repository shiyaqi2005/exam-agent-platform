package com.examagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ExamAgentPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExamAgentPlatformApplication.class, args);
    }
}
