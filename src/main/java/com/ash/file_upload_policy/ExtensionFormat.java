package com.ash.file_upload_policy;

import com.ash.file_upload_policy.exception.BusinessException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class ExtensionFormat {

	public static final int MAX_LENGTH = 20;

	private static final Pattern CONSECUTIVE_SEPARATORS = Pattern.compile(".*[._-]{2,}.*");
	private static final Pattern TRAILING_SEPARATOR = Pattern.compile(".*[._-]$");
	private static final Pattern ALLOWED_FORMAT = Pattern.compile("^[a-z0-9]+([._-][a-z0-9]+)*$");

	private ExtensionFormat() {
	}

	public static String normalize(String raw) {
		if (raw == null) {
			return "";
		}
		return raw.trim().toLowerCase();
	}

	public static void validate(String extension) {
		if (extension == null || extension.isBlank()) {
			throw BusinessException.badRequest("확장자를 입력해 주세요.");
		}
		if (extension.startsWith(".")) {
			throw BusinessException.badRequest("맨 앞에 .(점)을 붙일 수 없습니다.");
		}
		if (extension.length() > MAX_LENGTH) {
			throw BusinessException.badRequest("확장자는 최대 " + MAX_LENGTH + "자까지 입력할 수 있습니다.");
		}
		if (CONSECUTIVE_SEPARATORS.matcher(extension).matches()) {
			throw BusinessException.badRequest("'.', '-', '_' 는 연속해서 사용할 수 없습니다.");
		}
		if (TRAILING_SEPARATOR.matcher(extension).matches()) {
			throw BusinessException.badRequest("마지막 글자를 '.', '-', '_' 로 끝낼 수 없습니다.");
		}
		if (!ALLOWED_FORMAT.matcher(extension).matches()) {
			throw BusinessException.badRequest(
					"영문, 숫자, .(점), -(하이픈), _(언더스코어)만 입력할 수 있습니다. (예: sh, exe.txt, mp4)"
			);
		}
	}

	public static List<String> suffixesOf(String filename) {
		String[] parts = filename.split("\\.", -1);
		if (parts.length < 2) {
			throw BusinessException.badRequest("확장자가 없는 파일은 업로드할 수 없습니다.");
		}

		List<String> suffixes = new ArrayList<>();
		for (int i = 1; i < parts.length; i++) {
			if (parts[i].isBlank()) {
				throw BusinessException.badRequest("'.', '-', '_' 는 연속해서 사용할 수 없습니다.");
			}
			StringBuilder compound = new StringBuilder(parts[i]);
			for (int j = i + 1; j < parts.length; j++) {
				compound.append('.').append(parts[j]);
			}
			suffixes.add(compound.toString());
		}
		return suffixes;
	}
}
