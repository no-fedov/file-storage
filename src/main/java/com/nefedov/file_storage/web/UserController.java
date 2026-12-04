package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.ApiError;
import com.nefedov.file_storage.dto.UserDto;
import com.nefedov.file_storage.security.UserDetailsAdapter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
        name = "Пользователи"
)
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Operation(
            description = "Отображает аутентифицированного пользователя"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Текущий пользователь",
                    responseCode = "200",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = UserDto.class
                            )
                    )
            ),
            @ApiResponse(
                    description = "Пользователь не авторизован",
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
    @GetMapping("/me")
    public UserDto currentUser(@AuthenticationPrincipal UserDetailsAdapter userDetailsAdapter) {
        return new UserDto(userDetailsAdapter.getUsername());
    }
}
