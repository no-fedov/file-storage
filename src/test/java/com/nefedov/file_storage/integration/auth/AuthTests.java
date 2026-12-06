package com.nefedov.file_storage.integration.auth;

import com.nefedov.file_storage.AbstractIntegrationTest;
import com.nefedov.file_storage.dto.UserAuthRequest;
import io.minio.MinioClient;
import io.restassured.RestAssured;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AuthTests extends AbstractIntegrationTest {

    @LocalServerPort
    private int port;

    @MockitoBean
    private MinioClient minioClient;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    @Test
    public void registrationTest() {
        UserAuthRequest user = new UserAuthRequest("admin", "admin");

        given()
            .contentType(ContentType.JSON)
            .body(user)
        .when()
            .post("/api/auth/sign-up")
        .then()
            .spec(new ResponseSpecBuilder().log(LogDetail.ALL).build())
            .statusCode(HttpStatus.CREATED.value())
            .body("username", equalTo("admin"));
    }

}
