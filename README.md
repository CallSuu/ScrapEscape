# Scrap Escape

**오염된 도시를 탐색하고, 수집한 재료로 비행기를 수리해 10일 안에 탈출하는 생존 게임**입니다.

데이터베이스 캡스톤디자인 프로젝트로 제작했습니다. 버튼으로 행동할 때만 시간이 흐르며, 수집·보관·세척·수리·폐기를 통해 CRUD와 트랜잭션을 확인할 수 있습니다.

![숲속 비행기와 오염 도시](src/main/resources/static/assets/main/main-landscape.png)

## 발표용 버전

탐색 장소 6곳, 재료 10종, 7개 후보 중 무작위로 고른 수리 목표 4개로 진행합니다. 시간·체력·휴식, 재료 보관·일괄 이동·세척·폐기, 수리·탈출을 실행할 수 있습니다. 비밀의 방과 열쇠, 플레이어 오염도·질병·치료·폭풍은 발표용 코드에서 제거했습니다.

## 게임 진행

1. 새 게임을 시작하고 무작위로 지정된 고장 부품 4개를 확인합니다.
2. 도시에서 탐색 장소를 선택해 재료와 보급품을 얻습니다.
3. 안전지대에서 재료를 상자에 보관하거나 세척합니다. 필요 없는 재료는 폐기합니다.
4. 체력이 부족하면 휴식합니다.
5. 필요한 세척 재료를 모아 부품을 수리·장착합니다.
6. 모든 부품을 수리한 뒤 **탈출하기**를 누르면 성공합니다.

새 게임 버튼은 시작 화면으로 돌아가는 동작이며, 이후 새 게임 시작을 눌러 새 판을 만듭니다. 새로고침하면 이어하기 없이 시작 화면으로 돌아갑니다. 이전 판의 DB 기록을 자동 삭제하는 기능은 없습니다.

### 주요 규칙

| 항목 | 현재 규칙                                          |
| --- |------------------------------------------------|
| 생존 기한 | 게임 시간 240시간(10일)                               |
| 체력 | 시작·최대 15                                       |
| 탐색 | 낮 6시간/체력2, 밤 7시간/체력3. 밤은20:00~06:00            |
| 재료 | 10종, 탐색당 최대2종. 낮 총0-3개/밤 총0-4개                 |
| 저장 공간 | 인벤토리4칸, 비행기 보관함16칸, 한 묶음 최대6개                  |
| 재료 만료 | 미세척 상태로48시간 경과하면 사용 불가. 직접 폐기 필요               |
| 세척 | 재료1개당 세척액1회분, 묶음당1시간, 체력 소비 없음                 |
| 세척액 | 시작1/최대10. 일반 탐색마다1회분70%·2회분30% 지급, 여유 용량까지만 저장 |
| 휴식 | 1~8시간 선택, 시간만큼 체력 회복·6시간 이상이면+2, 상한15          |
| 수리 | 7종 중 무작위4종, 조합별 재료 합계7개, 수리·장착3시간              |

세척액이 선택한 재료 총수량보다 적으면 **전체 세척을 차단**합니다. 세척한 같은 재료는 같은 저장소에서 최대6개씩 합칩니다. 미세척 묶음은 획득 시점을 유지합니다. 보관함·수리 작업은 완료 후 창을 유지하고, 휴식·치료는 야영지로 복귀합니다.

탐색 화면에서 시간·체력 비용과 보상 확률을, 정비 화면에서 현재 판의 조합법을 확인할 수 있습니다.

## 기술 구성

| 영역 | 사용 기술 |
| --- | --- |
| 백엔드 | Java17, Spring Boot3.5.16, JdbcTemplate |
| 데이터베이스 | MySQL, Flyway 마이그레이션 V1~V11 |
| 프론트엔드 | HTML, CSS, JavaScript ES Modules |
| 빌드 | Gradle Wrapper8.14.3 |
| 테스트 | JUnit/Spring Boot Test, 실제 MySQL 통합 테스트, Node.js 기본 테스트 러너 |

Spring Boot가 프론트 파일과 API를 함께 제공합니다. 별도 프론트 서버나 npm 빌드가 필요하지 않습니다. Node.js는 클라이언트 테스트에만 사용합니다.

## 로컬 실행

### 1. 준비

Java17과 MySQL을 설치하고 MySQL 서버를 실행합니다. MySQL은 CHECK 제약을 지원하는8.0.16 이상을 사용하세요.

```bash
git clone --branch codex/presentation-mvp https://github.com/CallSuu/ScrapEscape.git
cd ScrapEscape
```

MySQL에 접속해 전용 DB를 생성합니다.

```sql
CREATE DATABASE IF NOT EXISTS scrap_escape_presentation
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. DB 연결 설정

프로젝트 루트의 예시 파일을 복사합니다.

```bash
cp application-local.properties.example application-local.properties
```

복사한 파일에 본인의 계정과 비밀번호를 입력합니다.

```properties
spring.datasource.username=root
spring.datasource.password=본인_MySQL_비밀번호
```

`application-local.properties`는 Git에서 제외됩니다. 실제 비밀번호를 커밋하지 마세요. 역슬래시 등 특수 문자는 Java properties 형식에 맞게 이스케이프해야 합니다.

기본 DB 주소는 `jdbc:mysql://127.0.0.1:3306/scrap_escape_presentation`입니다. 다른 주소가 필요하면 `DB_URL` 또는 `application-local.properties`의 `spring.datasource.url`로 지정하세요. 로컬 파일과 환경변수에 같은 설정을 중복 지정하지 마세요.

### 3. 서버 시작

```bash
./gradlew bootRun
```

브라우저에서 **[http://localhost:8080](http://localhost:8080)**을 엽니다. IntelliJ에서는 Gradle 프로젝트로 불러오고 Project SDK·Gradle JVM을 Java17로 지정한 뒤 `ScrapEscapeApplication`을 실행하면 됩니다. 실행 작업 디렉터리는 프로젝트 루트로 설정하세요.

macOS에서 Homebrew Java17을 사용하는 경우 다음과 같이 설정할 수 있습니다.

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
./gradlew bootRun
```

배포용 실행 파일을 만드는 방법:

```bash
./gradlew bootJar
java -jar build/libs/scrap-escape-0.1.0.jar
```

처음 실행하면 Flyway가 스키마와 초기 데이터를 생성합니다. 기존 DB는 미적용 마이그레이션만 실행합니다. V9는 세척액 한도를10으로 확장하고, V10은 진행 중 확장 규칙 판의 미수리 조합만 최신7개 규칙으로 변경합니다. 완료된 수리·종료된 판의 조합 기록은 보존합니다. V11은 병원 설명을 갱신합니다. 기존 Flyway 이력과 테이블은 보존합니다.

화면 수정 후 이전 이미지가 보이면 `⌘+Shift+R`(Windows/Linux는 `Ctrl+Shift+R`)로 강력 새로고침하세요.

## 데이터베이스와 CRUD

| 행동 | DB 처리 |
| --- | --- |
| 새 게임·재료 수집 | 게임·수리 대상·재료 묶음 INSERT |
| HUD·재료·조합 조회 | 게임 상태·재료·조합·행동 미리보기 SELECT |
| 보관함 이동 | 재료 보관 위치 UPDATE, 세척 재료 병합 시 수량 UPDATE/빈 행 DELETE |
| 세척·휴식 | 재료 상태·체력·세척액·시간 UPDATE |
| 수리·장착 | 재료 일부 소비 UPDATE/전량 소비 DELETE, 수리 완료 UPDATE |
| 폐기 | 선택 재료 묶음 DELETE, 폐기 통계 UPDATE |

같은 판의 변경은 게임 행을 `FOR UPDATE`로 잠그고 트랜잭션 안에서 처리합니다. 여러 묶음을 처리하다 오류가 나면 전체를 취소합니다. 생성 포함 변경 작업 10개는 `Idempotency-Key`를 지원합니다. 프론트는 요청마다 UUID를 만들고 네트워크 재시도에는 같은 키를 재사용해 중복 소비를 방지합니다.

## 프로젝트 구조

```text
src/main/java/com/scrapescape/
  game/                  게임 API·규칙·SQL·미리보기
src/main/resources/
  application.yml        기본 실행 설정
  db/migration/          Flyway 스키마·초기 데이터·업그레이드
  static/
    index.html           게임 진입점
    js/                  화면 모듈·공통 API 클라이언트
    css/                 공통 스타일·화면별 디자인
    assets/              배경·아이콘·비행기 도면
src/test/                Java·JavaScript 테스트
docs/                    기획·API·개발·디자인 문서
```

## 테스트와 검증

JavaScript 테스트(Node.js 필요):

```bash
node --test src/test/javascript/*.test.mjs
```

기본 Java 테스트:

```bash
./gradlew test
```

실제 DB 통합 테스트는 개인 게임 DB와 분리된 전용 DB가 필요합니다.

```sql
CREATE DATABASE IF NOT EXISTS scrap_escape_test
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

```bash
MYSQL_TEST_URL='jdbc:mysql://127.0.0.1:3306/scrap_escape_test?serverTimezone=Asia/Seoul' \
  ./gradlew test --rerun-tasks bootJar
```

테스트 계정에는 테스트 DB의 테이블·트리거 생성/삭제 권한이 필요합니다. 마이그레이션 검증은 임의 이름의 `scrap_escape_test_migration_*` DB를 생성·삭제하므로 테스트 스키마 생성 권한도 필요합니다. `MYSQL_TEST_URL`이 없으면 DB 테스트는 건너뜁니다.

발표용 구현과 검증 결과는 [백엔드 구현·검증 현황](docs/backend/Scrap_Escape_백엔드_구현현황.md)에 있습니다.

## 문서

- [발표용 코드와 문서 안내](docs/README.md)
- [API 명세서 — 14개 작업](docs/api/Scrap_Escape_API_명세서.md)
- [OpenAPI 3.1](docs/api/openapi.json) · [요청·응답 예시](docs/api/examples/)
- [API 실행 가이드](docs/api/Scrap_Escape_API_실행가이드.md)

배경은 AI 이미지 생성 도구로 제작했고, 아이콘과 항공기 도면은 SVG로 구성했습니다.
