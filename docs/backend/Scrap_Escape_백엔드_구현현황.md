# Scrap Escape 발표용 구현 현황

발표용 브랜치는 탐색에서 재료를 얻고, 세척한 재료로 부품 4개를 수리해 240시간 안에 탈출하는 흐름을 구현한다. 체력과 휴식, 낮·밤 탐색 비용, 재료 만료, 보관함과 일괄 작업은 유지한다.

비밀의 방과 열쇠, 폭풍, 플레이어 오염·질병·치료를 구현하던 서비스·API·실행 SQL·화면을 제거했다. 기존 데이터베이스의 Flyway 이력을 보존하기 위해 과거 마이그레이션은 유지했다. V11은 현재 병원 보상에 맞춰 장소 설명을 갱신한다. 기본 실행 DB는 `scrap_escape_presentation`이다.

## 발표에서 설명할 파일

| 파일 | 역할 |
|---|---|
| `index.html` | HUD, 모달, 탐색 화면이 들어갈 영역을 준비한다. |
| `app.mjs` · `game-api.mjs` | 버튼 행동을 HTTP 요청으로 변환한다. 응답 뒤 최신 화면 상태를 조회하고 동일 요청의 재시도를 처리한다. |
| `main.mjs` · `camp.mjs` | 시간·체력·인벤토리를 표시하고 도시 또는 야영지 작업 화면을 연다. |
| `exploration.mjs` · `exploration-result.mjs` | 탐색 장소와 확률을 표시하고 실제 저장한 재료와 세척액을 보여준다. |
| `safe-zone.mjs` · `aircraft-repair.mjs` · `result.mjs` | 보관함·휴식, 부품 수리·탈출, 최종 통계를 표시한다. |
| `GameController.java` · `GameModels.java` | HTTP 경로와 입력 검증을 정의하고, 요청·응답 자료형을 제공한다. |
| `GameService.java` · `GameRules.java` | 게임 행동의 검증과 실행 순서를 정한다. 낮·밤, 체력, 수량 규칙을 적용한다. |
| `GamePreviews.java` | 휴식·재료 작업·수리·탈출을 실행하기 전에 예상 비용과 상태를 계산한다. |
| `GameRepository.java` · `SqlResource.java` | SQL 파일을 불러와 JdbcTemplate으로 조회·갱신하고 결과를 Java 자료형으로 변환한다. |
| `IdempotencyService.java` | 같은 요청 키로 재시도했을 때 기록된 성공 응답을 반환한다. |
| `GameException.java` · `ApiExceptionHandler.java` | 게임 규칙 위반과 잘못된 요청을 공통 HTTP 오류 응답으로 변환한다. |
| `sql/game/` · `sql/request/` | 게임 행동과 요청 중복 방지에 사용하는 실행 SQL이다. |
| `db/migration/` | 테이블 구조·초기 데이터를 Flyway 이력에 따라 적용한다. |

## 수리 버튼으로 설명하는 흐름

`aircraft-repair.mjs`에서 부품을 고르면 `app.mjs`가 `POST /api/games/{id}/repairs/{partId}`를 요청한다. `GameController.craft()`가 이를 `GameService.craft()`에 전달한다. 서비스는 게임 행을 잠그고, 수리 조건을 검증한 뒤 `consume-item.sql` 또는 `delete-item.sql`로 재료를 소비한다. 이어서 `mark-part-repaired.sql`로 수리 완료를 기록하고 게임 시간을 3시간 진행한다. 트랜잭션 안에서 실패하면 관련 변경이 함께 롤백된다. 성공 응답을 받은 화면은 서버 상태를 다시 읽는다.

## 검증 기록

- 격리 MySQL을 사용한 Java 테스트 83개를 통과했고 실행 JAR을 빌드했다.
- JavaScript 테스트 65개를 통과했다. Chrome에서 새 게임, 탐색 안내, 수색·보상, 휴식, 보관함 화면을 확인했다.
- 실제 HTTP 요청만으로 재료를 모아 4개 부품을 수리하고 229시간에 탈출했다. 240시간 실패와 수리 재료 부족·조기 탈출 거절도 확인했다.
- API 요청·응답은 [발표용 명세와 예시](../api/Scrap_Escape_API_명세서.md)에 기록했다.
