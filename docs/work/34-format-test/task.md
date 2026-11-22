# src/test를 포매터 대상에서 빼기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 8-4
- 작성일: 2026-11-22
- 종류: 구조 변경, 스타일 정리 (작동은 바꾸지 않는다)

## 이번에 할 작업

처음 계획은 포매터를 `src/test`에 적용하는 것이었다. 바뀔 모양을 보여 드린 뒤 사용자가 `src/test`는 포매터에서 빼기로 정했다(2026-11-22). 그래서 Spotless 대상을 `src/main/java`로 좁힌다.

## 정한 이유

포매터를 적용하면 테스트 파일 12개(166줄 추가, 231줄 삭제)가 바뀌고, RestAssured 요청의 given, when, then 구역 들여쓰기가 사라진다.

```java
// 지금
return given()
.when()
    .get("/api/categories")
.then()
    .statusCode(200)
    .extract()
    .jsonPath();

// 포매터 적용 후
return given().when()
        .get("/api/categories")
        .then()
        .statusCode(200)
        .extract()
        .jsonPath();
```

테스트는 지금 모양을 지키고, 스타일은 `.editorconfig`(8-1)가 지킨다.

## 작업 목록

- [x] 바뀔 모양을 보여 주려고 `spotlessApply`로 적용했던 테스트 파일 12개를 마지막 커밋의 내용으로 되돌린다.
- [x] `build.gradle.kts`의 `spotless { java { target(...) } }`을 `src/main/java/**/*.java`로 바꾼다.
- [x] `./gradlew spotlessCheck`가 통과하는지 확인한다. 8-3에서 `src/main`을 모두 적용해서 위반이 없어야 한다.
- [x] 빌드와 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 테스트 파일은 한 줄도 바뀌지 않는다.
- 8-17(검사 켜기)은 `src/main`만 검사한다.
- 확인: `./gradlew spotlessCheck`, `./gradlew build -x test`, 인수 테스트 전체

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 것 | `build.gradle.kts`: Spotless 대상을 `src/*/java/**/*.java`에서 `src/main/java/**/*.java`로 바꾸고 이유를 주석으로 남김. 테스트 파일은 바뀌지 않음 |
| `spotlessCheck` | 통과(위반 없음) |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 3.6초 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 14.8초 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 테스트 코드를 포매터 대상에서 뺌 (구조 변경)` |
