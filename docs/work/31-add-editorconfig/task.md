# .editorconfig 추가

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 8-1
- 작성일: 2026-11-22
- 종류: 구조 변경, 스타일 정리 (작동은 바꾸지 않는다)

## 이번에 할 작업

저장소 맨 위에 `.editorconfig`를 넣어, 편집기가 지금 코드의 스타일(UTF-8, LF, 4칸 공백 들여쓰기, 파일 끝 줄바꿈)을 따르게 한다. 코드 파일은 바꾸지 않는다.

## 지금 상태 (AI가 확인)

- git에 올라간 텍스트 파일에 탭 들여쓰기가 없다.
- `java`, `kts`, `properties`, `sql`, `html`, `feature` 파일은 모두 파일 끝에 줄바꿈이 있다.
- 템플릿 HTML도 4칸 단위로 들여쓴다.
- `.gitattributes`는 `*.bat`을 CRLF, `gradlew`를 LF로 둔다.

## 작업 목록

- [x] `.editorconfig`를 만든다: 모든 파일 UTF-8, LF, 파일 끝 줄바꿈, 4칸 공백. `*.bat`은 `.gitattributes`에 맞춰 CRLF.
- [x] 줄 끝 공백 지우기(`trim_trailing_whitespace`)는 Markdown에서 끈다. Markdown은 줄 끝 공백 두 칸이 줄바꿈 뜻이라서다.
- [x] 빌드와 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 지킬 것

- 코드와 문서 파일은 한 줄도 바뀌지 않는다. `.editorconfig`만 새로 생긴다.
- 확인: `./gradlew build -x test`, 인수 테스트 전체

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 것 | `.editorconfig` 새 파일. 이 작업으로 바뀐 기존 파일은 없다(`git diff`에는 이전부터 커밋하지 않은 `.gitignore`, `AGENTS.md`, `application.properties`만 나온다) |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 4초 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 17.1초 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 지금 코드 스타일을 적은 .editorconfig 추가 (구조 변경)` |
