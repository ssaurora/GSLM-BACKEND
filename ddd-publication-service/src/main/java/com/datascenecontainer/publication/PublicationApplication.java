package com.datascenecontainer.publication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class PublicationApplication {
    public static void main(String[] args) {
        SpringApplication.run(PublicationApplication.class, args);
    }
}
