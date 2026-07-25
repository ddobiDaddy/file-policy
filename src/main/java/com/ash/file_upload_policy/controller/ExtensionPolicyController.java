package com.ash.file_upload_policy.controller;

import com.ash.file_upload_policy.entity.ExtensionPolicy;
import com.ash.file_upload_policy.service.ExtensionPolicyService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/extensions")
public class ExtensionPolicyController {

	private final ExtensionPolicyService extensionPolicyService;

	public ExtensionPolicyController(ExtensionPolicyService extensionPolicyService) {
		this.extensionPolicyService = extensionPolicyService;
	}

	@GetMapping
	public List<ExtensionPolicy> findAll() {
		return extensionPolicyService.findAll();
	}

	@PutMapping("/fixed/{id}")
	public ExtensionPolicy updateFixed(@PathVariable Long id, @RequestBody BlockedRequest request) {
		return extensionPolicyService.updateFixed(id, request.blocked());
	}

	@PostMapping("/custom")
	public ExtensionPolicy addCustom(@RequestBody ExtensionRequest request) {
		return extensionPolicyService.addCustom(request.extension());
	}

	@DeleteMapping("/custom/{id}")
	public void deleteCustom(@PathVariable Long id) {
		extensionPolicyService.deleteCustom(id);
	}

	public record BlockedRequest(boolean blocked) {
	}

	public record ExtensionRequest(String extension) {
	}
}
