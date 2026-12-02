package com.nefedov.file_storage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class FileStorageApplication {

	public static void main(String[] args) {
        SpringApplication.run(FileStorageApplication.class, args);
    }
}
