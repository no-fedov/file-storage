package com.nefedov.file_storage;

import com.nefedov.file_storage.integration.auth.AbstractIntegrationTest;
import io.minio.MinioClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
public class FileStorageApplicationTests extends AbstractIntegrationTest {

    @MockitoBean
    private MinioClient minioClient;

    @Test
    void contextLoads() {
    }
}
