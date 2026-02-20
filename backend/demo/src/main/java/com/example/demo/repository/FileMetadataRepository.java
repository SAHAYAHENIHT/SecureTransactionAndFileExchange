	package com.example.demo.repository;


import com.example.demo.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long> {
	FileMetadata findByFilename(String filename);
	java.util.List<FileMetadata> findByOwner(String owner);
}
