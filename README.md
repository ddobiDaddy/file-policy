# File Upload Policy

파일 확장자 차단 정책을 관리하고, 실제 업로드에 정책을 적용하는 Spring Boot 과제 프로젝트입니다.

## 제출 정보

| 항목 | 내용 |
|------|------|
| 배포 URL | https://hyundaiwnp.com/file-policy/ |
| 업로드 화면 | https://hyundaiwnp.com/file-policy/upload.html |
| 고려사항 | [CONSIDERATIONS.md](./CONSIDERATIONS.md) |
| AI 활용 기록 | [PROMPT_LOG.md](./PROMPT_LOG.md) |
| 남은 한계점 | [LIMITATIONS.md](./LIMITATIONS.md) |
| Release Notes | [RELEASE_NOTES.md](./RELEASE_NOTES.md) |

## 기술 스택

- Java 21
- Spring Boot 4.x
- Gradle
- PostgreSQL 17
- Docker Compose
- Vanilla JavaScript

## Table Schema

### `extension_policy` — 확장자 차단 정책

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| `id` | `BIGSERIAL` | PK | 식별자 |
| `extension` | `VARCHAR(20)` | `NOT NULL`, **UNIQUE** | 확장자 (소문자 정규화) |
| `type` | `VARCHAR` | `NOT NULL` | `FIXED` \| `CUSTOM` |
| `blocked` | `BOOLEAN` | `NOT NULL` | 차단 여부 |

인덱스/제약:

- PRIMARY KEY (`id`)
- UNIQUE (`extension`) — 고정·커스텀 중복 방지

초기 데이터(`data.sql`): 고정 확장자 7개 (`bat`, `cmd`, `com`, `cpl`, `exe`, `scr`, `js`), `blocked = false`, `ON CONFLICT DO NOTHING`.

### `uploaded_file` — 업로드 메타데이터

| 컬럼 | 타입 | 제약 | 설명 |
|------|------|------|------|
| `id` | `BIGSERIAL` | PK | 식별자 |
| `original_filename` | `VARCHAR(255)` | `NOT NULL` | 원본 파일명 |
| `stored_filename` | `VARCHAR(255)` | `NOT NULL` | 디스크 저장명 (`UUID_원본`) |
| `stored_path` | `VARCHAR(500)` | `NOT NULL` | 절대/정규화 경로 |
| `file_size` | `BIGINT` | `NOT NULL` | 바이트 크기 |
| `content_type` | `VARCHAR(100)` | nullable | 클라이언트가 보낸 MIME (차단 근거로 사용하지 않음) |
| `uploaded_at` | `TIMESTAMP` | `NOT NULL` | 업로드 시각 |

실제 파일은 DB가 아니라 `uploads/` 디렉터리에 저장됩니다 (`.gitignore` 대상).

스키마는 JPA `ddl-auto: update`로 애플리케이션 기동 시 맞춰집니다.

## 프로젝트 실행 방법

1. Docker로 PostgreSQL을 실행합니다.
2. Spring Boot 애플리케이션을 실행합니다.

## Docker 실행 방법

프로젝트 루트에서 아래 명령을 실행합니다.

```bash
docker compose up -d
```

컨테이너 중지:

```bash
docker compose down
```

데이터 볼륨까지 삭제하려면:

```bash
docker compose down -v
```

## PostgreSQL 접속 정보

| 항목 | 값 |
|------|------|
| Host | `localhost` |
| Port | `5432` |
| Database | `file_upload_policy` |
| Username | `postgres` |
| Password | `postgres` |
| Container | `file-upload-postgres` |

## Spring Boot 실행 방법

PostgreSQL 컨테이너가 기동된 상태에서 프로젝트 루트에서 실행합니다.

```bash
./gradlew bootRun
```

Windows:

```bash
gradlew.bat bootRun
```

실행 후 브라우저에서 접속합니다.

- 정책 관리: http://localhost:9999/file-policy/
- 파일 업로드: http://localhost:9999/file-policy/upload.html

### API

- `GET /file-policy/extensions` — 전체 조회
- `PUT /file-policy/extensions/fixed/{id}` — 고정 확장자 차단 여부 변경
- `POST /file-policy/extensions/custom` — 커스텀 확장자 추가
- `DELETE /file-policy/extensions/custom/{id}` — 커스텀 확장자 삭제
- `POST /file-policy/uploads` — 파일 업로드
- `GET /file-policy/uploads/{id}/download` — 업로드 파일 다운로드

## Nginx 경로 분리 (HTTPS)

기존 도메인 HTTPS(443)에 경로만 추가할 때 예시입니다.

```nginx
location /file-policy/ {
    proxy_pass http://127.0.0.1:9999/file-policy/;
    proxy_set_header Host $host;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
    client_max_body_size 20m;
}
```

## 파일 업로드

1. 정책 관리 화면에서 차단할 확장자를 설정합니다.
2. 파일 업로드 화면으로 이동합니다.
3. 파일을 선택하거나 드래그하여 업로드합니다.

- 차단된 확장자 파일은 사유와 함께 거부됩니다.
- 정상 파일은 `uploads/` 디렉터리에 저장되고, DB에 원본명/저장경로/크기가 기록됩니다.
