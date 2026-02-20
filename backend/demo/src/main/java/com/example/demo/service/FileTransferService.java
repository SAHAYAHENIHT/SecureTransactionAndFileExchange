package com.example.demo.service;

import com.example.demo.entity.FileTransfer;
import com.example.demo.entity.User;
import com.example.demo.entity.FileMetadata;
import com.example.demo.repository.FileTransferRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.FileMetadataRepository;
import org.springframework.stereotype.Service;

@Service
public class FileTransferService {
    private final FileTransferRepository fileTransferRepository;
    private final UserRepository userRepository;
    private final FileMetadataRepository fileMetadataRepository;

    public FileTransferService(FileTransferRepository fileTransferRepository, UserRepository userRepository, FileMetadataRepository fileMetadataRepository) {
        this.fileTransferRepository = fileTransferRepository;
        this.userRepository = userRepository;
        this.fileMetadataRepository = fileMetadataRepository;
    }

    public FileTransfer sendUploadedFile(String filename, String sender, String recipient) throws Exception {
        FileMetadata original = fileMetadataRepository.findByFilename(filename);
        if (original == null || !original.getOwner().equals(sender)) {
            throw new Exception("You do not own this file");
        }
        User senderUser = userRepository.findByUsername(sender);
        User recipientUser = userRepository.findByUsername(recipient);
        if (senderUser == null) {
            throw new Exception("Sender user not found: " + sender);
        }
        if (recipientUser == null) {
            throw new Exception("Recipient user not found: " + recipient);
        }
        FileTransfer transfer = new FileTransfer();
        transfer.setSender(senderUser);
        transfer.setRecipient(recipientUser);
        transfer.setFilename(original.getFilename());
        transfer.setTransferDate(new java.util.Date());
        fileTransferRepository.save(transfer);
        return transfer;
    }
}
