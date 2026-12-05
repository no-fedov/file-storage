package com.nefedov.file_storage;

import com.nefedov.file_storage.integration.auth.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class FileStorageApplicationTests extends AbstractIntegrationTest {

    @Test
    void contextLoads() {
        // Выводим логи liquibase контейнера
        System.out.println("=== LIQUIBASE LOGS ===");
        System.out.println(liquibase.getLogs());
        System.out.println("=== END LOGS ===");
    }
}
