# BuildLaunchReserve API 명세서

## 프로젝트 개요

**BuildLaunchReserve**는 네이버 클라우드 플랫폼의 빌드센터와 론치센터의 회의실, 장비 등 공용 자원을 효율적으로 예약하고 관리하는 시스템입니다.

### 시스템 아키텍처

- **백엔드**: Spring Boot 3.x, JPA/QueryDSL, Redis
- **인증**: Slack OAuth 2.0 + JWT
- **데이터베이스**: MySQL (Flyway 마이그레이션)
- **동시성 제어**: Redisson 분산 락
- **알림**: AWS SNS, Slack API

---

## 도메인 모델

### 핵심 엔티티

- **Member**: 센터 소속 멤버 정보
- **Center**: 빌드센터/론치센터 구분
- **Team**: 센터 내 팀 구조
- **Thing**: 예약 가능한 자원 (회의실, 장비 등)
- **Policy**: 예약 정책 (시간, 규칙 등)
- **Reservation**: 예약 정보 및 대기열
- **VacancyAlarm**: 빈자리 알림 설정

---

## API 엔드포인트

## 1. 인증 도메인 (Auth)

> 🏷️ **Tag**: `회원 인증과 인가`  
> 📍 **Base Path**: `/auth`

### 1.1 OAuth 리다이렉트 URL 조회

```http
GET /auth/redirect-slack?center={center}
```

**설명**: 센터별 Slack OAuth 리다이렉트 URL 생성

**요청 파라미터**:

- `center` (string, required): 센터 코드 (`build` | `launch`)

**응답**:

- Status: `303 See Other`
- Location Header: Slack OAuth URL

---

### 1.2 OAuth 로그인

```http
GET /auth/login?code={code}
```

**설명**: Slack OAuth 인증 코드로 로그인 처리

**요청 파라미터**:

- `code` (string, required): Slack OAuth 인증 코드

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

**쿠키 설정**:

- `rtk`: Refresh Token (HttpOnly, Secure, SameSite=None)

---

### 1.3 추가 정보 기입 (팀 설정)

```http
PUT /auth/enroll/team
```

**설명**: 최초 가입 시 팀 정보 설정

**요청 헤더**:

- `Authorization: Bearer {accessToken}`

**요청 바디**:

```json
{
  "name": "팀명"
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
```

**요청 헤더**:

- `Authorization: Bearer {accessToken}`

**요청 바디**:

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

**설명**: Refresh Token으로 Access Token 갱신

**요청 바디**:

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

---

## 2. 멤버 도메인 (Member)

> 🏷️ **Tag**: `마이페이지 관리`  
> 📍 **Base Path**: `/member`

### 2.1 멤버 정보 조회

```http
GET /member/info
```

**요청 헤더**:

- `Authorization: Bearer {accessToken}`

**응답**:

```json
{
  "status": "SUCCESS",
  "data": {
    "nickname": "홍길동",
    "email": "hong@example.com",
    "centerName": "빌드센터",
    "teamName": "백엔드팀",
    "profileImageUrl": "https://example.com/profile.jpg"
  }
}
```

---

### 2.2 멤버 정보 수정

```http
PUT /member/info
```

**요청 헤더**:

- `Authorization: Bearer {accessToken}`

**요청 바디**:

```json
{
  "nickname": "새로운닉네임",
  "teamId": 1
}
```

**응답**:

```json
{
  "status": "SUCCESS"
}
```

---

### 2.3 마이페이지 조회

```http
GET /member/mypage
```

**요청 헤더**:

- `Authorization: Bearer {accessToken}`

**응답**:

```json
{
  "status": "SUCCESS",
  "data": {
    "memberInfo": {
      "nickname": "홍길동",
      "email": "hong@example.com",
      "centerName": "빌드센터",
      "teamName": "백엔드팀"
    },
    "upcomingReservations": [
      {
        "thingName": "회의실A",
        "reservationDate": "2024-01-15",
        "startTime": "14:00",
        "endTime": "15:00",
        "status": "COMPLETE"
      }
    ],
    "monthlyReservations": [
      {
        "thingName": "회의실B",
        "reservationDate": "2024-01-10",
        "startTime": "10:00",
        "endTime": "11:00",
        "status": "COMPLETE"
      }
    ]
  }
}
```

---

## 3. 예약 도메인 (Reserve)

> 🏷️ **Tag**: `예약 관련`  
> 📍 **Base Path**: `/reserve`

### 3.1 예약 현황 조회

```http
GET /reserve/{thingId}?year={year}&month={month}&day={day}&anonymous={anonymous}
```

**설명**: 특정 자원의 일별 예약 현황 조회

**경로 파라미터**:

- `thingId` (long, required): 예약 대상 ID

**쿼리 파라미터**:

- `year` (int, required): 년도
- `month` (int, required): 월
- `day` (int, required): 일
- `anonymous` (boolean, optional): 익명 조회 여부 (기본값: false)

**응답 (기명 조회)**:

```json
{
  "status": "SUCCESS",
  "data": {
    "thingId": 1,
    "date": "2024-01-15",
    "reservedDtoList": [
      {
        "nickname": "홍길동",
        "profileImageUrl": "https://example.com/profile.jpg",
        "startTime": "14:00:00",
        "endTime": "15:00:00"
      }
    ],
    "waitDtoList": [
      {
        "nickname": "김철수",
        "profileImageUrl": "https://example.com/profile2.jpg",
        "startTime": "15:00:00",
        "endTime": "16:00:00"
      }
    ]
  }
}
```

**응답 (익명 조회)**:

```json
{
  "status": "SUCCESS",
  "data": {
    "thingId": 1,
    "date": "2024-01-15",
    "reservedCount": 2,
    "waitCount": 1,
    "timeSlots": [
      {
        "startTime": "09:00:00",
        "endTime": "10:00:00",
        "status": "AVAILABLE"
      },
      {
        "startTime": "14:00:00",
        "endTime": "15:00:00",
        "status": "RESERVED"
      }
    ]
  }
}
```

---

### 3.2 예약 생성

```http
POST /reserve/{thingId}
```

**설명**: 자원 예약 신청 (분산 락 적용)

**경로 파라미터**:

- `thingId` (long, required): 예약 대상 ID

**요청 헤더**:

- `Authorization: Bearer {accessToken}`

**요청 바디**:

```json
{
  "reserveDate": "2024-01-15",
  "startTime": "14:00:00",
  "endTime": "15:00:00"
}
```

**응답**:

```json
{
  "status": "SUCCESS",
  "data": {
    "reservationId": 123,
    "status": "COMPLETE",
    "waitPriority": null,
    "message": "예약이 완료되었습니다."
  }
}
```

**대기열 응답**:

```json
{
  "status": "SUCCESS",
  "data": {
    "reservationId": 124,
    "status": "WAIT",
    "waitPriority": "FIRST",
    "message": "현재 대기 순서는 1번입니다."
  }
}
```

---

### 3.3 예약 취소

```http
DELETE /reserve/{thingId}/cancel
```

**경로 파라미터**:

- `thingId` (long, required): 예약 대상 ID

**요청 헤더**:

- `Authorization: Bearer {accessToken}`

**요청 바디**:

```json
{
  "reservationDate": "2024-01-15",
  "startTime": "14:00:00",
  "endTime": "15:00:00"
}
```

**응답**:

```json
{
  "status": "SUCCESS"
}
```

---

## 4. 예약 대상 도메인 (Thing)

> 🏷️ **Tag**: `예약대상 관련`  
> 📍 **Base Path**: `/thing`

### 4.1 예약 대상 상세 정보 조회

```http
GET /thing/{thingId}
```

**경로 파라미터**:

- `thingId` (long, required): 예약 대상 ID

**응답**:

```json
{
  "status": "SUCCESS",
  "data": {
    "id": 1,
    "name": "회의실A",
    "description": "10인용 회의실입니다.",
    "imageUrl": "https://example.com/room-a.jpg",
    "status": "ACTIVE"
  }
}
```

---

### 4.2 예약 정책 조회

```http
GET /thing/policy/{thingId}
```

**경로 파라미터**:

- `thingId` (long, required): 예약 대상 ID

**응답**:

```json
{
  "status": "SUCCESS",
  "data": {
    "policyId": 1,
    "availStartTime": "09:00:00",
    "availEndTime": "18:00:00",
    "availDayCode": "WEEKDAYS",
    "availDayLabel": "평일",
    "availReserveDayBefore": 7,
    "intervalMin": 60,
    "availCountPerDay": 8
  }
}
```

---

### 4.3 예약 대상 목록 조회

```http
GET /thing
```

**응답**:

```json
{
  "status": "SUCCESS",
  "data": [
    {
      "id": 1,
      "name": "회의실A",
      "description": "10인용 회의실",
      "imageUrl": "https://example.com/room-a.jpg",
      "status": "ACTIVE"
    },
    {
      "id": 2,
      "name": "프로젝터",
      "description": "4K 프로젝터",
      "imageUrl": "https://example.com/projector.jpg",
      "status": "ACTIVE"
    }
  ]
}
```

---

### 4.4 현재 이용 가능 상태 조회

```http
GET /thing/{thingId}/status
```

**경로 파라미터**:

- `thingId` (long, required): 예약 대상 ID

**응답**:

```json
{
  "status": "SUCCESS",
  "data": {
    "thingId": 1,
    "available": true,
    "currentUser": null,
    "nextReservation": {
      "startTime": "15:00:00",
      "endTime": "16:00:00",
      "nickname": "김철수"
    }
  }
}
```

---

## 5. 조직 도메인 (Organization)

> 🏷️ **Tag**: `조직/팀 관리`  
> 📍 **Base Path**: `/organization`

### 5.1 센터별 팀 목록 조회

```http
GET /organization/teams?center={center}
```

**설명**: 회원가입 시 소속 팀 선택을 위한 팀 목록 조회

**쿼리 파라미터**:

- `center` (string, required): 센터 코드 (`build` | `launch`)

**응답**:

```json
{
  "status": "SUCCESS",
  "data": [
    {
      "id": 1,
      "name": "백엔드팀",
      "centerName": "빌드센터"
    },
    {
      "id": 2,
      "name": "프론트엔드팀",
      "centerName": "빌드센터"
    },
    {
      "id": 3,
      "name": "DevOps팀",
      "centerName": "빌드센터"
    }
  ]
}
```

---

## 6. 빈자리 알림 도메인 (VacancyAlarm)

> 🏷️ **Tag**: `빈자리 알림 관련`  
> 📍 **Base Path**: `/vacancy-alarm`

### 6.1 빈자리 알림 등록

```http
POST /vacancy-alarm
```

**설명**: 특정 자원의 빈자리 발생 시 알림 받기 위한 설정

**요청 헤더**:

- `Authorization: Bearer {accessToken}`

**요청 바디**:

```json
{
  "thingId": 1,
  "days": ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"],
  "startTime": "09:00:00",
  "endTime": "18:00:00"
}
```

**응답**:

```json
{
  "status": "SUCCESS",
  "data": {
    "vacancyAlarmGroupId": 123
  }
}
```

---

### 6.2 빈자리 알림 목록 조회

```http
GET /vacancy-alarm/alarms
```

**요청 헤더**:

- `Authorization: Bearer {accessToken}`

**응답**:

```json
{
  "status": "SUCCESS",
  "data": [
    {
      "vacancyAlarmGroupId": 123,
      "thingId": 1,
      "thingName": "회의실A",
      "days": ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"],
      "startTime": "09:00:00",
      "endTime": "18:00:00",
      "status": "ACTIVE",
      "createdAt": "2024-01-10T10:00:00"
    }
  ]
}
```

---

### 6.3 빈자리 알림 삭제

```http
DELETE /vacancy-alarm/{vacancyAlarmGroupId}
```

**경로 파라미터**:

- `vacancyAlarmGroupId` (long, required): 알림 그룹 ID

**요청 헤더**:

- `Authorization: Bearer {accessToken}`

**응답**:

```json
{
  "status": "SUCCESS"
}
```

---

### 6.4 특정 자원의 알림 현황 조회

```http
GET /vacancy-alarm/{thingId}
```

**경로 파라미터**:

- `thingId` (long, required): 예약 대상 ID

**응답**:

```json
{
  "status": "SUCCESS"
}
```

---

## 공통 응답 구조

### 성공 응답

```json
{
  "status": "SUCCESS",
  "data": {객체 또는 배열}
}
```

### 에러 응답

```json
{
  "status": "ERROR",
  "code": "INVALID_PARAMETER",
  "message": "잘못된 파라미터입니다."
}
```

---

## 에러 코드

### 인증 관련

- `RTK_NOT_EXIST`: Refresh Token이 존재하지 않음
- `INVALID_PARAMETER`: 잘못된 파라미터

### 예약 관련

- `RESERVATION_CONFLICT`: 예약 시간 충돌
- `POLICY_VIOLATION`: 예약 정책 위반
- `ALREADY_RESERVED`: 이미 예약된 시간대

### 알림 관련

- `VACANCY_ALARM_DAYS_NOT_EXIST`: 알림 요일 미설정

---

## 인증 및 권한

### JWT 인증

- **Access Token**: API 요청 시 Bearer 토큰으로 전송
- **Refresh Token**: HttpOnly 쿠키로 관리
- **만료 시간**: Access Token (1시간), Refresh Token (7일)

### 인터셉터

모든 API 요청은 `AuthenticateInterceptor`를 통해 인증 검증을 수행합니다.

---

## 기술적 특징

### 동시성 제어

- **Redisson 분산 락**: 예약 생성 시 동시성 문제 방지
- **Redis 기반**: 고성능 캐싱 및 세션 관리

### 데이터베이스

- **JPA + QueryDSL**: 복잡한 쿼리 처리
- **Flyway**: 스키마 버전 관리
- **BaseAuditingEntity**: 생성/수정 시간 자동 관리

### 알림 시스템

- **AWS SNS**: 푸시 알림
- **Slack API**: 워크스페이스 연동

---

## 환경 설정

### 개발 환경

- **프로필**: `dev`
- **데이터베이스**: MySQL 8.0
- **Redis**: 6.0+
- **Java**: 17+
- **Spring Boot**: 3.x

### 배포

- **AWS CodeBuild**: CI/CD 파이프라인
- **Docker**: 컨테이너 배포
- **nginx**: 리버스 프록시

---

_본 문서는 BuildLaunchReserve API의 전체 명세를 담고 있으며, 실제 구현된 코드를 바탕으로 작성되었습니다._
