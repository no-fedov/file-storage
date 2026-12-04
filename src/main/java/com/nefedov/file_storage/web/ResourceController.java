package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.ApiError;
import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.service.PathResource;
import com.nefedov.file_storage.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;

@Tag(
        name = "Управение ресурсами"
)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resource")
public class ResourceController {

    private final ResourceService resourceService;

    @Operation(summary = "Получение информации о ресурсеи")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Информация о ресурсе",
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
                    description = "Ресурс не найден",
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
    public ResourceInfo info(@RequestParam String path) {
        return resourceService.info(new PathResource(path));
    }

    @Operation(summary = "Удаление ресурса")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Успешное удален",
                    responseCode = "201"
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
                    description = "Ресурс не найден",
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
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestParam String path) {
        resourceService.delete(new PathResource(path));
    }

    @Operation(summary = "Скачивание ресурсаа")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Успешное скачан",
                    responseCode = "200"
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
                    description = "Ресурс не найден",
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
    @GetMapping("/download")
    public ResponseEntity<InputStreamResource> download(@RequestParam String path) {
        PathResource pathResource = new PathResource(path);
        InputStream inputStream = resourceService.download(pathResource);
        boolean isDirectory = pathResource.isDirectory();
        String fileName;
        MediaType contentType;
        if (isDirectory) {
            fileName = path.substring(0, path.length() - 1) + ".zip";
            contentType = MediaType.parseMediaType("application/zip");
        } else {
            fileName = path.substring(path.lastIndexOf("/") + 1);
            contentType = MediaType.APPLICATION_OCTET_STREAM;
        }
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(fileName)
                                .build()
                                .toString()
                )
                .contentType(contentType)
                .body(new InputStreamResource(inputStream));
    }

    @Operation(summary = "Переименование/перемещение ресурса")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Успешно",
                    responseCode = "200"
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
                    description = "Ресурс не найден",
                    responseCode = "404",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
                            )
                    )
            ),
            @ApiResponse(
                    description = "Ресурс лежащий по пути to уже существует",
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
    @PostMapping("/move")
    public ResourceInfo move(@RequestParam String from, @RequestParam String to) {
        return resourceService.move(new PathResource(from), new PathResource(to));
    }

    @Operation(summary = "Поиск")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Успешно",
                    responseCode = "200"
            ),
            @ApiResponse(
                    description = "Невалидный или отсутствующий поисковый запрос",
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
                    description = "Ошибка на сервере",
                    responseCode = "500",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiError.class
                            )
                    )
            )
    })
    @GetMapping("/search")
    public List<ResourceInfo> search(@RequestParam String query) {
        return resourceService.search(new PathResource(query));
    }

    @Operation(summary = "Аплоад")
    @ApiResponses(value = {
            @ApiResponse(
                    description = "Успешно",
                    responseCode = "201"
            ),
            @ApiResponse(
                    description = "Невалидное тело запроса",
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
                    description = "Файл уже существует",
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
    public Collection<ResourceInfo> upload(@RequestParam("path") String path,
                                           @RequestParam("object") List<MultipartFile> multipartFiles) throws IOException {
        List<MultipartFileAdapter> list = multipartFiles.stream()
                .map(MultipartFileAdapter::new)
                .toList();
        return resourceService.upload(list, new PathResource(path));
    }
}
