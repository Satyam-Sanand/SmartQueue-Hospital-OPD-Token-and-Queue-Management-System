package com.smartqueue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Spring Boot version of SmartQueue.
 *
 * This replaces the old model of:
 *   - web.xml               -> auto-configured by Spring Boot
 *   - Tomcat installation    -> embedded Tomcat, started by this main() method
 *   - manual servlet mapping -> @Controller / @RestController annotations
 *
 * Run with: mvn spring-boot:run
 * Or build a jar: mvn clean package -> java -jar target/SmartQueue-Spring.jar
 */
@SpringBootApplication
public class SmartQueueApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartQueueApplication.class, args);
    }
}
