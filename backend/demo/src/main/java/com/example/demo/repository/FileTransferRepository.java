package com.example.demo.repository;

import com.example.demo.entity.FileTransfer;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FileTransferRepository extends JpaRepository<FileTransfer, Long> {
    List<FileTransfer> findBySenderOrRecipient(User sender, User recipient);
    List<FileTransfer> findByRecipient(User recipient);
    List<FileTransfer> findBySender(User sender);
}
