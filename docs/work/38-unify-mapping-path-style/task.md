# 매핑 애노테이션의 path 표기 통일

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 8-9
- 작성일: 2026-11-22
- 종류: 구조 변경, 스타일 정리 (작동은 바꾸지 않는다)

## 이번에 할 작업

다른 컨트롤러처럼 매핑 애노테이션의 주소를 `path = ` 없이 쓴다. `@RequestMapping(path = "...")`와 `@RequestMapping("...")`는 같은 주소로 매핑된다(`value`와 `path`는 서로의 별칭이다).

대상: `OptionController`의 `@RequestMapping(path = "/api/products/{productId}/options")`, `@DeleteMapping(path = "/{optionId}")`

`KakaoAuthController`의 세 곳은 사용자 결정대로 7-1 뒤에 한다.

## 작업 목록

- [x] 두 곳의 `path = `를 지운다.
- [x] 포매터 검사, 빌드, 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 주소가 그대로다. 옵션 목록, 등록, 삭제의 인수 테스트(6-1, 6-2, 11-1~11-4, 12-1~12-4)가 통과해야 한다.

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `OptionController.java`의 두 줄에서 `path = `를 지움. 내용 차이는 이 두 줄뿐 |
| 포매터 검사 | `spotlessCheck` 통과 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 6.1초. Checkstyle 위반 0개 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 15초. 6-1, 6-2, 11-1~11-4, 12-1~12-4 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 옵션 컨트롤러의 매핑 주소 표기를 다른 컨트롤러와 맞춤 (구조 변경)` |
