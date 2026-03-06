package com.gslm.knowledge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories
public class DddKnowledgeAiApplication {
    public static void main(String[] args) {
        SpringApplication.run(DddKnowledgeAiApplication.class, args);
    }
}
