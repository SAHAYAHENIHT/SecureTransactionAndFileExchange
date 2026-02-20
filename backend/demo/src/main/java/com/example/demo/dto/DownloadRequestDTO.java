package com.example.demo.dto;

import java.util.Date;

public class DownloadRequestDTO {
    private Long id;
    private FileMetadataDTO file;
    private UserDetailsDTO requester;
    private UserDetailsDTO owner;
    private String status;
    private Date requestDate;
    private Date responseDate;
    private String message;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public FileMetadataDTO getFile() { return file; }
    public void setFile(FileMetadataDTO file) { this.file = file; }
    public UserDetailsDTO getRequester() { return requester; }
    public void setRequester(UserDetailsDTO requester) { this.requester = requester; }
    public UserDetailsDTO getOwner() { return owner; }
    public void setOwner(UserDetailsDTO owner) { this.owner = owner; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getRequestDate() { return requestDate; }
    public void setRequestDate(Date requestDate) { this.requestDate = requestDate; }
    public Date getResponseDate() { return responseDate; }
    public void setResponseDate(Date responseDate) { this.responseDate = responseDate; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
