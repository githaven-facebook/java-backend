package com.facebook.backend.controller;

import com.facebook.backend.dto.response.ApiResponse;
import com.facebook.backend.dto.response.FileUploadResponse;
import com.facebook.backend.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/uploads")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileStorageService fileStorageService;

    @PostMapping("/image")
    public ResponseEntity<ApiResponse<FileUploadResponse>> uploadImage(
            Authentication authentication,
            @RequestParam("file") MultipartFile file) {
        String filename = fileStorageService.storeFile(file);
        String url = "/api/uploads/" + filename;

        FileUploadResponse response = FileUploadResponse.builder()
                .filename(filename)
                .url(url)
                .size(file.getSize())
                .contentType(file.getContentType())
                .build();

        return ResponseEntity.ok(ApiResponse.success("Image uploaded", response));
    }

    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) throws IOException {
        Resource resource = fileStorageService.loadFile(filename);

        String contentType = null;
        try {
            contentType = Files.probeContentType(Paths.get(resource.getFilename()));
        } catch (IOException e) {
            // fall through to default
        }

        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }
}
