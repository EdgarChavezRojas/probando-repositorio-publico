package org.example.apprrhh;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.Instant;
import java.util.TimeZone;

@SpringBootApplication
public class AppRrhhApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppRrhhApplication.class, args);
    }
    @PostConstruct
    public void init() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        System.setProperty("user.timezone", "UTC");
    }

}

