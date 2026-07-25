package com.ash.file_upload_policy.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MagicNumberService {

	private static final int HEADER_SIZE = 8;

	private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
	private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
	private static final byte[] GIF87A = {'G', 'I', 'F', '8', '7', 'a'};
	private static final byte[] GIF89A = {'G', 'I', 'F', '8', '9', 'a'};
	private static final byte[] PDF = {'%', 'P', 'D', 'F'};
	private static final byte[] ZIP = {'P', 'K', 0x03, 0x04};
	private static final byte[] ZIP_EMPTY = {'P', 'K', 0x05, 0x06};
	private static final byte[] ZIP_SPANNED = {'P', 'K', 0x07, 0x08};
	private static final byte[] EXE = {'M', 'Z'};
	private static final byte[] ELF = {0x7F, 'E', 'L', 'F'};

	public MagicType detect(MultipartFile file) throws IOException {
		try (InputStream inputStream = file.getInputStream()) {
			return detect(inputStream.readNBytes(HEADER_SIZE));
		}
	}

	public MagicType detect(byte[] header) {
		if (header == null || header.length == 0) {
			return MagicType.UNKNOWN;
		}
		if (startsWith(header, JPEG)) {
			return MagicType.JPG;
		}
		if (startsWith(header, PNG)) {
			return MagicType.PNG;
		}
		if (startsWith(header, GIF87A) || startsWith(header, GIF89A)) {
			return MagicType.GIF;
		}
		if (startsWith(header, PDF)) {
			return MagicType.PDF;
		}
		if (startsWith(header, ZIP) || startsWith(header, ZIP_EMPTY) || startsWith(header, ZIP_SPANNED)) {
			return MagicType.ZIP;
		}
		if (startsWith(header, EXE)) {
			return MagicType.EXE;
		}
		if (startsWith(header, ELF)) {
			return MagicType.ELF;
		}
		return MagicType.UNKNOWN;
	}

	public MagicType typeFromExtension(String extension) {
		if (extension == null || extension.isBlank()) {
			return MagicType.UNKNOWN;
		}
		return switch (extension.toLowerCase()) {
			case "jpg", "jpeg" -> MagicType.JPG;
			case "png" -> MagicType.PNG;
			case "gif" -> MagicType.GIF;
			case "pdf" -> MagicType.PDF;
			// OOXML / OpenDocument / JAR 등은 ZIP(PK) 컨테이너다.
			case "zip", "docx", "xlsx", "pptx", "odt", "ods", "odp", "jar", "war", "apk" -> MagicType.ZIP;
			case "exe" -> MagicType.EXE;
			case "elf" -> MagicType.ELF;
			default -> MagicType.UNKNOWN;
		};
	}

	private static boolean startsWith(byte[] header, byte[] signature) {
		if (header.length < signature.length) {
			return false;
		}
		return Arrays.equals(header, 0, signature.length, signature, 0, signature.length);
	}
}
