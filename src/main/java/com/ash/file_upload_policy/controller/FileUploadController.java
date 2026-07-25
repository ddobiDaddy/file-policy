package com.ash.file_upload_policy.controller;

import com.ash.file_upload_policy.ExtensionFormat;
import com.ash.file_upload_policy.entity.ExtensionPolicy;
import com.ash.file_upload_policy.entity.UploadedFile;
import com.ash.file_upload_policy.repository.ExtensionPolicyRepository;
import com.ash.file_upload_policy.repository.UploadedFileRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriUtils;

@RestController
@RequestMapping("/uploads")
public class FileUploadController {

	private final ExtensionPolicyRepository extensionPolicyRepository;
	private final UploadedFileRepository uploadedFileRepository;
	private final Path uploadDir;

	public FileUploadController(
			ExtensionPolicyRepository extensionPolicyRepository,
			UploadedFileRepository uploadedFileRepository,
			@Value("${app.upload-dir}") String uploadDir
	) throws IOException {
		this.extensionPolicyRepository = extensionPolicyRepository;
		this.uploadedFileRepository = uploadedFileRepository;
		this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
		Files.createDirectories(this.uploadDir);
	}

	@PostMapping
	public UploadedFile upload(@RequestParam("file") MultipartFile file) throws IOException {
		if (file == null || file.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "업로드할 파일을 선택해 주세요.");
		}

		String originalFilename = file.getOriginalFilename();
		if (originalFilename == null || originalFilename.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "파일 이름을 확인할 수 없습니다.");
		}

		String safeOriginalName = Paths.get(originalFilename).getFileName().toString();
		validateUploadFilename(safeOriginalName);

		String storedFilename = UUID.randomUUID() + "_" + safeOriginalName;
		Path destination = uploadDir.resolve(storedFilename).normalize();
		if (!destination.startsWith(uploadDir)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "잘못된 파일 이름입니다.");
		}

		file.transferTo(destination);
		return uploadedFileRepository.save(UploadedFile.create(
				safeOriginalName,
				storedFilename,
				destination.toString(),
				file.getSize(),
				file.getContentType()
		));
	}

	@GetMapping("/{id}/download")
	public ResponseEntity<Resource> download(@PathVariable Long id) throws IOException {
		UploadedFile uploadedFile = uploadedFileRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "파일을 찾을 수 없습니다."));

		Path filePath = Paths.get(uploadedFile.getStoredPath()).normalize();
		if (!filePath.startsWith(uploadDir) || !Files.exists(filePath)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "저장된 파일을 찾을 수 없습니다.");
		}

		String contentType = uploadedFile.getContentType();
		if (contentType == null || contentType.isBlank()) {
			contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
		}

		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(contentType))
				.header(
						HttpHeaders.CONTENT_DISPOSITION,
						"attachment; filename*=UTF-8''" + UriUtils.encodePath(uploadedFile.getOriginalFilename(), "UTF-8")
				)
				.body(new UrlResource(filePath.toUri()));
	}

	private void validateUploadFilename(String originalFilename) {
		String filename = originalFilename.toLowerCase();

		if (filename.startsWith(".")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "숨김 파일은 업로드할 수 없습니다.");
		}
		if (!filename.contains(".") || filename.endsWith(".")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "확장자가 없는 파일은 업로드할 수 없습니다.");
		}

		List<String> suffixes = ExtensionFormat.suffixesOf(filename);
		for (String suffix : suffixes) {
			ExtensionFormat.validate(suffix);
		}

		List<ExtensionPolicy> blockedPolicies = extensionPolicyRepository.findByBlockedTrue();
		for (ExtensionPolicy policy : blockedPolicies) {
			String blocked = policy.getExtension().toLowerCase();
			if (suffixes.contains(blocked)) {
				throw new ResponseStatusException(
						HttpStatus.BAD_REQUEST,
						"차단된 확장자(." + blocked + ") 파일은 업로드할 수 없습니다."
				);
			}
		}
	}
}
