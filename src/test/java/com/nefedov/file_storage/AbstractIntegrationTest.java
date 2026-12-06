package com.nefedov.file_storage;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Testcontainers
public class AbstractIntegrationTest {

    private static final Map<String, String> appProperties = new HashMap<>();
    static {
        try {
            Properties properties = new Properties();
            InputStream inputStream = AbstractIntegrationTest.class.getResourceAsStream("/env.properties");
            if (inputStream != null) {
                properties.load(inputStream);
                properties.forEach((key, value) -> appProperties.put((String) key, (String) value));
            } else {
                throw new RuntimeException("Не удалось найти файл env.properties");
            }
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке свойств", e);
        }
    }

    private static final Network network = Network.newNetwork();

    @Container
    public static GenericContainer<?> postgres = new GenericContainer<>(DockerImageName.parse("postgres:17"))
            .withExposedPorts(5432)
            .withNetworkAliases("postgres")
            .withEnv(appProperties)
            .withNetwork(network);

    @Container
    public static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:8.12.0"))
            .withExposedPorts(6379)
            .withNetworkAliases("redis")
            .withEnv(appProperties)
            .withNetwork(network);

    @Container
    public static GenericContainer<?> liquibase = new GenericContainer<>(new ImageFromDockerfile()
            .withFileFromClasspath("db/changelog", "dockerfile/db/changelog")
            .withFileFromClasspath("Dockerfile", "dockerfile/Dockerfile"))
            .withEnv(appProperties)
            .withEnv("LIQUIBASE_COMMAND_URL", "jdbc:postgresql://postgres:5432/file_storage")
            .dependsOn(postgres)
            .withNetwork(network)
            .withCommand("update");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        String jdbcUrl = String.format("jdbc:postgresql://%s:%d/%s",
                postgres.getHost(),
                postgres.getFirstMappedPort(),
                appProperties.get("POSTGRES_DB"));

        registry.add("spring.datasource.url", () -> jdbcUrl);
        registry.add("spring.datasource.username", () -> appProperties.get("POSTGRES_USER"));
        registry.add("spring.datasource.password", () -> appProperties.get("POSTGRES_PASSWORD"));

        registry.add("spring.data.redis.host", () -> redis.getHost());
        registry.add("spring.data.redis.port", () -> redis.getFirstMappedPort());
        registry.add("spring.data.redis.username", () -> "");
        registry.add("spring.data.redis.password", () -> "");
    }

}
