package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.service.PathResource;
import com.nefedov.file_storage.service.ResourceService;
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

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/resource")
public class ResourceController {

    private final ResourceService resourceService;

    @GetMapping
    public ResourceInfo info(@RequestParam String path) {
        return resourceService.info(new PathResource(path));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestParam String path) {
        resourceService.delete(new PathResource(path));
    }

    @GetMapping("/download")
    public ResponseEntity<InputStreamResource> download(
            @RequestParam String path) {
        InputStream inputStream = resourceService.download(new PathResource(path));
        boolean isDirectory = path.endsWith("/");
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

    @PostMapping("/move")
    public ResourceInfo move(@RequestParam String from, @RequestParam String to) {
        return resourceService.move(new PathResource(from), new PathResource(to));
    }

    @GetMapping("/search")
    public List<ResourceInfo> search(@RequestParam String query) {
        return resourceService.search(new PathResource(query));
    }

    @PostMapping
    public Collection<ResourceInfo> upload(@RequestParam("path") String path,
                                           @RequestParam("object") List<MultipartFile> multipartFiles) throws IOException {
        List<MultipartFileAdapter> list = multipartFiles.stream()
                .map(MultipartFileAdapter::new)
                .toList();
        return resourceService.upload(list, new PathResource(path));
    }
}
