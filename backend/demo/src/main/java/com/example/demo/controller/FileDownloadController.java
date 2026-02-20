package com.example.demo.controller;

import com.example.demo.service.FileDownloadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/files")
public class FileDownloadController {
    @Autowired
    private FileDownloadService fileDownloadService;

    @GetMapping("/download/{filename}")
    public ResponseEntity<?> downloadFile(@PathVariable String filename, HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        return fileDownloadService.downloadFile(filename, authHeader);
    }

    @GetMapping("/view/{filename}")
    public ResponseEntity<?> viewFile(@PathVariable String filename, HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        return fileDownloadService.viewFile(filename, authHeader);
    }
}
