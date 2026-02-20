// ...existing code...
package com.example.demo.repository;

import com.example.demo.entity.DownloadRequest;
import com.example.demo.entity.FileMetadata;
import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DownloadRequestRepository extends JpaRepository<DownloadRequest, Long> {
    List<DownloadRequest> findByOwnerAndStatus(User owner, DownloadRequest.Status status);
    List<DownloadRequest> findByRequester(User requester);
    List<DownloadRequest> findByFileAndRequester(FileMetadata file, User requester);
}
