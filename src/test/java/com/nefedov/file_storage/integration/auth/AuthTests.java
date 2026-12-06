package com.nefedov.file_storage.integration.auth;

import com.nefedov.file_storage.AbstractIntegrationTest;
import com.nefedov.file_storage.dto.UserAuthRequest;
import com.nefedov.file_storage.repository.UserRepository;
import com.nefedov.file_storage.service.UserService;
import io.minio.MinioClient;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AuthTests extends AbstractIntegrationTest {

    @LocalServerPort
    private int port;

    @MockitoBean
    private MinioClient minioClient;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    @AfterEach
    void cleanRepository() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Успешная регистрация пользователя")
    public void registration_successful() {
        UserAuthRequest userAuthRequest = new UserAuthRequest("admin", "admin");

        given()
            .contentType(ContentType.JSON)
            .body(userAuthRequest)
        .when()
            .post("/api/auth/sign-up")
        .then()
            .statusCode(HttpStatus.CREATED.value())
            .body("username", equalTo(userAuthRequest.username()));
    }

    @Test
    @DisplayName("Занятый username")
    public void registration_unsuccessful() {
        UserAuthRequest userAuthRequest = new UserAuthRequest("admin", "admin");
        userService.register(userAuthRequest);

        given()
            .contentType(ContentType.JSON)
            .body(userAuthRequest)
        .when()
            .post("/api/auth/sign-up")
        .then()
            .statusCode(HttpStatus.CONFLICT.value())
            .body("status", equalTo(HttpStatus.CONFLICT.value()));
    }

    @Test
    @DisplayName("Успешная аутентификация ранее зарегистрированного пользователя")
    public void authentication_successful() {
        UserAuthRequest userAuthRequest = new UserAuthRequest("admin", "admin");
        userService.register(userAuthRequest);

        given()
            .contentType(ContentType.JSON)
            .body(userAuthRequest)
        .when()
            .post("/api/auth/sign-in")
        .then()
            .statusCode(HttpStatus.OK.value())
            .body("username", equalTo(userAuthRequest.username()))
            .cookie("SESSION", notNullValue());
    }

    @Test
    @DisplayName("Попытка аутентификации неизвестного пользователя")
    public void authentication_unknow_user() {
        UserAuthRequest userAuthRequest = new UserAuthRequest("admin", "admin");

        given()
            .contentType(ContentType.JSON)
            .body(userAuthRequest)
        .when()
            .post("/api/auth/sign-in")
        .then()
            .statusCode(HttpStatus.UNAUTHORIZED.value())
            .body("status", equalTo(HttpStatus.UNAUTHORIZED.value()));
    }

    @Test
    @DisplayName("Попытка аутентификации c неверным паролем")
    public void authentication_with_bad_credentials() {
        UserAuthRequest userAuthRequest = new UserAuthRequest("admin", "admin");
        userService.register(userAuthRequest);

        UserAuthRequest badcredentials = new UserAuthRequest(userAuthRequest.username(), "badpassword");

        given()
            .contentType(ContentType.JSON)
            .body(badcredentials)
        .when()
            .post("/api/auth/sign-in")
        .then()
            .statusCode(HttpStatus.UNAUTHORIZED.value())
            .body("status", equalTo(HttpStatus.UNAUTHORIZED.value()));
    }
}
