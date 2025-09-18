# 인증 API 명세

> **Base Path**: `/auth`

## API 목록

### 1.1 OAuth 리다이렉트 URL 조회

```http
GET /auth/redirect-slack?center={center}
```

**파라미터**:

- `center` (string): 센터 코드 (`build` | `launch`)

**응답**: `303 See Other` - Slack OAuth URL로 리다이렉트

---

### 1.2 OAuth 로그인

```http
GET /auth/login?code={code}
```

**파라미터**:

- `code` (string): Slack OAuth 인증 코드

**응답**:

```json
{
  "status": "SUCCESS",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "isFirst": true,
    "clientDeviceId": "uuid-string"
  }
}
```

**쿠키**: `rtk` (Refresh Token, HttpOnly)

---

### 1.3 추가 정보 기입 (팀 설정)

```http
PUT /auth/enroll/team
Authorization: Bearer {accessToken}
```

**요청**:

```json
{
  "name": "백엔드팀"
}
```

**응답**:

```json
{
  "status": "SUCCESS"
}
```

---

### 1.4 로그아웃

```http
POST /auth/logout
Authorization: Bearer {accessToken}
```

**요청**:

```json
{
  "clientDeviceId": "uuid-string"
}
```

**응답**:

```json
{
  "status": "SUCCESS"
}
```

---

### 1.5 Access Token 재발급

```http
POST /auth/reissue
```

**요청**:

```json
{
  "clientDeviceId": "uuid-string"
}
```

**응답**:

```json
{
  "status": "SUCCESS",
  "data": {
    "accessToken": "new-access-token",
    "refreshToken": "new-refresh-token"
  }
}
```
