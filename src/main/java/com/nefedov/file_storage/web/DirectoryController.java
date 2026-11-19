package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.ResourceInfo;
import com.nefedov.file_storage.service.DirectoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/directory")
public class DirectoryController {

    private final DirectoryService directoryService;

    @GetMapping
    public List<ResourceInfo> info(@RequestParam("path") String path) {
        checkIsDirectory(path);
        return directoryService.info(path);
    }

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
