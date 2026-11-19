package com.nefedov.file_storage.dto;

import java.io.IOException;
import java.io.InputStream;

public interface UploadableFile {
    InputStream openStream() throws IOException;
    String originalName();
    long size();
    String contentType();
}
