package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(
        scanBasePackages = {
                "com.example.demo",
                "com.example.demo700"
        },
        exclude = { UserDetailsServiceAutoConfiguration.class }
)
@EntityScan(basePackages = {
        "com.example.demo.Models",
        "com.example.demo700.Model"          // <-- singular "Model", matches your error path
})
@EnableJpaRepositories(basePackages = {
        "com.example.demo.Repositories",
        "com.example.demo700.Repositories"
})
public class DoctorApplication {

    public static void main(String[] args) {
        SpringApplication.run(DoctorApplication.class, args);
    }
}
