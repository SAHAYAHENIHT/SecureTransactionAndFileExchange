package com.example.demo.dto;

import java.util.List;

public class UserDetailsDTO {
    private Long id;
    private String username;
    private String role;
    private String status;
    private Double balance;
    private List<FileDTO> files;
    private List<TransactionDTO> transactions;
    private List<FileTransferDTO> fileTransfers;

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getBalance() { return balance; }
    public void setBalance(Double balance) { this.balance = balance; }
    public List<FileDTO> getFiles() { return files; }
    public void setFiles(List<FileDTO> files) { this.files = files; }
    public List<TransactionDTO> getTransactions() { return transactions; }
    public void setTransactions(List<TransactionDTO> transactions) { this.transactions = transactions; }
    public List<FileTransferDTO> getFileTransfers() { return fileTransfers; }
    public void setFileTransfers(List<FileTransferDTO> fileTransfers) { this.fileTransfers = fileTransfers; }
}
