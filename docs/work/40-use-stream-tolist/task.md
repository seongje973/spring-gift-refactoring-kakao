# Collectors.toList()를 .toList()로 통일

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 8-11
- 작성일: 2026-11-22
- 종류: 구조 변경, 스타일 정리 (작동은 바꾸지 않는다)

## 이번에 할 작업

`OptionService.getOptions()`의 `.collect(Collectors.toList())`를 `CategoryService`처럼 `.toList()`로 쓰고, 쓰지 않게 되는 `Collectors` import를 지운다.

## 작업 목록

- [x] `.collect(Collectors.toList())`를 `.toList()`로 바꾸고 `import java.util.stream.Collectors;`를 지운다.
- [x] 포매터 검사, 빌드, 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 옵션 목록의 JSON(순서, 필드)은 같다(6-1, 6-2, 11-1, 12-1).
- `.toList()`가 돌려주는 목록은 고칠 수 없다는 점이 다르다. 이 목록은 컨트롤러가 그대로 응답 본문으로 내보내고 고치지 않아서 응답에는 드러나지 않는다.

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `OptionService.java`: `.collect(Collectors.toList())`를 `.toList()`로, `Collectors` import 지움. 내용 차이는 이 두 가지뿐. 이제 `src/main`에 `Collectors`를 쓰는 곳이 없다 |
| 포매터 검사 | `spotlessCheck` 통과 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 6초. Checkstyle 위반 0개 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 14.6초. 6-1, 6-2, 11-1, 12-1 포함 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 옵션 목록을 만들 때 Stream.toList()를 씀 (구조 변경)` |

- `getOptions()`를 부르는 곳은 `OptionController` 하나이고, 목록을 고치지 않고 응답 본문으로 내보낸다.
