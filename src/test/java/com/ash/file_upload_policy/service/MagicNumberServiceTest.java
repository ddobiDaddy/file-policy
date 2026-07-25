package com.ash.file_upload_policy.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MagicNumberServiceTest {

	private MagicNumberService magicNumberService;

	@BeforeEach
	void setUp() {
		magicNumberService = new MagicNumberService();
	}

	@Test
	void detectsJpeg() {
		assertThat(magicNumberService.detect(new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00}))
				.isEqualTo(MagicType.JPG);
	}

	@Test
	void detectsPng() {
		assertThat(magicNumberService.detect(new byte[] {
				(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
		})).isEqualTo(MagicType.PNG);
	}

	@Test
	void detectsGif() {
		assertThat(magicNumberService.detect("GIF89a..".getBytes())).isEqualTo(MagicType.GIF);
	}

	@Test
	void detectsPdf() {
		assertThat(magicNumberService.detect("%PDF-1.4".getBytes())).isEqualTo(MagicType.PDF);
	}

	@Test
	void detectsZip() {
		assertThat(magicNumberService.detect(new byte[] {'P', 'K', 0x03, 0x04, 0, 0, 0, 0}))
				.isEqualTo(MagicType.ZIP);
	}

	@Test
	void detectsExe() {
		assertThat(magicNumberService.detect(new byte[] {'M', 'Z', 0, 0})).isEqualTo(MagicType.EXE);
	}

	@Test
	void detectsElf() {
		assertThat(magicNumberService.detect(new byte[] {0x7F, 'E', 'L', 'F', 0, 0, 0, 0}))
				.isEqualTo(MagicType.ELF);
	}

	@Test
	void detectsUnknownForPlainText() {
		assertThat(magicNumberService.detect("hello world".getBytes())).isEqualTo(MagicType.UNKNOWN);
	}

	@Test
	void mapsJpegAndJpgToSameType() {
		assertThat(magicNumberService.typeFromExtension("jpg")).isEqualTo(MagicType.JPG);
		assertThat(magicNumberService.typeFromExtension("JPEG")).isEqualTo(MagicType.JPG);
	}

	@Test
	void mapsUnknownExtensionToUnknown() {
		assertThat(magicNumberService.typeFromExtension("txt")).isEqualTo(MagicType.UNKNOWN);
		assertThat(magicNumberService.typeFromExtension("csv")).isEqualTo(MagicType.UNKNOWN);
	}

	@Test
	void mapsDocxAndOfficeOpenXmlToZip() {
		assertThat(magicNumberService.typeFromExtension("docx")).isEqualTo(MagicType.ZIP);
		assertThat(magicNumberService.typeFromExtension("xlsx")).isEqualTo(MagicType.ZIP);
		assertThat(magicNumberService.typeFromExtension("pptx")).isEqualTo(MagicType.ZIP);
		assertThat(magicNumberService.typeFromExtension("jar")).isEqualTo(MagicType.ZIP);
	}
}
