package com.ash.file_upload_policy.repository;

import com.ash.file_upload_policy.entity.UploadedFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UploadedFileRepository extends JpaRepository<UploadedFile, Long> {
}
