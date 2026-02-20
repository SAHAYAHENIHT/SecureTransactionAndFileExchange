package com.example.demo.dto;

import java.util.Date;

public class FileTransferDTO {
    private String sender;
    private String recipient;
    private String filename;
    private Date transferDate;

    // Getters and setters
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public Date getTransferDate() { return transferDate; }
    public void setTransferDate(Date transferDate) { this.transferDate = transferDate; }
}
