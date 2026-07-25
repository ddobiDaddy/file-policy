package com.ash.file_upload_policy.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "extension_policy")
public class ExtensionPolicy {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 20, unique = true)
	private String extension;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ExtensionType type;

	@Column(nullable = false)
	private boolean blocked;

	public static ExtensionPolicy createCustom(String extension) {
		ExtensionPolicy policy = new ExtensionPolicy();
		policy.extension = extension;
		policy.type = ExtensionType.CUSTOM;
		policy.blocked = true;
		return policy;
	}

	public Long getId() {
		return id;
	}

	public String getExtension() {
		return extension;
	}

	public void setExtension(String extension) {
		this.extension = extension;
	}

	public ExtensionType getType() {
		return type;
	}

	public void setType(ExtensionType type) {
		this.type = type;
	}

	public boolean isBlocked() {
		return blocked;
	}

	public void setBlocked(boolean blocked) {
		this.blocked = blocked;
	}
}
