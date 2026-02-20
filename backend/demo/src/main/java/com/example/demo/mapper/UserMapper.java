package com.example.demo.mapper;

import com.example.demo.entity.User;
import com.example.demo.dto.UserDetailsDTO;
import com.example.demo.dto.FileDTO;
import com.example.demo.dto.TransactionDTO;
import com.example.demo.dto.FileTransferDTO;
import com.example.demo.entity.FileMetadata;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.FileTransfer;
import com.example.demo.dto.FileMetadataDTO;
import com.example.demo.dto.DownloadRequestDTO;
import com.example.demo.dto.FileShareTokenDTO;
import java.util.List;
import java.util.stream.Collectors;

public class UserMapper {
    public static UserDetailsDTO toUserDetailsDTO(User user, List<FileMetadata> files, List<Transaction> transactions, List<FileTransfer> transfers) {
        UserDetailsDTO dto = new UserDetailsDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());
        dto.setBalance(user.getBalance());
        dto.setFiles(files.stream().map(UserMapper::toFileDTO).collect(Collectors.toList()));
        dto.setTransactions(transactions.stream().map(UserMapper::toTransactionDTO).collect(Collectors.toList()));
        dto.setFileTransfers(transfers.stream().map(UserMapper::toFileTransferDTO).collect(Collectors.toList()));
        return dto;
    }
    public static FileDTO toFileDTO(FileMetadata f) {
        FileDTO fdto = new FileDTO();
        fdto.setFilename(f.getFilename());
        fdto.setType(f.getType());
        fdto.setSize(f.getSize());
        return fdto;
    }
    public static TransactionDTO toTransactionDTO(Transaction t) {
        TransactionDTO tdto = new TransactionDTO();
        tdto.setFrom(t.getFromUser().getUsername());
        tdto.setTo(t.getToUser().getUsername());
        tdto.setAmount(t.getAmount());
        return tdto;
    }
    public static FileTransferDTO toFileTransferDTO(FileTransfer ft) {
        FileTransferDTO ftdto = new FileTransferDTO();
        ftdto.setSender(ft.getSender().getUsername());
        ftdto.setRecipient(ft.getRecipient().getUsername());
        ftdto.setFilename(ft.getFilename());
        ftdto.setTransferDate(ft.getTransferDate());
        return ftdto;
    }

    public static FileMetadataDTO toFileMetadataDTO(com.example.demo.entity.FileMetadata f) {
        FileMetadataDTO dto = new FileMetadataDTO();
        dto.setId(f.getId());
        dto.setFilename(f.getFilename());
        dto.setOriginalFilename(f.getOriginalFilename());
        dto.setType(f.getType());
        dto.setSize(f.getSize());
        dto.setPath(f.getPath());
        dto.setOwner(f.getOwner());
        dto.setUploadDate(f.getUploadDate());
        return dto;
    }

    public static DownloadRequestDTO toDownloadRequestDTO(com.example.demo.entity.DownloadRequest dr) {
        DownloadRequestDTO dto = new DownloadRequestDTO();
        dto.setId(dr.getId());
        dto.setFile(toFileMetadataDTO(dr.getFile()));
        dto.setRequester(toUserDetailsDTO(dr.getRequester(), List.of(), List.of(), List.of()));
        dto.setOwner(toUserDetailsDTO(dr.getOwner(), List.of(), List.of(), List.of()));
        dto.setStatus(dr.getStatus().name());
        dto.setRequestDate(dr.getRequestDate());
        dto.setResponseDate(dr.getResponseDate());
        dto.setMessage(dr.getMessage());
        return dto;
    }

    public static FileShareTokenDTO toFileShareTokenDTO(com.example.demo.entity.FileShareToken token) {
        FileShareTokenDTO dto = new FileShareTokenDTO();
        dto.setId(token.getId());
        dto.setToken(token.getToken());
        dto.setFileId(token.getFileId());
        dto.setSharedWithUserId(token.getSharedWithUserId());
        dto.setExpiryTime(token.getExpiryTime());
        dto.setUsed(token.isUsed());
        return dto;
    }
}
