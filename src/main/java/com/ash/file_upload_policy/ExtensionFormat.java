package com.ash.file_upload_policy;

import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * 확장자 형식 규칙.
 * 커스텀 등록과 업로드 검사에서 동일하게 사용한다.
 */
public final class ExtensionFormat {

	public static final int MAX_LENGTH = 20;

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
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "확장자를 입력해 주세요.");
		}
		if (extension.startsWith(".")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "맨 앞에 .(점)을 붙일 수 없습니다.");
		}
		if (extension.length() > MAX_LENGTH) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "확장자는 최대 20자까지 입력할 수 있습니다.");
		}
		if (extension.matches(".*[._-]{2,}.*")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'.', '-', '_' 는 연속해서 사용할 수 없습니다.");
		}
		if (extension.matches(".*[._-]$")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "마지막 글자를 '.', '-', '_' 로 끝낼 수 없습니다.");
		}
		if (!extension.matches("^[a-z0-9]+([._-][a-z0-9]+)*$")) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"영문, 숫자, .(점), -(하이픈), _(언더스코어)만 입력할 수 있습니다. (예: sh, exe.txt, mp4)"
			);
		}
	}

	/**
	 * file.exe.txt → [exe.txt, txt]
	 * 빈 구간(..)이 있으면 예외를 던진다.
	 */
	public static List<String> suffixesOf(String filename) {
		String[] parts = filename.split("\\.", -1);
		if (parts.length < 2) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "확장자가 없는 파일은 업로드할 수 없습니다.");
		}

		List<String> suffixes = new ArrayList<>();
		for (int i = 1; i < parts.length; i++) {
			if (parts[i].isBlank()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'.', '-', '_' 는 연속해서 사용할 수 없습니다.");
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
