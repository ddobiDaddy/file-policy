package com.ash.file_upload_policy.service;

import com.ash.file_upload_policy.AppProperties;
import com.ash.file_upload_policy.ExtensionFormat;
import com.ash.file_upload_policy.entity.ExtensionPolicy;
import com.ash.file_upload_policy.entity.UploadedFile;
import com.ash.file_upload_policy.exception.BusinessException;
import com.ash.file_upload_policy.repository.ExtensionPolicyRepository;
import com.ash.file_upload_policy.repository.UploadedFileRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class FileUploadService {

	private final ExtensionPolicyRepository extensionPolicyRepository;
	private final UploadedFileRepository uploadedFileRepository;
	private final Path uploadDir;

	public FileUploadService(
			ExtensionPolicyRepository extensionPolicyRepository,
			UploadedFileRepository uploadedFileRepository,
			AppProperties appProperties
	) throws IOException {
		this.extensionPolicyRepository = extensionPolicyRepository;
		this.uploadedFileRepository = uploadedFileRepository;
		this.uploadDir = Paths.get(appProperties.uploadDir()).toAbsolutePath().normalize();
		Files.createDirectories(this.uploadDir);
	}

	public UploadedFile upload(MultipartFile file) throws IOException {
		validateMultipart(file);

		String safeOriginalName = Paths.get(file.getOriginalFilename()).getFileName().toString();
		validateFilenameAgainstPolicy(safeOriginalName);

		String storedFilename = UUID.randomUUID() + "_" + safeOriginalName;
		Path destination = resolveInsideUploadDir(storedFilename);

		file.transferTo(destination);
		return uploadedFileRepository.save(UploadedFile.create(
				safeOriginalName,
				storedFilename,
				destination.toString(),
				file.getSize(),
				file.getContentType()
		));
	}

	@Transactional(readOnly = true)
	public DownloadFile download(Long id) throws IOException {
		UploadedFile uploadedFile = uploadedFileRepository.findById(id)
				.orElseThrow(() -> BusinessException.notFound("파일을 찾을 수 없습니다."));

		Path filePath = Paths.get(uploadedFile.getStoredPath()).normalize();
		if (!filePath.startsWith(uploadDir) || !Files.exists(filePath)) {
			throw BusinessException.notFound("저장된 파일을 찾을 수 없습니다.");
		}

		String contentType = uploadedFile.getContentType();
		if (contentType == null || contentType.isBlank()) {
			contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
		}

		return new DownloadFile(
				new UrlResource(filePath.toUri()),
				uploadedFile.getOriginalFilename(),
				contentType
		);
	}

	private void validateMultipart(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw BusinessException.badRequest("업로드할 파일을 선택해 주세요.");
		}
		String originalFilename = file.getOriginalFilename();
		if (originalFilename == null || originalFilename.isBlank()) {
			throw BusinessException.badRequest("파일 이름을 확인할 수 없습니다.");
		}
	}

	private Path resolveInsideUploadDir(String storedFilename) {
		Path destination = uploadDir.resolve(storedFilename).normalize();
		if (!destination.startsWith(uploadDir)) {
			throw BusinessException.badRequest("잘못된 파일 이름입니다.");
		}
		return destination;
	}

	private void validateFilenameAgainstPolicy(String originalFilename) {
		String filename = originalFilename.toLowerCase();

		if (filename.startsWith(".")) {
			throw BusinessException.badRequest("숨김 파일은 업로드할 수 없습니다.");
		}
		if (!filename.contains(".") || filename.endsWith(".")) {
			throw BusinessException.badRequest("확장자가 없는 파일은 업로드할 수 없습니다.");
		}

		List<String> suffixes = ExtensionFormat.suffixesOf(filename);
		for (String suffix : suffixes) {
			ExtensionFormat.validate(suffix);
		}

		rejectIfBlocked(suffixes);
	}

	private void rejectIfBlocked(List<String> suffixes) {
		List<ExtensionPolicy> blockedPolicies = extensionPolicyRepository.findByBlockedTrue();
		for (ExtensionPolicy policy : blockedPolicies) {
			String blocked = policy.getExtension().toLowerCase();
			if (suffixes.contains(blocked)) {
				throw BusinessException.badRequest("차단된 확장자(." + blocked + ") 파일은 업로드할 수 없습니다.");
			}
		}
	}

	public record DownloadFile(Resource resource, String originalFilename, String contentType) {
	}
}
