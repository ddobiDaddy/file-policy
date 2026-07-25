package com.ash.file_upload_policy.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "uploaded_file")
public class UploadedFile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 255)
	private String originalFilename;

	@Column(nullable = false, length = 255)
	private String storedFilename;

	@Column(nullable = false, length = 500)
	private String storedPath;

	@Column(nullable = false)
	private long fileSize;

	@Column(length = 100)
	private String contentType;

	@Column(nullable = false)
	private Instant uploadedAt;

	public static UploadedFile create(
			String originalFilename,
			String storedFilename,
			String storedPath,
			long fileSize,
			String contentType
	) {
		UploadedFile uploadedFile = new UploadedFile();
		uploadedFile.originalFilename = originalFilename;
		uploadedFile.storedFilename = storedFilename;
		uploadedFile.storedPath = storedPath;
		uploadedFile.fileSize = fileSize;
		uploadedFile.contentType = contentType;
		uploadedFile.uploadedAt = Instant.now();
		return uploadedFile;
	}

	public Long getId() {
		return id;
	}

	public String getOriginalFilename() {
		return originalFilename;
	}

	public String getStoredFilename() {
		return storedFilename;
	}

	public String getStoredPath() {
		return storedPath;
	}

	public long getFileSize() {
		return fileSize;
	}

	public String getContentType() {
		return contentType;
	}

	public Instant getUploadedAt() {
		return uploadedAt;
	}
}
