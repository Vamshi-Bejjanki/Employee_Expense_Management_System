package com.company.eems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class EmployeeExpenseManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeExpenseManagementApplication.class, args);
    }

}