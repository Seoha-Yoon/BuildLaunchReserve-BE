# 멤버 API 명세

> **Base Path**: `/member`

## API 목록

### 2.1 멤버 정보 조회

```http
GET /member/info
Authorization: Bearer {accessToken}
```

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
Authorization: Bearer {accessToken}
```

**요청**:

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
Authorization: Bearer {accessToken}
```

**응답**:

```json
{
  "status": "SUCCESS",
  "data": {
    "memberInfo": {
      "nickname": "홍길동",
      "email": "hong@example.com",
      "centerName": "빌드센터",
      "teamName": "백엔드팀",
      "profileImageUrl": "https://example.com/profile.jpg"
    },
    "upcomingReservations": [
      {
        "reservationId": 123,
        "thingName": "회의실A",
        "reservationDate": "2024-01-15",
        "startTime": "14:00",
        "endTime": "15:00",
        "status": "COMPLETE"
      }
    ],
    "monthlyReservations": [
      {
        "reservationId": 121,
        "thingName": "회의실B",
        "reservationDate": "2024-01-10",
        "startTime": "09:00",
        "endTime": "10:00",
        "status": "COMPLETE"
      }
    ]
  }
}
```
