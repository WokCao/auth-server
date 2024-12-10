package com.example.message.controller;

import com.google.cloud.storage.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {
    @Autowired
    private Storage storage;

    private static final String BUCKET_NAME = "seminar-demo-bucket";

    @PostMapping("{conversationId}/upload")
    public ResponseEntity<?> uploadFile(@PathVariable("conversationId") long conversationId, @RequestParam("files") MultipartFile[] files, @RequestHeader("Authorization") String token) {
        List<String> publicUrls = new ArrayList<>();
        try {
            for (MultipartFile file : files) {
                String originalName = Objects.requireNonNull(file.getOriginalFilename());
                String uniqueFilename = conversationId + "/" + System.currentTimeMillis() + "-" + originalName;

                BlobId blobId = BlobId.of(BUCKET_NAME, uniqueFilename);
                BlobInfo blobInfo = BlobInfo.newBuilder(blobId).setAcl(Collections.singletonList(Acl.of(Acl.User.ofAllUsers(), Acl.Role.READER))).build();
                storage.create(blobInfo, file.getBytes());

                String publicUrl = "https://storage.googleapis.com/" + BUCKET_NAME + "/" + uniqueFilename;
                publicUrls.add(publicUrl);
            }
            return ResponseEntity.ok(publicUrls);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Files upload failed: " + e.getMessage());
        }
    }
}
