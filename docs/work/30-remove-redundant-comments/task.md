# 코드와 같은 말을 되풀이하는 주석 지우기

- 작업 단위: [`docs/work/task.md`](../task.md)의 C, 9-5
- 작성일: 2026-11-22
- 종류: 구조 변경, 불필요 코드 제거 (작동은 바꾸지 않는다)

## 이번에 할 작업

바로 아래 코드가 하는 일을 그대로 다시 말하는 한 줄 주석 6개를 지운다.

| 파일 | 주석 | 아래 코드 |
|---|---|---|
| `WishController.java` (3곳) | `// check auth` | `authenticationResolver.extractMember(...)`와 401 |
| `WishService.java` | `// check product` | `productRepository.findById(...)` |
| `WishService.java` | `// check duplicate` | `findByMemberIdAndProductId(...)` |
| `OrderController.java`의 `getOrders()` | `// auth check` | `authenticationResolver.extractMember(...)`와 401 |

## 지우기 전에 확인한 근거

| 확인할 것 | 결과 |
|---|---|
| 주변 주석이나 TODO에 의도가 있는가 | 없음. 코드에 없는 정보(이유, 규칙, 할 일)를 담지 않는다 |
| `git blame`으로 누가 왜 추가했는가 | `WishController`와 `OrderController`의 주석은 `55ca9e4` (2026-02-18, "feat: set up the project"). `WishService`의 두 주석은 5-2(`6bf0615`)에서 컨트롤러의 주석을 그대로 옮긴 것이고, 처음 들어온 커밋도 `55ca9e4`다. 이유는 적혀 있지 않다 |
| 4단계(작동 변경)와 충돌하지 않는가 | 충돌하지 않는다. 주석이라 작동과 상관없다 |

## 남기는 주석

- `OrderController`의 주문 흐름 주석(1~7단계)과 주문하기(`createOrder`) 안의 단계 주석: open-questions 8번(위시 정리 단계가 구현되지 않음)의 근거다. 주문하기는 6-3이 남아 있어서 이번에 건드리지 않는다.
- `Order`, `Wish`의 `// primitive FK` 주석: 필드를 엔티티로 잇지 않은 이유를 설명한다.
- `Member`의 `// point deduction for order payment`: 포인트 차감을 주문 결제에 쓴다는 뜻을 담는다.

## 작업 목록

- [x] 위 표의 주석 6개를 지운다. 주석만 지우고 코드 줄은 건드리지 않는다.
- [x] `git diff`로 지운 줄이 주석 6줄뿐인지 확인한다.
- [x] 빌드와 인수 테스트를 실행한다.
- [x] 통과하면 커밋한다.

## 결과

| 항목 | 내용 |
|---|---|
| 바꾼 코드 | `WishController.java`(3줄), `WishService.java`(2줄), `OrderController.java`(1줄). `git diff`로 지운 줄이 주석 6줄뿐이고 더한 줄이 없는 것을 확인했다 |
| 빌드 | `.\gradlew.bat build -x test --rerun-tasks`: `BUILD SUCCESSFUL`, 3.8초 |
| 인수 테스트 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`: 59개 중 통과 59, 실패 0, 14.4초 |
| 출처 | AI가 실행 |
| 커밋 | `refactor: 코드와 같은 말을 되풀이하는 주석 제거 (구조 변경)` |
