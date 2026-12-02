package com.nefedov.file_storage.web;

import com.nefedov.file_storage.dto.UploadableFile;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@RequiredArgsConstructor
public class MultipartFileAdapter implements UploadableFile {

    private final MultipartFile multipartFile;

    @Override
    public InputStream openStream() throws IOException {
        return multipartFile.getInputStream();
    }

    @Override
    public String originalName() {
        return multipartFile.getOriginalFilename();
    }

    @Override
    public long size() {
        return multipartFile.getSize();
    }

    @Override
    public String contentType() {
        return multipartFile.getContentType();
    }
}
