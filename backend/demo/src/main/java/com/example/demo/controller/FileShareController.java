package com.example.demo.controller;

import com.example.demo.service.FileShareService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/files")
public class FileShareController {
    @Autowired
    private FileShareService fileShareService;

    @GetMapping("/shared-with-me")
    public ResponseEntity<?> getFilesSharedWithMe(@RequestParam("username") String username) {
        return fileShareService.getFilesSharedWithMe(username);
    }

    @GetMapping("/shared-by-me")
    public ResponseEntity<?> getFilesSharedByMe(@RequestParam("username") String username) {
        return fileShareService.getFilesSharedByMe(username);
    }
}
