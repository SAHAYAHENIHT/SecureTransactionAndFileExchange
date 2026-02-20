package com.example.demo.controller;

import com.example.demo.service.FileShareTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/tokens")
public class FileShareTokenController {
    @Autowired
    private FileShareTokenService fileShareTokenService;

    @GetMapping("/download")
    public ResponseEntity<?> downloadWithToken(@RequestParam("token") String tokenValue) {
        return fileShareTokenService.downloadWithToken(tokenValue);
    }

    @GetMapping("/test")
    public String test() {
        return "ok";
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generateShareToken(@RequestParam("filename") String filename,
                                                @RequestParam("recipient") String recipientUsername,
                                                @RequestParam(value = "minutes", required = false) Integer minutes,
                                                @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return fileShareTokenService.generateShareToken(filename, recipientUsername, minutes, authHeader);
    }
}
