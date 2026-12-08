# Scrap Escape 발표용 API 명세

기본 주소는 `http://localhost:8080`이다. 경로의 `{id}`는 생성 시 받은 게임 UUID다. 필드 자료형과 필수 값은 [OpenAPI 3.1](openapi.json), 응답 형식은 [요청·응답 예시](examples/)에 있다.

| 메서드 | `/api/games` 뒤 경로 | 요청 JSON | 성공 응답과 DB 처리 |
|---|---|---|---|
| POST | 없음 | 없음 | 201 `State`. 게임과 수리 목표 4개, 게임별 수리 조합 INSERT |
| GET | `/{id}` | 없음 | 200 `State`. 게임·재료·수리·통계 조회 |
| GET | `/{id}/screen` | 없음 | 200 `GameScreen`. 상태·장소·행동 미리보기 조회 |
| GET | `/{id}/locations` | 없음 | 200 장소 배열. 후보 재료·탐색 비용·확률·실행 가능 여부 조회 |
| POST | `/{id}/explorations` | `{"locationId":1}` | 200. 재료 INSERT, 시간·체력·세척액·통계 UPDATE |
| PATCH | `/{id}/items/{batchId}/storage` | `{"storage":"CHEST"}` | 200. 위치 UPDATE, 세척 묶음 병합 시 수량 UPDATE·빈 행 DELETE |
| PATCH | `/{id}/items/storage` | `{"batchIds":[1,2],"storage":"CHEST"}` | 200. 위 처리를 선택 묶음에 적용 |
| POST | `/{id}/items/{batchId}/clean` | 없음 | 200. 세척 상태·세척액·시간 UPDATE |
| POST | `/{id}/items/clean` | `{"batchIds":[1,2]}` | 200. 위 처리를 선택 묶음에 적용 |
| DELETE | `/{id}/items/{batchId}` | 없음 | 200. 묶음 DELETE 후 폐기 통계 UPDATE |
| DELETE | `/{id}/items` | `{"batchIds":[1,2]}` | 200. 위 처리를 선택 묶음에 적용 |
| POST | `/{id}/repairs/{partId}` | 없음 | 200. 재료 수량 UPDATE 또는 DELETE, 수리 완료·시간 UPDATE |
| POST | `/{id}/rests` | `{"hours":6}` | 200. 시간과 체력 UPDATE |
| POST | `/{id}/escape` | 없음 | 200. 수리 완료 여부와 기한을 확인해 게임 상태 UPDATE |

## 상태와 행동 결과

- `State`에는 현재 날짜·시각, 남은 시간, 체력, 세척액, 인벤토리·보관함, 수리 목표, 통계가 들어간다. 게임 상태는 `RUNNING`, `SUCCESS`, `FAILED` 중 하나다.
- `GameScreen`의 `actions`에는 휴식, 묶음별 이동·세척·폐기, 부품 수리, 탈출 미리보기가 들어간다. 실행 시 서버가 상태와 조건을 다시 확인한다.
- 생성 이후 변경 응답은 `message`, 변경 결과 `state`, `loot`를 반환한다. `loot`는 탐색에서만 채워진다. `quantity`는 발견량, `collectedQuantity`는 저장량, `leftBehindQuantity`는 공간 부족으로 남긴 양이다. 재료 후보의 `weight=1`은 상대 가중치다.
- 낮 탐색은 6시간·체력 2, 밤 탐색은 7시간·체력 3이다. 탐색당 세척액 1회분(70%) 또는 2회분(30%)을 보유 한도 10까지 얻는다.
- 미세척 재료는 획득 48시간 후 `UNUSABLE`로 변경된다. 세척은 재료당 세척액 1회분, 묶음당 1시간을 사용한다. 일괄 요청에는 중복 없는 묶음 ID 1~20개를 사용한다.
- 수리는 3시간을 사용한다. 네 부품을 모두 수리한 뒤 탈출을 직접 실행한다. 240시간에 도달하면 `FAILED`와 `TIME_LIMIT`을 반환한다. 기한에 도달한 행동도 결과를 HTTP 200으로 반환한다.

## 트랜잭션과 오류

게임 변경은 게임 행에 `FOR UPDATE` 잠금을 걸고 트랜잭션에서 처리한다. 일괄 작업과 수리 중간에 오류가 나면 해당 행동을 롤백한다. 선택 헤더 `Idempotency-Key`에 같은 UUID를 사용하면 동일 요청의 성공 응답을 재사용하고, `Idempotency-Replayed: true`를 반환한다. 같은 키를 다른 요청에 쓰면 409다.

| 상태 | 오류 코드 예시 |
|---|---|
| 400 | `INVALID_REQUEST`, `INVALID_IDEMPOTENCY_KEY` |
| 404 | `NOT_FOUND` |
| 409 | `IDEMPOTENCY_KEY_REUSED`, `GAME_ENDED`, `LEGACY_GAME`, `INVENTORY_FULL`, `STORAGE_FULL`, `SAME_STORAGE`, `INSUFFICIENT_STAMINA`, `INSUFFICIENT_CLEANER`, `NOT_CLEANABLE`, `ALREADY_REPAIRED`, `INSUFFICIENT_MATERIALS`, `REPAIRS_INCOMPLETE` |
| 500 | `INTERNAL_ERROR` |

응답 오류 형식은 `{"code":"오류 코드","message":"안내 문구"}`다.
