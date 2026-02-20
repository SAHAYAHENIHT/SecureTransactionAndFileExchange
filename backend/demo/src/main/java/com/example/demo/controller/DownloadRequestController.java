package com.example.demo.controller;

import com.example.demo.service.DownloadRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/download-requests")
public class DownloadRequestController {
    @Autowired
    private DownloadRequestService downloadRequestService;

    @GetMapping("/pending")
    public ResponseEntity<?> getDownloadRequests(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        return downloadRequestService.getDownloadRequests(authHeader);
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyDownloadRequests(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        return downloadRequestService.getMyDownloadRequests(authHeader);
    }

    @PostMapping("/request")
    public ResponseEntity<?> requestDownload(@RequestParam("filename") String filename,
                                             @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return downloadRequestService.requestDownload(filename, authHeader);
    }

    @PostMapping("/respond")
    public ResponseEntity<?> respondDownloadRequest(@RequestParam("requestId") Long requestId,
                                                   @RequestParam("approve") boolean approve,
                                                   @RequestParam(value = "minutes", defaultValue = "10") int minutes,
                                                   @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return downloadRequestService.respondDownloadRequest(requestId, approve, minutes, authHeader);
    }
}
