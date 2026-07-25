# File Upload Policy

파일 업로드 정책 관리 프로젝트입니다.

## 기술 스택

- Java 21
- Spring Boot 4.x
- Gradle
- PostgreSQL 17
- Docker Compose
- Vanilla JavaScript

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
|------|-----|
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
- API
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

배포 후 접속 예:

- https://hyundaiwnp.com/file-policy/
- https://hyundaiwnp.com/file-policy/upload.html

## 파일 업로드

1. 정책 관리 화면에서 차단할 확장자를 설정합니다.
2. 파일 업로드 화면으로 이동합니다.
3. 파일을 선택하거나 드래그하여 업로드합니다.

- 차단된 확장자 파일은 사유와 함께 거부됩니다.
- 정상 파일은 `uploads/` 디렉터리에 저장되고, DB에 원본명/저장경로/크기가 기록됩니다.
