package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.ApiError;
import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.dto.UserDto;
import com.nefedov.file_storage.service.DirectoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(
        name = "Работа с директориями",
        description = "Создать, получить инфо"
)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/directory")
public class DirectoryController {

    private final DirectoryService directoryService;

    @Operation(summary = "Получение информации о содержимом папки")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Коллекция ресурсов, лежащих в папке (не рекурсивно)",
                    responseCode = "200",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ResourceInfo.class
                            )
                    )
            ),
            @ApiResponse(
                    description = "Невалидный путь",
                    responseCode = "400",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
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
                    description = "Папка не существует",
                    responseCode = "404",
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
    @GetMapping
    public List<ResourceInfo> info(@RequestParam("path") String path) {
        checkIsDirectory(path);
        return directoryService.info(path);
    }

    @Operation(summary = "Создание пустой папки")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Успешное создание",
                    responseCode = "201",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ResourceInfo.class
                            )
                    )
            ),
            @ApiResponse(
                    description = "Невалидный путь",
                    responseCode = "400",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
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
                    description = "Родительская папка не существует",
                    responseCode = "404",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
                            )
                    )
            ),
            @ApiResponse(
                    description = "Папка уже существует",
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
    @PostMapping
    public ResourceInfo mkdir(@RequestParam("path") String path) {
        return directoryService.mkdir(path);
    }

    private void checkIsDirectory(String path) {
        if (!path.isEmpty() && !path.endsWith("/")) {
            throw new IllegalArgumentException("Not a directory");
        }
    }
}
