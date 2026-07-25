package com.ash.file_upload_policy.controller;

import com.ash.file_upload_policy.ExtensionFormat;
import com.ash.file_upload_policy.entity.ExtensionPolicy;
import com.ash.file_upload_policy.entity.ExtensionType;
import com.ash.file_upload_policy.repository.ExtensionPolicyRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/extensions")
public class ExtensionPolicyController {

	private static final int MAX_CUSTOM_COUNT = 200;

	private final ExtensionPolicyRepository extensionPolicyRepository;

	public ExtensionPolicyController(ExtensionPolicyRepository extensionPolicyRepository) {
		this.extensionPolicyRepository = extensionPolicyRepository;
	}

	@GetMapping
	public List<ExtensionPolicy> findAll() {
		return extensionPolicyRepository.findAllByOrderByIdAsc();
	}

	@PutMapping("/fixed/{id}")
	public ExtensionPolicy updateFixed(@PathVariable Long id, @RequestBody BlockedRequest request) {
		ExtensionPolicy policy = findPolicy(id);
		if (policy.getType() != ExtensionType.FIXED) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "고정 확장자만 변경할 수 있습니다.");
		}

		policy.setBlocked(request.blocked());
		return extensionPolicyRepository.save(policy);
	}

	@PostMapping("/custom")
	public ExtensionPolicy addCustom(@RequestBody ExtensionRequest request) {
		String extension = ExtensionFormat.normalize(request.extension());
		ExtensionFormat.validate(extension);

		if (extensionPolicyRepository.countByType(ExtensionType.CUSTOM) >= MAX_CUSTOM_COUNT) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "커스텀 확장자는 최대 200개까지 등록할 수 있습니다.");
		}

		extensionPolicyRepository.findByExtension(extension).ifPresent(existing -> {
			if (existing.getType() == ExtensionType.FIXED) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "고정 확장자는 등록할 수 없습니다.");
			}
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "이미 등록된 확장자입니다.");
		});

		ExtensionPolicy policy = new ExtensionPolicy();
		policy.setExtension(extension);
		policy.setType(ExtensionType.CUSTOM);
		policy.setBlocked(true);
		return extensionPolicyRepository.save(policy);
	}

	@DeleteMapping("/custom/{id}")
	public void deleteCustom(@PathVariable Long id) {
		ExtensionPolicy policy = findPolicy(id);
		if (policy.getType() != ExtensionType.CUSTOM) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "커스텀 확장자만 삭제할 수 있습니다.");
		}
		extensionPolicyRepository.delete(policy);
	}

	private ExtensionPolicy findPolicy(Long id) {
		return extensionPolicyRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "확장자를 찾을 수 없습니다."));
	}

	public record BlockedRequest(boolean blocked) {
	}

	public record ExtensionRequest(String extension) {
	}
}
