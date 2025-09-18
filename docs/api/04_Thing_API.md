# 예약 대상 API 명세

> **Base Path**: `/thing`

## API 목록

### 4.1 예약 대상 상세 정보 조회

```http
GET /thing/{thingId}
```

**파라미터**:

- `thingId` (long): 예약 대상 ID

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

**파라미터**:

- `thingId` (long): 예약 대상 ID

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

**파라미터**:

- `thingId` (long): 예약 대상 ID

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
