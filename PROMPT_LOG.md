# AI 활용 기록 (PROMPT_LOG)

과제 개발 중 Cursor(코딩 에이전트)를 사용한 기록이다.  
프롬프트 전문 붙여넣기보다 **의도 → 결과 → 재질문/수정**이 보이도록 시간순으로 요약했다.

도구: **Cursor Agent (Composer)**  
대화 참고: [과제 구현 세션](dc8c7b99-3d34-4e7c-b30c-849147c5f2f7)

---

## 1. 프롬프트 / 입력 기록 (시간순)

### 1) 개발환경만 구성 (기능 금지)

- **의도**: Docker Compose PostgreSQL + `application.yml` + `.gitignore` + README만. Entity/API 금지.
- **AI에게**: 스택·금지 목록·해야 할 작업을 체크리스트로 고정.
- **결과**: `docker-compose.yml`, DB 연결 yml, README 초안.
- **배운 점**: “하지 말 것”을 먼저 쓰면 과도한 스캐폴딩이 줄어든다.

### 2) DB 기준 최소 도메인 (Entity → GET → 화면)

- **의도**: Mock UI 대신 DB를 SoT로. Service 없이 Controller → Repository.
- **AI에게**: Entity 필드, 고정 7개 시드, GET 1개, 화면 조회만.
- **결과**: `ExtensionPolicy`, `data.sql`, 목록 표시.
- **재조정**: 나중에 업로드 검증이 커지면 Service 분리하기로 명시해 두었다.

### 3) 정책 관리 화면 최소 구현 (고정 체크 / 커스텀 CRUD)

- **의도**: 과제 A 범위. 과설계 금지, Vanilla JS.
- **AI에게**: 역할·원칙·API 스펙·검증 규칙을 한 프롬프트에 묶음.
- **결과**: PUT/POST/DELETE, 중복·20자·200개, UI 체크/태그.
- **고쳐 쓴 것**: AI가 버튼을 잠깐 “서버로만 보내기” 테스트 모드로 둔 적 있음 → 과제 UX에 맞게 클라이언트 선검증 + disable 복구.

### 4) 확장자 입력 UX 다듬기

- **의도**: 잘못된 입력은 **보이되 제출은 막고**, 중복은 목록 하이라이트.
- **AI에게**: “입력값은 유지하고 검증만”, 메시지 문구 통일.
- **결과**: `is-invalid` / duplicate hint, 고정·커스텀 매칭 강조.
- **버린 것**: 입력 중 자동 trim으로 커서를 흔드는 방식(사용성 나쁨).

### 5) 실제 파일 업로드 (과제 B)

- **의도**: 정책이 업로드에서 **강제**되어야 함. 저장 방식은 단순하게.
- **AI에게**: Multipart, 차단 시 사유, 성공 시 저장, 다운로드.
- **결과**: `UploadedFile`, `/uploads`, drag&drop UI, UUID 저장명.
- **본인이 잡은 이슈**: 이중 확장자(`exe.txt`)·숨김 파일·경로 traversal은 명세에 없더라도 서버에서 막도록 요구/확인.

### 6) 배포 (포트·경로 프록시)

- **의도**: 기존 `hyundaiwnp.com` 80/443 사용 중 → 서브도메인 대신 path.
- **AI에게**: `9999` + `context-path: /file-policy` + Nginx `location` 예시.
- **결과**: 프론트 `BASE_PATH` 정렬, README 배포 절.
- **주의**: context-path와 정적 자원 경로를 어긋내면 404 — AI 제안 후 브라우저로 확인.

### 7) 동작 유지 리팩토링

- **의도**: 기능/API/UI/스키마 변경 없이 구조만.
- **AI에게**: Controller는 요청·응답, 검증은 Service, 예외 통일, DRY.
- **결과**: `ExtensionPolicyService`, `FileUploadService`, `BusinessException`.
- **그대로 쓴 것**: 메서드 분리·상수화.
- **제한한 것**: 디자인 패턴·클래스 폭증 금지 조건을 프롬프트에 다시 넣음.

### 8) 제출 문서·스키마·Git

- **의도**: `CONSIDERATIONS.md`, `PROMPT_LOG.md`, README 스키마, 커밋.
- **AI에게**: 과제 전문을 주고 “필요한 것” 대조 후 문서 작성·커밋 요청.

---

## 2. 스킬 / 플러그인 / 도구 사용

| 도구 | 어디에 / 왜 |
|------|-------------|
| **Cursor Agent** | 단계별 구현·리팩토링·문서 초안. 작업을 쪼개 지시할 때 사용 |
| **Cursor IDE / Spring Boot Tools** | `application.yml` deprecation·unknown property 경고 확인 |
| **Docker Compose** | 로컬 PostgreSQL 17 기동 |
| **Gradle (`bootRun` / `compileJava`)** | 빌드·기동 검증 |
| **Nginx (서버)** | `/file-policy/` → `127.0.0.1:9999` 경로 프록시 |
| **Git** | 소스만 커밋 (`uploads/`, `build/` 제외) |
| **브라우저 수동 테스트** | 정책 체크·이중 확장자 업로드·배포 URL 확인 (자동 E2E 없음) |

사용하지 않은 것: 별도 Cursor Skill 파일, MCP 서버, 외부 LLM API 직접 호출.

---

## 3. 판단 근거 회고

### 그대로 쓴 것
- Controller → Repository로 시작 → 업로드 복잡도가 오른 뒤 Service 분리.
- DB를 SoT로 두고 화면은 API 결과만 렌더.
- 저장 파일명 `UUID_원본`, upload-dir 밖 경로 거부.

### 고쳐 쓴 것
- AI가 제안한 “클라이언트 검증 끄고 서버만” 실험 코드 → 과제 UX에 맞게 복구.
- `server.error.include-message` → Spring Boot 4의 `spring.web.error.include-message`.
- 커스텀 `app.upload-dir` → `@ConfigurationProperties`로 IDE 경고 제거.
- 배포 계정 정보가 들어 있던 yml → Git에는 docker-compose 기본값만 커밋.

### 버린 것
- 초기에 Service/DTO/인터페이스를 미리 깔자는 방향 (과제 원칙과 충돌).
- MIME/매직 넘버로 차단 (범위·오탐; CONSIDERATIONS에 제외 근거 명시).
- 최근 업로드 목록 UI (요구에 없고 관리 표면만 넓어짐).

### AI가 놓치거나 틀려 내가 잡은 것
1. **이중 확장자**: 단순 `lastIndexOf('.')`만으로는 `file.exe.txt` 우회 가능 → suffix 조합 검사.
2. **context-path ↔ 프론트 BASE_PATH** 불일치 시 정적/API 깨짐 → 배포 전 맞춤.
3. **Git에 서버 DB 비밀번호**가 들어가지 않도록 yml 정리.
4. “최소 구현”과 “보안 고려 문서화”를 동시에 요구하는 과제 특성상, **구현하지 않은 항목도 근거를 남기는 것**이 점수에 중요 → CONSIDERATIONS에 제외 사유를 명시.

### 활용 방식 요약
AI에게 **한 번에 전체 앱**을 시키지 않고,  
환경 → 정책 CRUD → UX → 업로드 → 배포 → 리팩토링 → 문서  
순으로 **경계를 프롬프트에 고정**한 뒤, 브라우저·컴파일로 검증하고 필요한만 다시 물었다.
