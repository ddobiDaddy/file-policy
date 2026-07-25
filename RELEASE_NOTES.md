# Release Notes

프로젝트: **file-upload-policy** (`0.0.1-SNAPSHOT`)  
저장소: https://github.com/ddobiDaddy/file-policy  
배포: https://hyundaiwnp.com/file-policy/

---

## [0.2.0] — 2026-07-25

### Added
- **Magic Number 검증** (`MagicNumberService`, `MagicType`)
  - 확장자 차단 정책 통과 후 파일 헤더로 실제 형식 판별
  - 지원: `jpg`/`jpeg`, `png`, `gif`, `pdf`, `zip`, `exe`, `elf`
  - 판별 불가(txt, csv 등) → `UNKNOWN` — 확장자 정책만 통과 시 허용
  - 확장자↔형식 불일치 시 사용자 메시지:  
    `파일 확장자와 실제 파일 형식이 일치하지 않아 업로드할 수 없습니다.`
  - 서버 로그: `filename`, `extension`, `magicType`, `result`, `reason`
- **한계점 문서** [LIMITATIONS.md](./LIMITATIONS.md)
- Magic Number 단위 테스트 (`MagicNumberServiceTest`)

### Changed
- 업로드 흐름: **정책 검사 → Magic Number 검사 → 저장** (`FileUploadService`)
- 확장자 차단 시 사용자 메시지: `차단된 확장자입니다.`
- [CONSIDERATIONS.md](./CONSIDERATIONS.md) — Magic Number를 “제한적 구현”으로 갱신
- [README.md](./README.md) — 한계점 문서 링크 추가

### Security
- 확장자만 바꾼 위장 파일(예: EXE를 `.jpg`로 업로드) 서버에서 차단
- 사용자 응답에 Magic Number/내부 판별 정보 미노출

---

## [0.1.0] — 2026-07-25

### Added
- 확장자 차단 정책 관리
  - 고정 확장자 7종 (`bat`, `cmd`, `com`, `cpl`, `exe`, `scr`, `js`) — 기본 unchecked, DB 저장
  - 커스텀 확장자 추가/삭제 (최대 20자, 200개, 중복 방지)
- 실제 파일 업로드·다운로드
  - 정책이 업로드에 강제 적용
  - 저장: `uploads/` + `UUID_원본파일명`
  - Path traversal 완화 (`getFileName`, upload-dir 하위 검증)
- 이중 확장자·대소문자·숨김 파일·확장자 없음 등 기본 파일명 검증 (`ExtensionFormat`)
- API
  - `GET/PUT/POST/DELETE /file-policy/extensions...`
  - `POST /file-policy/uploads`, `GET /file-policy/uploads/{id}/download`
- Docker Compose PostgreSQL 17, 시드 `data.sql`
- 배포용 `context-path: /file-policy`, 포트 `9999`
- 문서
  - [README.md](./README.md) — 실행 방법, **table schema**
  - [CONSIDERATIONS.md](./CONSIDERATIONS.md)
  - [PROMPT_LOG.md](./PROMPT_LOG.md)
- 구조 정리: Controller / Service / `BusinessException` 분리

---

## 알려진 이슈 (현재 버전)

상세는 [LIMITATIONS.md](./LIMITATIONS.md) 참고.

- 중간 이중 확장자(`malware.exe.jpg`) 정책 매칭 한계
- ZIP 시그니처와 docx/jar 등 혼동 가능
- 폴리글랏·AV 스캔 미지원
- 긴 파일명 사전 검증·용량 초과 UX 미흡

---

## 문서 인덱스

| 문서 | 설명 |
|------|------|
| [README.md](./README.md) | 실행·스키마·배포 URL |
| [CONSIDERATIONS.md](./CONSIDERATIONS.md) | 기획/보안 판단 근거 |
| [PROMPT_LOG.md](./PROMPT_LOG.md) | AI 활용 기록 |
| [LIMITATIONS.md](./LIMITATIONS.md) | 남은 한계점 |
| [RELEASE_NOTES.md](./RELEASE_NOTES.md) | 본 문서 |
