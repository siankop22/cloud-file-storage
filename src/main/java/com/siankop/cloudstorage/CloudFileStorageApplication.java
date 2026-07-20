package com.siankop.cloudstorage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class CloudFileStorageApplication {
    public static void main(String[] args) {
        SpringApplication.run(CloudFileStorageApplication.class, args);
    }
}
