# 조직 API 명세

> **Base Path**: `/organization`

## API 목록

### 5.1 센터별 팀 목록 조회

```http
GET /organization/teams?center={center}
```

**파라미터**:

- `center` (string): 센터 코드 (`build` | `launch`)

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
