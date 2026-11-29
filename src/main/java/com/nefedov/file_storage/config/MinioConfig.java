package com.nefedov.file_storage.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.MinioException;
import jakarta.annotation.PostConstruct;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
public class MinioConfig {

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Bean
    public MinioClient minioClient(MinioProperties properties) throws MinioException {
        MinioClient client = MinioClient.builder()
                .endpoint(properties.endpoint)
                .credentials(properties.username, properties.password)
                .build();
        initializeBucketIfAbsent(client, bucketName);
        return client;
    }

    @Data
    @Configuration
    @ConfigurationProperties(prefix = "minio")
    public static class MinioProperties {
        private String endpoint;
        private String username;
        private String password;
    }

    private void initializeBucketIfAbsent(MinioClient client, String bucketName) throws MinioException {
        boolean bucketExist = client.bucketExists(BucketExistsArgs.builder()
                .bucket(bucketName)
                .build());
        if (!bucketExist) {
            client.makeBucket(MakeBucketArgs.builder()
                    .bucket(bucketName)
                    .build()
            );
        }
    }
}
