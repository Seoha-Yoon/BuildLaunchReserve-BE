# 빈자리 알림 API 명세

> **Base Path**: `/vacancy-alarm`

## API 목록

### 6.1 빈자리 알림 등록

```http
POST /vacancy-alarm
Authorization: Bearer {accessToken}
```

**요청**:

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
Authorization: Bearer {accessToken}
```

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
      "status": "ACTIVE"
    }
  ]
}
```

---

### 6.3 빈자리 알림 삭제

```http
DELETE /vacancy-alarm/{vacancyAlarmGroupId}
Authorization: Bearer {accessToken}
```

**파라미터**:

- `vacancyAlarmGroupId` (long): 알림 그룹 ID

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

**파라미터**:

- `thingId` (long): 예약 대상 ID

**응답**:

```json
{
  "status": "SUCCESS"
}
```
