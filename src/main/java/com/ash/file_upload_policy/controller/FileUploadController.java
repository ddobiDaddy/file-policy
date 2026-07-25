package com.ash.file_upload_policy.controller;

import com.ash.file_upload_policy.entity.UploadedFile;
import com.ash.file_upload_policy.service.FileUploadService;
import com.ash.file_upload_policy.service.FileUploadService.DownloadFile;
import java.io.IOException;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

@RestController
@RequestMapping("/uploads")
public class FileUploadController {

	private final FileUploadService fileUploadService;

	public FileUploadController(FileUploadService fileUploadService) {
		this.fileUploadService = fileUploadService;
	}

	@PostMapping
	public UploadedFile upload(@RequestParam("file") MultipartFile file) throws IOException {
		return fileUploadService.upload(file);
	}

	@GetMapping("/{id}/download")
	public ResponseEntity<Resource> download(@PathVariable Long id) throws IOException {
		DownloadFile downloadFile = fileUploadService.download(id);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(downloadFile.contentType()))
				.header(
						HttpHeaders.CONTENT_DISPOSITION,
						"attachment; filename*=UTF-8''" + UriUtils.encodePath(downloadFile.originalFilename(), "UTF-8")
				)
				.body(downloadFile.resource());
	}
}
