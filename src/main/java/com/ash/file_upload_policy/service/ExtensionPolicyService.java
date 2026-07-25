package com.ash.file_upload_policy.service;

import com.ash.file_upload_policy.ExtensionFormat;
import com.ash.file_upload_policy.entity.ExtensionPolicy;
import com.ash.file_upload_policy.entity.ExtensionType;
import com.ash.file_upload_policy.exception.BusinessException;
import com.ash.file_upload_policy.repository.ExtensionPolicyRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ExtensionPolicyService {

	private static final int MAX_CUSTOM_COUNT = 200;

	private final ExtensionPolicyRepository extensionPolicyRepository;

	public ExtensionPolicyService(ExtensionPolicyRepository extensionPolicyRepository) {
		this.extensionPolicyRepository = extensionPolicyRepository;
	}

	@Transactional(readOnly = true)
	public List<ExtensionPolicy> findAll() {
		return extensionPolicyRepository.findAllByOrderByIdAsc();
	}

	public ExtensionPolicy updateFixed(Long id, boolean blocked) {
		ExtensionPolicy policy = findById(id);
		if (policy.getType() != ExtensionType.FIXED) {
			throw BusinessException.badRequest("고정 확장자만 변경할 수 있습니다.");
		}
		policy.setBlocked(blocked);
		return extensionPolicyRepository.save(policy);
	}

	public ExtensionPolicy addCustom(String rawExtension) {
		String extension = ExtensionFormat.normalize(rawExtension);
		ExtensionFormat.validate(extension);
		ensureCustomSlotAvailable();
		ensureExtensionNotRegistered(extension);
		return extensionPolicyRepository.save(ExtensionPolicy.createCustom(extension));
	}

	public void deleteCustom(Long id) {
		ExtensionPolicy policy = findById(id);
		if (policy.getType() != ExtensionType.CUSTOM) {
			throw BusinessException.badRequest("커스텀 확장자만 삭제할 수 있습니다.");
		}
		extensionPolicyRepository.delete(policy);
	}

	private ExtensionPolicy findById(Long id) {
		return extensionPolicyRepository.findById(id)
				.orElseThrow(() -> BusinessException.notFound("확장자를 찾을 수 없습니다."));
	}

	private void ensureCustomSlotAvailable() {
		if (extensionPolicyRepository.countByType(ExtensionType.CUSTOM) >= MAX_CUSTOM_COUNT) {
			throw BusinessException.badRequest("커스텀 확장자는 최대 " + MAX_CUSTOM_COUNT + "개까지 등록할 수 있습니다.");
		}
	}

	private void ensureExtensionNotRegistered(String extension) {
		extensionPolicyRepository.findByExtension(extension).ifPresent(existing -> {
			if (existing.getType() == ExtensionType.FIXED) {
				throw BusinessException.badRequest("고정 확장자는 등록할 수 없습니다.");
			}
			throw BusinessException.badRequest("이미 등록된 확장자입니다.");
		});
	}
}
