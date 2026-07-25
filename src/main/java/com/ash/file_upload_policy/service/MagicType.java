package com.ash.file_upload_policy.service;

public enum MagicType {

	JPG,
	PNG,
	GIF,
	PDF,
	ZIP,
	EXE,
	ELF,
	UNKNOWN;

	public String logValue() {
		return name().toLowerCase();
	}
}
