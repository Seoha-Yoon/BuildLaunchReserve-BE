# 공통 사항

## 프로젝트 개요

**BuildLaunchReserve**는 네이버 클라우드 플랫폼의 빌드센터와 론치센터의 회의실, 장비 등 공용 자원을 예약하고 관리하는 시스템입니다.

## 기술 스택

- **백엔드**: Spring Boot 3.x, JPA/QueryDSL, Redis
- **인증**: Slack OAuth 2.0 + JWT
- **데이터베이스**: MySQL (Flyway 마이그레이션)
- **동시성 제어**: Redisson 분산 락
- **알림**: AWS SNS, Slack API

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

## 인증

### JWT 토큰 사용

- **Access Token**: API 요청 시 Bearer 토큰으로 전송 (1시간 유효)
- **Refresh Token**: HttpOnly 쿠키로 관리 (7일 유효)

### 인증이 필요한 API

- 모든 API는 `/auth/redirect-slack`, `/auth/login`을 제외하고 인증 필요
- 헤더에 `Authorization: Bearer {accessToken}` 포함

## 주요 에러 코드

| 코드                   | 메시지                            | 설명                              |
| ---------------------- | --------------------------------- | --------------------------------- |
| `INVALID_PARAMETER`    | 잘못된 파라미터입니다             | 필수 파라미터 누락 또는 형식 오류 |
| `UNAUTHORIZED`         | 인증이 필요합니다                 | 로그인 필요                       |
| `RTK_NOT_EXIST`        | Refresh Token이 존재하지 않습니다 | 토큰 갱신 필요                    |
| `RESERVATION_CONFLICT` | 해당 시간에 이미 예약이 있습니다  | 예약 시간 중복                    |
| `THING_NOT_FOUND`      | 자원을 찾을 수 없습니다           | 존재하지 않는 예약 대상           |
| `MEMBER_NOT_FOUND`     | 멤버를 찾을 수 없습니다           | 존재하지 않는 사용자              |

## 도메인 구조

### 센터 구조

- **빌드센터** (`build`): Build Center
- **론치센터** (`launch`): AWS Launch

### 예약 상태

- `COMPLETE`: 예약 확정
- `WAIT`: 대기 중
- `CANCEL`: 취소됨

### 자원 상태

- `ACTIVE`: 예약 가능
- `INACTIVE`: 예약 불가
