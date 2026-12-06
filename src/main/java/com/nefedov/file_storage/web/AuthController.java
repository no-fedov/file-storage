package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.ApiError;
import com.nefedov.file_storage.dto.UserAuthRequest;
import com.nefedov.file_storage.dto.UserDto;
import com.nefedov.file_storage.exception.BadCredentialException;
import com.nefedov.file_storage.service.AuthService;
import com.nefedov.file_storage.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "User authentication",
        description = "sign-in, sign-up, sign-out"
)
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthService authService;
    private final LoginSessionService loginSessionService;


    @Operation(summary = "Регистрация", description = "Создает нового пользователя, открывает сессию и выставляет куку")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Успешная регистрация",
                    responseCode = "201",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = UserDto.class
                            )
                    )
            ),
            @ApiResponse(
                    description = "Ошибка валидации",
                    responseCode = "400",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
                            )
                    )
            ),
            @ApiResponse(
                    description = "Логин занят",
                    responseCode = "409",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
                            )
                    )
            ),
            @ApiResponse(
                    description = "Ошибка на сервере",
                    responseCode = "500",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
                            )
                    )
            )
    })
    @PostMapping("/sign-up")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto registration(@RequestBody UserAuthRequest userRegistration,
                                HttpServletRequest request,
                                HttpServletResponse response) {
        UserDto registered = userService.register(userRegistration);
        Authentication authenticate = authService.authenticate(userRegistration);
        loginSessionService.start(authenticate, request, response);
        log.trace("A new user with the login '{}' has been registered.", userRegistration.username());
        return registered;
    }

    @Operation(summary = "Аутентификация пользователя")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Успешная аутентификация",
                    responseCode = "200",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = UserDto.class
                            )
                    )
            ),
            @ApiResponse(
                    description = "Неверные данные",
                    responseCode = "401",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
                            )
                    )
            ),
            @ApiResponse(
                    description = "Ошибка на сервере",
                    responseCode = "500",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
                            )
                    )
            )
    })
    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/sign-in")
    public UserDto authentication(@RequestBody UserAuthRequest authRequest,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        try {
            Authentication authentication = authService.authenticate(authRequest);
            loginSessionService.start(authentication, request, response);
        } catch (AuthenticationException exception) {
            throw new BadCredentialException();
        }
        log.trace("User '{}' successfully logged in.", authRequest.username());
        return new UserDto(authRequest.username());
    }

    @Operation(summary = "Завершить сеанс")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Сеанс завершен",
                    responseCode = "204"
            ),
            @ApiResponse(
                    description = "Запрос выполняется неавторизованным пользователем",
                    responseCode = "401",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
                            )
                    )
            ),
            @ApiResponse(
                    description = "Ошибка на сервере",
                    responseCode = "500",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
                            )
                    )
            )
    })
    @PostMapping("/sign-out")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        loginSessionService.end(request, response);
    }
}
