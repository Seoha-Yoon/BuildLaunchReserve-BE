# 예약 API 명세

> **Base Path**: `/reserve`

## API 목록

### 3.1 예약 현황 조회

```http
GET /reserve/{thingId}?year={year}&month={month}&day={day}&anonymous={anonymous}
```

**파라미터**:

- `thingId` (long): 예약 대상 ID
- `year` (int): 년도
- `month` (int): 월
- `day` (int): 일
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
Authorization: Bearer {accessToken}
```

**파라미터**:

- `thingId` (long): 예약 대상 ID

**요청**:

```json
{
  "reserveDate": "2024-01-15",
  "startTime": "14:00:00",
  "endTime": "15:00:00"
}
```

**응답 (예약 성공)**:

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

**응답 (대기열 등록)**:

```json
{
  "status": "SUCCESS",
  "data": {
    "reservationId": 124,
    "status": "WAIT",
    "waitPriority": "FIRST",
    "message": "대기 목록에 등록되었습니다. 현재 대기 순서는 1번입니다."
  }
}
```

---

### 3.3 예약 취소

```http
DELETE /reserve/{thingId}/cancel
Authorization: Bearer {accessToken}
```

**파라미터**:

- `thingId` (long): 예약 대상 ID

**요청**:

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
