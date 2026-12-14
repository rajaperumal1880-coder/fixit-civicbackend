
package com.fixit.fixit_civic_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.scheduling.annotation.EnableScheduling;
@EnableScheduling
@SpringBootApplication
@RestController
public class FixitCivicBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(
            FixitCivicBackendApplication.class, args
        );
    }	

    @GetMapping("/")
    public String home() {
        return "FixIt Backend is running successfully!";
    }
}
