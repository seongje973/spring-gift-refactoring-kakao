# 구조 변경 이슈, 작업 목록, 버그와 작동 변경 후보

구조만 바꾸는 리팩터링에 필요한 내용을 모은 문서다. 세 가지를 나눠 적는다.

- **A. 구조 변경 관련 이슈** (1차 정리): `docs/open-questions.md`의 항목 중 원인이 코드 구조에 있거나, 구조를 바꿀 때 작동이 바뀌기 쉬운 것. 작동은 그대로 두고 구조만 바꿀 때 지켜야 할 점을 적는다.
- **B. 버그와 작동 변경 후보**: 리팩터링을 하다가 새로 찾은 버그, 그리고 하면 작동이 바뀌는 작업. 기록만 하고 실시하지 않는다. 할지, `docs/open-questions.md`로 옮길지는 사용자가 정한다.
- **C. 구조 변경 작업 목록** (2차 정리): A를 작은 작업 단위로 쪼갠 것. 작동이 바뀌지 않는 작업만 넣는다.

작성 규칙
- 작성일: 2026-11-22
- 용어는 [`docs/glossary.md`](../glossary.md)를 따른다.
- 코드 위치(`파일:줄`)는 `docs/open-questions.md`에 적힌 위치를 그대로 쓴다. 구조를 바꾸면 줄 번호가 달라진다.
- A의 항목은 open-questions 번호로 가리킨다. 작동을 고칠지는 open-questions에서 정하고, 여기서는 정하지 않는다.
- B에는 `docs/open-questions.md`에 이미 있는 작동을 다시 설명하지 않고 번호로 가리킨다. 요청으로 확인하지 않은 항목에는 **(AI 추정)**을 붙인다.

---

## A. 구조 변경 관련 이슈

> 1차 정리. `docs/open-questions.md`를 읽고 고른 것이다.
> 구조와 관계없는 항목(4 포인트 조회 API 없음, 6 메시지 언어, 7 평문 비밀번호, 14 주문 알림 받는 사람, 23 JWT 기본 비밀 키)은 넣지 않았다.

### S-1. 업무 로직이 컨트롤러에 있고 서비스 계층이 없다

- **관련 항목**: open-questions 3, 5, 8, 12, 20, 24
- **구조 문제**: 모든 컨트롤러가 Repository를 직접 주입받아 조회, 검사, 저장을 한다. 주문 흐름 전체가 `OrderController.createOrder` 안에 있다. 인증, 옵션 확인, 재고 차감, 포인트 차감, 주문 저장, 주문 알림을 이 순서로 한 메서드에서 한다(`OrderController.java:61-102`).
- **구조를 바꿀 때 지킬 것**:
  - 확인 순서를 바꾸지 않는다. 예: 위시 삭제는 401(인증), 404(위시 없음), 403(소유자 아님) 순서로 확인한다(5번, `WishController.java:85-97`). 이 순서 때문에 다른 회원의 위시 id가 있는지가 드러나지만, 고칠지는 5번에서 정한다.
  - 같은 결과를 돌려준다. 예: 같은 상품을 다시 위시에 담으면 201이 아니라 200과 기존 위시.

### S-2. 트랜잭션 경계가 없다

- **관련 항목**: open-questions 3, 12, 19
- **구조 문제**: 프로젝트 전체에 `@Transactional`이 없다. `save()`마다 따로 저장된다. 그래서 주문 중 포인트가 부족하면 앞에서 저장한 재고 차감이 되돌려지지 않는다(3번, `OrderController.java:87-93`).
- **구조를 바꿀 때 지킬 것**:
  - 서비스로 옮길 때 `@Transactional`을 붙이면 재고 차감이 롤백되어 작동이 바뀐다. 인수 테스트 `order.feature` 16-2가 실패한다.
  - 변경 감지에 기대서 `save()`를 지우면 저장되지 않는다. 지금 `save()`를 부르는 곳과 순서를 그대로 둔다.
  - 실패한 단계에 따라 상태가 남는 차이(3번은 재고가 줄어든 채 남고, 12번은 아무것도 바뀌지 않음)를 유지한다.

### S-3. 예외 처리가 컨트롤러마다 다르다

- **관련 항목**: open-questions 3, 12, 19, 21, 24
- **구조 문제**: 공통 예외 처리(`@ControllerAdvice`)가 없다. 같은 `IllegalArgumentException`이 컨트롤러에 따라 다른 응답이 된다.
  - 400과 메시지 본문: `ProductController`, `MemberController`, `OptionController`에 있는 컨트롤러별 `@ExceptionHandler`
  - 500: `OrderController`(3, 12번), `AdminMemberController`(19, 21번)에는 처리기가 없다.
  - 관리자 화면은 오류를 예외가 아니라 모델에 넣고 같은 화면을 200으로 돌려준다(24번, `AdminMemberController.java:45-48`, `AdminProductController.java:47-51`).
- **구조를 바꿀 때 지킬 것**:
  - 처리기를 공통화하면 500이 400으로 바뀐다. 컨트롤러별 처리기를 그대로 두고, 서비스에서 던지는 예외 타입도 바꾸지 않는다.
  - 서비스가 "없음(404)", "남의 것(403)"을 알릴 방법을 새로 만든다면, 기존 예외 타입과 섞이지 않게 한다.

### S-4. 인증 확인이 컨트롤러마다 흩어져 있다

- **관련 항목**: open-questions 1, 11, 13, 15, 16, 17, 18, 20, 22
- **구조 문제**: Spring Security, 필터, 인터셉터 같은 공통 인증 장치가 없다. 인증이 필요한 컨트롤러(위시, 주문)는 `@RequestHeader("Authorization")`와 `AuthenticationResolver`로 직접 확인한다. 나머지 컨트롤러에는 확인이 없어서 로그인 토큰 없이 등록, 수정, 삭제가 된다.
- **구조를 바꿀 때 지킬 것**:
  - 인증을 인터셉터나 ArgumentResolver로 옮기면 응답이 바뀔 수 있다. 예: 지금은 `Authorization` 헤더가 없으면 Spring의 필수 헤더 검사 때문에 400이 온다.
  - 인증이 없는 API에 인증을 붙이는 것은 작동 변경이다. 1, 11, 13, 15~18, 22번에서 정한다.

### S-5. 같은 규칙이 여러 곳에 따로 있다

- **관련 항목**: open-questions 2, 20
- **구조 문제**:
  - 주문 금액(가격 × 주문 수량)을 두 곳에서 따로 계산한다: `OrderController.java:91`, `KakaoMessageClient.java:32`(2번).
  - 상품명 검사를 API는 `validate(name)`, 관리자 화면은 `validate(name, true)`로 부른다(20번, `ProductController.java:91`, `AdminProductController.java:47,80`). API와 관리자 화면이 같은 상품 저장 로직을 따로 가지고 있다.
- **구조를 바꿀 때 지킬 것**:
  - 주문 금액 계산을 한 곳으로 모아도 계산 방식(`int` 곱셈, 상품 가격 기준)은 그대로 둔다.
  - 상품 저장 로직을 합쳐도 "카카오" 상품명을 API는 막고 관리자 화면은 허용하는 차이를 유지한다.

### S-6. 쓰지 않는 의존성과 구현되지 않은 단계

- **관련 항목**: open-questions 8, 9
- **구조 문제**: `OrderController`가 `WishRepository`를 주입받지만 쓰지 않는다(9번). 주문 흐름 주석의 6단계 "cleanup wish"가 구현되지 않았다(8번).
- **구조를 바꿀 때 지킬 것**:
  - 9번은 "8번 결정에 따라 함께 정리"로 되어 있다. 8번이 정해지기 전에는 `wishRepository`를 지우지 않는다.
  - 위시 정리를 구현하는 것은 작동 변경이다.

### S-7. 주문 알림 실패를 조용히 무시한다

- **관련 항목**: open-questions 10
- **구조 문제**: 주문 알림 발송을 `catch (Exception ignored) {}`로 감싸서 모든 예외를 로그 없이 무시한다(`OrderController.java:104-113`).
- **구조를 바꿀 때 지킬 것**:
  - 주문 알림을 서비스나 다른 클래스로 옮겨도, 실패해도 주문은 201로 성공한다는 작동을 유지한다.
  - 카카오 액세스 토큰이 없으면 발송을 시도하지 않는다는 작동도 유지한다.
  - 이 부분은 인수 테스트가 없다(test-strategy 6장). 코드 리뷰로 확인한다.

---

## B. 버그와 작동 변경 후보

> T-1~T-5는 A의 이슈를, T-6, T-7은 C의 8(스타일 정리)을 작업으로 쪼개다가 나온 것이다. 하면 작동이 바뀌므로 C의 작업 목록에 넣지 않았고, 실시하지 않는다.
> 리팩터링을 하다가 새로 찾은 버그도 여기에 이어서 적는다.

### T-1. 주문하기에 트랜잭션 경계를 넣는다

- **관련**: A의 S-2, open-questions 3번, C의 6-3
- **바뀌는 작동**: 포인트가 부족해서 500이 오면 재고 차감도 되돌려진다. 지금은 재고가 줄어든 채 남는다.
- **영향**: 인수 테스트 `order.feature` 16-2가 실패한다.
- **상태**: 미결정, 실시하지 않음

### T-2. 예외 처리를 한 곳으로 모은다

- **관련**: A의 S-3, open-questions 3, 12, 19, 21, 24번
- **바뀌는 작동**: 주문과 관리자 회원 화면에서 500이던 `IllegalArgumentException`이 400이 될 수 있다. 관리자 화면에서 200으로 오류를 보여 주던 경우도 바뀔 수 있다.
- **영향**: 인수 테스트 `order.feature` 16-2, 16-3, `order-history.feature`, `admin-member-point.feature` 25-2, 25-3, `admin-member-update.feature` 24-2가 실패할 수 있다. 모두 지금 500을 확인하는 시나리오다.
- **상태**: 미결정, 실시하지 않음

### T-3. 인증 확인을 한 곳으로 모은다

- **관련**: A의 S-4, open-questions 1, 11, 13, 15~18, 22번
- **바뀌는 작동**: 인터셉터나 ArgumentResolver로 옮기면 `Authorization` 헤더가 없을 때 400이 아니라 401이 올 수 있다. 인증이 없는 API에 인증을 붙이면 로그인 토큰 없이 되던 등록, 수정, 삭제가 막힌다.
- **영향**: 로그인 토큰 없이 요청하는 인수 테스트(상품, 카테고리, 옵션, 관리자 화면)가 실패할 수 있다.
- **상태**: 미결정, 실시하지 않음

### T-4. 주문한 상품을 위시에서 지운다

- **관련**: A의 S-6, open-questions 8, 9번
- **바뀌는 작동**: 주문한 뒤 그 상품이 위시에서 사라진다. 지금은 그대로 남는다.
- **참고**: 쓰지 않는 `wishRepository`를 지우는 것은 작동 변경은 아니지만, open-questions 9번이 8번 결정에 묶여 있어서 C에 넣지 않았다.
- **상태**: 미결정, 실시하지 않음

### T-5. 주문 알림 실패를 로그로 남긴다

- **관련**: A의 S-7, open-questions 10번, C의 6-4
- **바뀌는 작동**: 주문 알림 발송이 실패하면 로그가 남는다. HTTP 응답은 바뀌지 않는다.
- **상태**: 미결정, 실시하지 않음

### T-6. JSON 필드 이름을 용어 사전에 맞춘다

- **관련**: C의 8-13, `AGENTS.md`의 "코드가 오해를 부르는 곳"
- **바뀌는 작동**: 요청과 응답의 필드 이름이 바뀐다. 예: 옵션의 `quantity`(재고)를 `stock`으로, 주문의 `message`를 `orderMessage`로, 로그인 응답의 `token`을 `loginToken`으로.
- **영향**: API를 쓰는 쪽과 인수 테스트가 깨진다. 예: 옵션 목록의 재고를 읽는 6-1, 11-1, 16-1~16-3
- **상태**: 미결정, 실시하지 않음

### T-7. DB 컬럼 이름을 용어 사전에 맞춘다

- **관련**: C의 8-13
- **바뀌는 작동**: `options.quantity` 컬럼을 `stock`으로 바꾼다. Flyway 마이그레이션이 새로 필요하다.
- **영향**: 인수 테스트는 재고를 API로 확인해서 바로 깨지지는 않는다. 하지만 운영 DB에 마이그레이션을 실행해야 하고, 되돌리려면 마이그레이션을 하나 더 만들어야 한다.
- **상태**: 미결정, 실시하지 않음

<!--
### T-번호. 제목

- **작동**:
- **확인한 방법**:
- **코드**: `파일:줄`
- **상태**: 미결정
-->

---

## C. 구조 변경 작업 목록

> 2차 정리. A의 S-1~S-7을 작은 작업 단위로 쪼갰다.
> 묶음은 셋으로 나뉜다. **서비스 계층 추출**은 1~7(카테고리, 상품, 옵션, 회원, 위시, 주문, 카카오 로그인), **스타일 정리**는 8, **불필요 코드 제거**는 9다. 0은 준비, 10은 마무리다.
> 하면 작동이 바뀌는 것(B의 T-1~T-5)은 넣지 않았다. S-2, S-4, S-6은 이번에 할 작업이 없고, A의 "지킬 것"만 따른다.

**서비스 계층 추출의 뜻** (사용자 결정, 2026-11-22)
- 컨트롤러의 비즈니스 로직을 서비스로 옮긴다. 컨트롤러는 요청 검증과 위임만 맡는다.
- 컨트롤러에 남는 것
  - 요청 검증: 요청 형식 검사(`@Valid`), 로그인 토큰으로 회원 찾기와 401(S-4, B의 T-3 때문에 이번에는 옮기지 않는다)
  - 위임: 서비스 호출, 그리고 결과를 HTTP 응답으로 바꾸는 일(상태 코드, `Location` 헤더, 관리자 화면에서 돌려줄 화면 이름과 화면에 넘길 값)
- 서비스로 옮기는 것: 조회, 존재 확인(404), 소유자 확인(403), 상품명과 옵션명 검사, 중복 확인, 재고와 포인트 차감, 저장, 주문 알림 발송 같은 업무 규칙과 흐름

**쪼갠 기준**
- 한 단위는 API 하나(컨트롤러 메서드 하나)를 서비스로 옮기는 것이다. 조회 둘이나 관리자 화면처럼 작고 함께 움직이는 API는 한 단위로 묶었다. 단위가 끝날 때마다 인수 테스트를 실행하고, 통과하면 커밋 하나로 남긴다. 커밋(`git add`, `git commit`)은 AI가 하고, push 같은 나머지 git 명령은 사용자가 한다(`AGENTS.md`).
- 한 단위에서는 한 가지만 바꾼다. 서비스로 옮기는 일과 중복을 합치는 일을 한 단위에 넣지 않는다.
- 응답 본문의 필드 이름, 메시지처럼 사용자가 보는 값은 바꾸지 않는다.
- 커밋 하나에는 목적 하나만 담는다. 커밋 메시지 한 줄로 설명할 수 없으면 단위를 더 쪼갠다.
- 커밋 메시지는 `refactor:`로 시작하고 끝에 `(구조 변경)`을 붙인다. 예: `refactor: 카테고리 목록 조회를 CategoryService로 옮김 (구조 변경)`
- 조회를 먼저 옮기고, 상태를 바꾸는 API는 나중에 옮긴다.
- API를 먼저 옮기고, 관리자 화면은 그 서비스를 다시 쓴다. 관리자 화면만의 차이 중 "카카오" 상품명 허용은 업무 규칙이라 서비스에서 판단하고(허용 여부를 인자로 받거나 관리자 화면용 메서드를 따로 둔다), 오류를 화면에 보여 주는 일(모델에 값 넣기, 같은 화면 돌려주기)은 컨트롤러에 남긴다.
- 인수 테스트가 없는 곳은 단위를 따로 빼고 "직접 확인 필요"를 적는다.
- 인수 테스트 명령: `./gradlew test --tests 'gift.acceptance.CucumberTest' --rerun-tasks`

### 0. 준비

| 번호 | 작업 | 관련 | 확인 |
|---|---|---|---|
| 0-1 | 인수 테스트 기준선 기록 (시나리오 수, 걸린 시간) | | 인수 테스트 전체. 완료: 47개 모두 통과 (2026-11-22, AI가 실행) |
| 0-2 | 서비스가 "없음(404)", "남의 것(403)"을 알리는 방법 정하기. 기존 예외 타입(`IllegalArgumentException`, `NoSuchElementException`)과 섞지 않는다 | S-3 | 사용자 결정. 완료: 새 예외 타입 (2026-11-22, 아래 "0-2 결정") |

#### 0-2 결정: 새 예외 타입

- **고른 것**: 서비스는 "없음"이면 `NotFoundException`, "남의 것"이면 `ForbiddenException`을 던진다. 두 예외를 받아 빈 본문 404, 403으로 바꾼다. (사용자 결정, 2026-11-22)
- **고르지 않은 것**: 서비스가 `Optional`을 돌려주는 방법. 위시 삭제처럼 404와 403이 둘 다 나오는 곳에서 어색하다.
- **지킬 것**:
  - 두 예외는 `RuntimeException`을 바로 상속한다. `IllegalArgumentException`이나 `NoSuchElementException`을 상속하면, 컨트롤러별 400 처리기에 잡히거나 관리자 화면의 500이 바뀔 수 있다.
  - 처리기는 이 두 예외만 다룬다. 기존 예외의 처리는 건드리지 않는다(B의 T-2와 다르다).
  - 응답은 지금의 `ResponseEntity.notFound().build()`, `ResponseEntity.status(403).build()`와 같게 빈 본문으로 한다.
  - 관리자 화면 컨트롤러에서는 쓰지 않는다. 관리자 화면은 지금처럼 `NoSuchElementException`, `IllegalArgumentException`을 던진다.
  - 401(로그인 토큰 확인)은 예외로 바꾸지 않고 컨트롤러에 그대로 둔다(S-4).
- **쓰일 곳** (지금 컨트롤러가 404, 403을 직접 돌려주는 곳):

  | 컨트롤러 | 404 | 403 |
  |---|---|---|
  | `CategoryController` | 수정 | |
  | `ProductController` | 조회, 등록(카테고리 없음), 수정(카테고리 없음, 상품 없음) | |
  | `OptionController` | 목록, 등록, 삭제(상품 없음, 옵션 없음) | |
  | `WishController` | 담기(상품 없음), 삭제(위시 없음) | 삭제(소유자 아님) |
  | `OrderController` | 주문하기(옵션 없음) | |

- **작동이 그대로인지 코드로 확인한 것**:
  - 404, 403을 돌려주는 곳은 모두 저장하기 전에 확인한다. 예외로 바꿔도 남는 상태가 달라지지 않는다. 주문하기의 "옵션 없음"도 재고 차감 전이다.
  - 관리자 화면은 이 예외를 던지지 않으므로 영향이 없다.
- **인수 테스트가 없는 404 경로**: 아래는 바꿔도 테스트가 실패하지 않는다. 해당 단위를 하기 전에 확인한다. 인수 테스트가 있는 곳은 4-3(없는 상품 조회), 6-2(없는 상품의 옵션 목록), 8-2(없는 상품 수정), 15-1(남의 위시 삭제 403)뿐이다. 빈 본문인지는 테스트가 확인하지 않을 수 있다.

  | 경로 | 관련 단위 |
  |---|---|
  | 없는 카테고리 수정 | 1-3 |
  | 없는 카테고리로 상품 등록. 7-4로 고정함 (2026-11-22). 상품명 검사가 먼저라는 순서도 7-5로 고정함 | 2-2 |
  | 없는 카테고리로 상품 수정. 8-3으로 고정함 (2026-11-22). 상품명 검사가 먼저라는 순서도 8-4로 고정함 | 2-3 |
  | 없는 상품에 옵션 등록. 11-3으로 고정함 (2026-11-22). 옵션명 검사가 먼저라는 순서도 11-4로 고정함 | 3-2 |
  | 다른 상품의 옵션 삭제. 12-3으로 고정함 (2026-11-22). "옵션 1개" 검사가 먼저라는 순서도 12-4로 고정함 | 3-3 |
  | 없는 상품을 위시에 담기. 14-3으로 고정함 (2026-11-22) | 5-2 |
  | 없는 위시 삭제. 15-2로 고정함 (2026-11-22). 403의 빈 본문도 15-3으로 고정함 | 5-3 |
  | 없는 옵션으로 주문하기 (요청으로는 확인함) | 6-3 |

  - **확인 방법**: 관련 단위를 시작하기 전에 `/acceptance-test`로 인수 테스트를 추가한다. (사용자 결정, 2026-11-22) 테스트 추가는 테스트 코드만 바꾸므로, 구조 변경 커밋과 따로 커밋한다.

- **만드는 때**: 예외 클래스와 처리기는 처음 쓰는 단위(1-3 카테고리 수정)에서 함께 만든다. 쓰지 않는 클래스만 먼저 넣는 커밋을 따로 만들지 않는다.
- **처리기를 둘 곳** (사용자 결정, 2026-11-22): `gift.common` 패키지에 새 예외만 다루는 `@RestControllerAdvice` 하나를 둔다. 1-3에서 `NotFoundException`과 `NotFoundExceptionHandler`를 만들었다. 5-3에서 `ForbiddenException`을 만들면서, 처리기를 두 예외를 함께 다루는 `ServiceExceptionHandler` 하나로 바꿨다.

### 1. 카테고리

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 1-1 | `CategoryService`를 만들고 목록 옮기기 | S-1 | | `category-view.feature`. 완료 (2026-11-22, [`03-category-list-service/task.md`](03-category-list-service/task.md)) |
| 1-2 | 등록 옮기기 | S-1 | 로그인 토큰 없이 201 | `category.feature`. 완료 (2026-11-22, [`04-category-create-service/task.md`](04-category-create-service/task.md)) |
| 1-3 | 수정 옮기기 | S-1 | 없는 카테고리는 404, 있으면 200 | `category.feature`. 완료 (2026-11-22, [`07-category-update-service/task.md`](07-category-update-service/task.md)) |
| 1-4 | 삭제 옮기기 | S-1 | 204 | `category.feature`. 완료 (2026-11-22, [`08-category-delete-service/task.md`](08-category-delete-service/task.md)) |

### 2. 상품

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 2-1 | `ProductService`를 만들고 목록, 조회 옮기기 | S-1 | 없는 상품은 404 | `product-view.feature`. 완료 (2026-11-22, [`09-product-read-service/task.md`](09-product-read-service/task.md)) |
| 2-2 | 등록 옮기기 | S-1, S-5 | 상품명 검사를 먼저 하고 400과 메시지 본문. "카카오" 허용 여부는 호출하는 쪽이 넘긴다 | `product.feature`. 완료 (2026-11-22, [`10-product-create-service/task.md`](10-product-create-service/task.md)) |
| 2-3 | 수정 옮기기 | S-1 | 상품명 검사, 카테고리 확인, 상품 확인 순서 | `product-update.feature`. 완료 (2026-11-22, [`11-product-update-service/task.md`](11-product-update-service/task.md)) |
| 2-4 | 삭제 옮기기 | S-1 | 204 | `product-delete.feature`. 완료 (2026-11-22, [`12-product-delete-service/task.md`](12-product-delete-service/task.md)) |
| 2-5 | 관리자 상품 화면의 목록, 삭제가 `ProductService` 쓰기 | S-1 | 302와 이동 주소 | `admin-product-list.feature`, `admin-product-delete.feature`. 완료 (2026-11-22, [`13-admin-product-list-delete-service/task.md`](13-admin-product-list-delete-service/task.md)) |
| 2-6 | 관리자 상품 화면의 등록, 수정이 `ProductService` 쓰기 | S-1, S-5 | "카카오" 상품명 허용, 상품명 오류는 화면 200, 없는 카테고리는 `NoSuchElementException`(500) | `admin-product-create.feature`, `admin-product-update.feature`. 수정 화면 열기(`GET /admin/products/{id}/edit`)는 직접 확인 필요. 완료 (2026-11-22, [`14-admin-product-create-update-service/task.md`](14-admin-product-create-update-service/task.md)) |

### 3. 옵션

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 3-1 | `OptionService`를 만들고 목록 옮기기 | S-1 | 없는 상품은 404 | `option-view.feature`. 완료 (2026-11-22, [`15-option-list-service/task.md`](15-option-list-service/task.md)) |
| 3-2 | 등록 옮기기 | S-1 | 옵션명 검사, 상품 확인, 중복 확인 순서. 400과 메시지 본문 | `option-create.feature`. 완료 (2026-11-22, [`16-option-create-service/task.md`](16-option-create-service/task.md)) |
| 3-3 | 삭제 옮기기 | S-1 | 상품 확인, "옵션 1개" 검사, 옵션 확인 순서 | `option-delete.feature`. 완료 (2026-11-22, [`17-option-delete-service/task.md`](17-option-delete-service/task.md)) |

### 4. 회원

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 4-1 | `MemberService`를 만들고 회원 가입 옮기기 | S-1 | 이미 가입한 이메일은 400과 영어 메시지 | `member.feature`. 완료 (2026-11-22, [`18-member-register-service/task.md`](18-member-register-service/task.md)) |
| 4-2 | 로그인 옮기기 | S-1 | 틀린 비밀번호와 없는 이메일에 같은 400과 메시지 | `login.feature`. 완료 (2026-11-22, [`19-member-login-service/task.md`](19-member-login-service/task.md)) |
| 4-3 | 관리자 회원 화면의 목록, 등록이 `MemberService` 쓰기 | S-1, S-3 | 이메일 중복이면 화면 200과 오류 문구 | `admin-member-list.feature`, `admin-member-create.feature`. 완료 (2026-11-22, [`20-admin-member-list-create-service/task.md`](20-admin-member-list-create-service/task.md)) |
| 4-4 | 관리자 회원 화면의 수정, 포인트 충전, 삭제가 `MemberService` 쓰기 | S-1, S-3 | 0 이하 충전과 없는 회원 수정은 500 | `admin-member-update.feature`, `admin-member-point.feature`, `admin-member-delete.feature`. 수정 화면 열기는 직접 확인 필요. 완료 (2026-11-22, [`21-admin-member-update-charge-delete-service/task.md`](21-admin-member-update-charge-delete-service/task.md)) |

### 5. 위시

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 5-1 | `WishService`를 만들고 목록 옮기기 | S-1 | 자기 위시만 | `wish-list.feature`. 완료 (2026-11-22, [`22-wish-list-service/task.md`](22-wish-list-service/task.md)) |
| 5-2 | 담기 옮기기 | S-1 | 새 위시는 201, 이미 담은 상품은 200과 기존 위시 | `wish-add.feature`. 완료 (2026-11-22, [`23-wish-add-service/task.md`](23-wish-add-service/task.md)) |
| 5-3 | 삭제 옮기기 | S-1, S-3 | 401(인증), 404(위시 없음), 403(소유자 아님) 순서 | `wish.feature`. 완료 (2026-11-22, [`24-wish-remove-service/task.md`](24-wish-remove-service/task.md)) |

인증 확인(`AuthenticationResolver` 호출과 401)은 컨트롤러에 그대로 두고, 서비스는 회원을 받는다(S-4).

### 6. 주문

주문은 바뀌기 쉬운 작동이 가장 많아서 가장 잘게 나눴다.

- 6-1, 6-3, 6-4는 카카오(주문 알림)와 관련이 있어서 2026-11-22에 이번 범위에서 뺐다(사용자 결정). 6-1은 주문 알림의 금액 계산을 함께 고치고, 6-3은 주문하기 안에서 주문 알림을 부르고, 6-4는 주문 알림 발송 클래스를 옮긴다. 7-1(카카오 로그인)도 같은 이유로 남아 있다.

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 6-1 | 주문 금액 계산(가격 × 주문 수량)을 한 메서드로 모으고, 주문하기와 주문 알림이 그 메서드를 쓰기 | S-5 | `int` 곱셈, 상품 가격 기준 | `order.feature`. 주문 알림 문구는 직접 확인 필요 |
| 6-2 | `OrderService`를 만들고 주문 내역 옮기기 | S-1 | 자기 주문만 | `order-history.feature`. 완료 (2026-11-22, [`25-order-history-service/task.md`](25-order-history-service/task.md)) |
| 6-3 | 주문하기 옮기기 | S-1, S-2, S-3 | `@Transactional` 없음. 재고 저장, 포인트 차감 저장, 주문 저장 순서와 각 `save()` 유지. `IllegalArgumentException`은 500. `wishRepository`는 그대로 둔다 | `order.feature`, `order-history.feature` |
| 6-4 | 주문 알림 발송을 별도 클래스로 옮기기 | S-7 | 카카오 액세스 토큰이 없으면 보내지 않음. 실패해도 주문은 201, 로그 없음 | 인수 테스트 없음. 직접 확인 필요 |

### 7. 카카오 로그인

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 7-1 | 콜백의 회원 찾기, 회원 가입, 카카오 액세스 토큰 저장을 서비스로 옮기기 | S-1 | 같은 이메일의 회원이 있으면 그 회원에 저장. 응답은 200과 로그인 토큰 | 인수 테스트 없음. 사용자가 카카오 로그인으로 직접 확인 |

### 8. 스타일 정리

프로젝트 전반의 스타일 불일치를 정리하고, 코드 안의 이름을 용어 사전(`docs/glossary.md`)에 맞춘다. 도구로 해결할 수 있는 스타일은 포매터와 린트를 쓴다.

- **순서** (사용자 결정, 2026-11-22): 카카오 관련 6-1, 6-3, 6-4, 7-1이 남은 채로 지금 시작한다. 카카오 관련 파일(`OrderController`, `KakaoMessageClient`, `KakaoAuthController`, `KakaoLoginClient`, `KakaoLoginProperties`)에는 포매터(8-3)만 적용하고, 사람이 고치는 단위(8-7~8-16)에서는 뺀다. 그 파일들은 추출이 끝난 뒤에 다시 본다.
- **포매터 검사** (사용자 결정, 2026-11-22): 8-2에서는 설정만 넣고 `check`에서는 빼 둔다(`enforceCheck = false`). 포매터를 모두 적용한 뒤 마지막 단위(8-17)에서 검사를 켠다. 그래서 모든 커밋에서 `./gradlew build`가 통과한다.
- 한 단위에는 규칙 하나만 담는다.
- 용어 사전에 맞추는 이름은 코드 안의 이름만 바꾼다. JSON 필드, DB 컬럼, 관리자 화면 템플릿이 읽는 엔티티 속성(`product.name`, `member.point` 등)처럼 사용자가 보는 이름은 바꾸지 않는다(B의 T-6, T-7).
- `orElse(null)`과 null 검사는 서비스로 옮기면서 0-2의 새 예외로 바뀌므로 따로 단위를 만들지 않았다.

**정한 것** (2026-11-22)

| 결정 | 고른 것 | 이유 |
|---|---|---|
| 포매터 | Spotless와 palantir-java-format | 4칸 들여쓰기라 지금 코드와 가장 비슷해서 바뀌는 줄이 적다. google-java-format은 2칸이라 거의 모든 줄이 바뀐다 (사용자 결정) |
| 린트 | Checkstyle. 처음에는 쓰지 않는 import, `*` import처럼 작은 규칙만 켠다 | 사용자 결정 |
| 지역 변수 표기 | 타입을 적고(`var`을 쓰지 않음), 지역 변수에 `final`을 붙이지 않는다 | 지금 코드에서 더 많은 쪽이다. `var`은 3개 파일, `final` 지역 변수는 4개 파일에만 있다 (AI 추천, 사용자가 맡김) |
| 클래스 주석(`@author`, `@since`) | 정하지 않음 | 지금은 건너뛰기로 했다 (사용자 결정). 8-12를 할 때 다시 묻는다 |

**도구로 해결하는 것**

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 8-1 | `.editorconfig` 추가 (UTF-8, LF, 4칸 들여쓰기, 파일 끝 줄바꿈) | | 코드는 바꾸지 않는다 | 인수 테스트. 완료 (2026-11-22, [`31-add-editorconfig/task.md`](31-add-editorconfig/task.md)) |
| 8-2 | Spotless와 palantir-java-format 설정을 `build.gradle.kts`에 추가. 적용은 아직 하지 않는다 | | `enforceCheck = false`로 `check`에서 빼 둔다. 검사는 8-17에서 켠다 | 빌드, 인수 테스트. 완료 (2026-11-22, [`32-add-spotless-config/task.md`](32-add-spotless-config/task.md)) |
| 8-3 | 포매터를 `src/main`에 적용 (`spotlessApply`) | | 줄 모양만 바뀐다. 바뀐 파일 수와 줄 수를 보여 준다 | 인수 테스트. 완료 (2026-11-22, [`33-format-main/task.md`](33-format-main/task.md)) |
| 8-4 | 포매터를 `src/test`에 적용. 바뀔 모양을 보고 사용자가 `src/test`는 포매터에서 빼기로 정해서, Spotless 대상을 `src/main/java`로 좁히는 일로 바꿨다 (2026-11-22) | | RestAssured의 given, when, then 들여쓰기가 어떻게 바뀌는지 먼저 보여 주고 확인받는다 | 인수 테스트. 완료 (2026-11-22, [`34-format-test/task.md`](34-format-test/task.md)) |
| 8-5 | Checkstyle 설정 추가. 위반 목록만 보고하고 고치지 않는다 | | 빌드가 실패하지 않도록 처음에는 경고로 둔다 | 빌드. 완료 (2026-11-22, [`35-add-checkstyle/task.md`](35-add-checkstyle/task.md)). 위반 0개 |
| 8-6 | Checkstyle 위반을 규칙마다 고치기 (규칙 하나가 한 단위) | | 8-5의 목록을 보고 단위를 나눈다 | 인수 테스트. 8-5의 규칙 3개로는 위반이 없어서 할 일이 없다. 규칙을 더 켤지 사용자가 정한다 |

**사람이 고치는 스타일**

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 8-7 | 생성자가 하나인 클래스의 `@Autowired` 지우기 (`MemberController`, `AdminMemberController`, `AuthenticationResolver`, `JwtProvider`) | | 주입은 그대로 된다 | 인수 테스트. 완료 (2026-11-22, [`36-remove-redundant-autowired/task.md`](36-remove-redundant-autowired/task.md)) |
| 8-8 | 지역 변수 표기를 "정한 것"대로 통일 (`var`을 쓰는 `WishController`, `OrderController`, `KakaoMessageClient`, `final`을 쓰는 4개 파일) | | | 인수 테스트. `KakaoMessageClient`는 직접 확인 필요. 카카오 관련 파일을 뺀 부분 완료 (2026-11-22, [`37-unify-local-variable-style/task.md`](37-unify-local-variable-style/task.md)). `OrderController`, `KakaoMessageClient`는 6-3, 6-4 뒤에 |
| 8-9 | `@RequestMapping(path = ...)`를 `@RequestMapping("...")`로 통일 (`KakaoAuthController`, `OptionController`) | | 주소는 그대로 | 인수 테스트. 카카오 로그인은 직접 확인 필요. `OptionController` 완료 (2026-11-22, [`38-unify-mapping-path-style/task.md`](38-unify-mapping-path-style/task.md)). `KakaoAuthController`는 7-1 뒤에 |
| 8-10 | `ResponseEntity.status(401)`, `status(403)`을 `HttpStatus` 상수로 통일 (`OrderController`, `WishController`) | | 상태 코드와 빈 본문 그대로 | 인수 테스트. `WishController`와 `ServiceExceptionHandler` 완료 (2026-11-22, [`39-use-httpstatus-constants/task.md`](39-use-httpstatus-constants/task.md)). `OrderController`는 6-3 뒤에 |
| 8-11 | `Collectors.toList()`를 `.toList()`로 통일 (`OptionController`, 3-1 뒤에는 `OptionService`) | | 응답 JSON은 같다. 돌려주는 목록을 고칠 수 없게 되는 차이는 응답에 드러나지 않는다 | 인수 테스트. 완료 (2026-11-22, [`40-use-stream-tolist/task.md`](40-use-stream-tolist/task.md)) |
| 8-12 | 클래스 주석 통일 (`@author brian.kim`, `@since 1.0`이 `auth`, `member` 패키지의 8개 파일에만 있음) | | 시작할 때 방법을 묻는다 | 코드 읽기 |

**용어 사전에 맞추는 이름** (코드 안의 이름만 바꾼다)

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 8-13 | `Option`의 `quantity`, `getQuantity()`, `subtractQuantity()`를 재고(stock) 이름으로 | | `@Column(name = "quantity")`로 DB 컬럼 유지. `OptionRequest`, `OptionResponse`의 JSON 필드 `quantity` 유지 | 인수 테스트 (재고를 보는 6-1, 11-1, 16-1~16-3). 6-3 뒤로 미룸 (2026-11-22): `subtractQuantity()`를 카카오 관련 파일인 `OrderController`의 주문하기가 불러서, 이름을 바꾸면 그 파일을 고쳐야 한다. 필드와 getter만 먼저 바꾸면 한 클래스 안에 두 이름이 섞여서, 6-3 뒤에 한꺼번에 한다 |
| 8-14 | 주문 처리의 지역 변수 `price`를 `totalPrice`(주문 금액)로 | S-5 | 6-1과 겹치면 6-1 뒤에 한다 | 인수 테스트 |
| 8-15 | `sendKakaoMessageIfPossible`, `KakaoMessageClient`를 주문 알림(order notification) 이름으로 | S-7 | 6-4 뒤에 한다. 카카오 API 주소와 알림 문구는 그대로 | 인수 테스트 없음. 직접 확인 필요 |
| 8-16 | 주석의 "JWT token", "service JWT", "access token"을 로그인 토큰, 카카오 액세스 토큰으로 (`JwtProvider`, `TokenResponse`, `KakaoAuthController`) | | 주석만 바꾼다. `KakaoAuthController`는 7-1 뒤에 한다 | 코드 읽기. `JwtProvider`, `TokenResponse` 완료 (2026-11-22, [`41-login-token-comments/task.md`](41-login-token-comments/task.md)) |

**마지막 단위**

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 8-17 | 포매터 검사 켜기(`enforceCheck`를 지워서 `check`에 `spotlessCheck`가 들어가게 함) | | 8-3, 8-4로 모든 파일에 포매터를 적용한 뒤에 한다. 검사 대상은 `src/main/java`뿐이다(8-4). 켠 뒤 `./gradlew build`가 통과해야 한다 | 빌드. 완료 (2026-11-22, [`42-enable-spotless-check/task.md`](42-enable-spotless-check/task.md)) |

### 9. 불필요 코드 제거

IDE나 정적 분석 도구가 "미사용"으로 표시하는 것을 지운다. 지우기 전에 아래 세 가지 근거를 확인하고, 하나라도 걸리면 지우지 않고 사용자에게 묻는다.

1. **주변 주석이나 TODO에 의도가 있는가**: 나중에 쓰려고 둔 것이라는 표시가 있으면 지우지 않는다.
2. **`git blame`으로 누가 왜 추가했는가**: 커밋 메시지와 그 커밋에서 함께 바뀐 파일을 본다. 이유를 알 수 없으면 "알 수 없음"으로 적는다.
3. **4단계(작동 변경)와 충돌하지 않는가**: B의 T-번호 후보가 그 코드를 쓸 예정이면 지우지 않는다.

- 서비스 계층 추출(1~7)이 끝난 뒤에 한다. 추출하면서 쓰지 않게 되는 import, 필드, 주석이 새로 생기기 때문이다.
- 한 단위에는 지우는 대상 하나만 담는다.

**찾은 방법** (2026-11-22, AI가 실행)
- IDE(VS Code)의 진단: Java 진단이 하나도 오지 않았다. Java 언어 서버가 결과를 주지 않아서 IDE의 "미사용" 표시는 쓸 수 없었다.
- 스크립트로 `src/main/java`를 검사했다.
  - 쓰지 않는 import: 없음
  - 선언에서만 나오는 메서드: 15개가 잡혔지만 모두 실제로 쓰인다. 컨트롤러의 API 메서드는 Spring이 부르고, `Member.getPoint()`는 관리자 화면 템플릿이 `member.point`로 읽고, `main`은 시작점이다.
  - 선언과 생성자에서만 나오는 필드: `OrderController.wishRepository`
- `TODO`, `FIXME`: 없음
- 빌드 설정: Kotlin 소스(`*.kt`)가 하나도 없는데 Kotlin 플러그인, ktlint, Kotlin 라이브러리가 있다.

**후보와 근거**

| 후보 | 주석, TODO | `git blame` | 4단계와 충돌 | 판단 |
|---|---|---|---|---|
| `OrderController`의 `wishRepository` (import, 필드, 생성자 인자, 대입) | 주문 흐름 주석 `// 6. cleanup wish`에 위시 정리를 하려던 의도가 있다 | `55ca9e4` (2026-02-18, "feat: set up the project"). 처음 프로젝트를 만든 커밋이라 이유는 적혀 있지 않다 | 충돌한다. T-4(주문한 상품을 위시에서 지운다)가 이 필드를 쓸 것이다. open-questions 8, 9번도 미결정 | **지우지 않는다.** T-4가 정해진 뒤에 다시 본다 |
| ktlint 플러그인과 `ktlint { }` 설정 | 없음 | `55ca9e4`, 이유 없음 | 없음. 다만 8(스타일 정리)에서 Spotless와 Checkstyle을 쓰기로 해서 겹친다 | 지울 후보. 8-2 뒤에 한다 |
| Kotlin 플러그인 3개(`jvm`, `plugin.spring`, `plugin.jpa`), `kotlin { }`, `allOpen { }` | 없음 | `55ca9e4`, 이유 없음 | 없음 | 지울 후보. **사용자 결정 필요**: 처음 만든 커밋이 Java와 Kotlin을 모두 쓸 수 있게 준비한 것일 수 있다 |
| Kotlin 라이브러리 `jackson-module-kotlin`, `kotlin-reflect`, `kotlin-test-junit5` | 없음 | `55ca9e4`, 이유 없음 | 없음 | 위 Kotlin 플러그인과 같이 정한다 |
| 빈 폴더 표시 `src/main/kotlin/gift/.gitkeep`, `src/test/kotlin/gift/.gitkeep` | 없음 | `55ca9e4`, 이유 없음 | 없음 | Kotlin 플러그인과 같이 정한다 |
| `src/test/java/gift/.gitkeep` | 없음 | `55ca9e4`, 이유 없음 | 없음 | 지울 후보. 이제 이 폴더에 테스트 코드가 있어서 필요 없다 |
| `src/main/resources/static/.gitkeep` | 없음 | `55ca9e4`, 이유 없음 | 없음 | 남긴다. 정적 파일을 둘 Spring 기본 폴더라서, 지워도 얻는 것이 없다 |
| 코드와 같은 말을 되풀이하는 주석 (`// auth check`, `// check auth`, `// check product` 등) | 주석 자체가 대상이다 | `55ca9e4` | 없음. 단, 주문 흐름 주석(1~7단계)은 open-questions 8번의 근거라서 대상에서 뺀다 | 서비스 계층 추출 뒤에 남은 것만 지울 후보 |

**작업 단위**

| 번호 | 작업 | 관련 | 지킬 것 | 확인 |
|---|---|---|---|---|
| 9-1 | 서비스 계층 추출이 끝난 뒤 미사용을 다시 찾기. 8-5의 Checkstyle(쓰지 않는 import)과 위 스크립트를 다시 돌리고, 후보표를 고친다 | | 찾기만 하고 지우지 않는다 | 결과를 보여 주고 확인받는다. 완료 (2026-11-22, 아래 "9-1 결과") |
| 9-2 | ktlint 플러그인과 `ktlint { }` 지우기 | 8-2 | 8-2(Spotless) 뒤에 한다 | 빌드, 인수 테스트. 8-2 뒤로 미룸 (사용자 결정, 2026-11-22) |
| 9-3-1 | Kotlin 플러그인 3개(`jvm`, `plugin.spring`, `plugin.jpa`)와 `kotlin { }`, `allOpen { }` 지우기. `java` 플러그인을 직접 넣는다 | | 지금은 `kotlin("jvm")`이 `java` 플러그인을 대신 켜 주고 있어서, 빼기만 하면 Java가 컴파일되지 않는다. ktlint(9-2)는 남긴다 | 빌드, 인수 테스트. 완료 (2026-11-22, [`26-remove-kotlin-plugins/task.md`](26-remove-kotlin-plugins/task.md)) |
| 9-3-2 | Kotlin 라이브러리 3개(`jackson-module-kotlin`, `kotlin-reflect`, `kotlin-test-junit5`) 지우기 | | `jackson-module-kotlin`은 Kotlin 클래스에만 쓰여서, Java 응답 JSON은 바뀌지 않아야 한다 | 빌드, 인수 테스트. 완료 (2026-11-22, [`27-remove-kotlin-libraries/task.md`](27-remove-kotlin-libraries/task.md)) |
| 9-3-3 | Kotlin 빈 폴더 표시 `src/main/kotlin/gift/.gitkeep`, `src/test/kotlin/gift/.gitkeep` 지우기 | | | 빌드. 완료 (2026-11-22, [`28-remove-kotlin-source-folders/task.md`](28-remove-kotlin-source-folders/task.md)) |
| 9-4 | `src/test/java/gift/.gitkeep` 지우기 | | | 빌드. 완료 (2026-11-22, [`29-remove-test-java-gitkeep/task.md`](29-remove-test-java-gitkeep/task.md)) |
| 9-5 | 코드와 같은 말을 되풀이하는 주석 지우기 | S-1 | 주문 흐름 주석(1~7단계)과 주문하기 안의 단계 주석은 남긴다(6-3 전) | 코드 읽기, 인수 테스트. 완료 (2026-11-22, [`30-remove-redundant-comments/task.md`](30-remove-redundant-comments/task.md)) |

#### 9-1 결과 (2026-11-22, AI가 실행, 사용자가 결과 확인)

- **시점** (사용자 결정): 서비스 계층 추출 가운데 카카오 관련 6-1, 6-3, 6-4, 7-1이 남아 있다. 그래서 남은 단위와 겹치지 않는 것만 지운다. 주문하기와 카카오 로그인 코드는 건드리지 않는다.
- **Checkstyle**: 8-5를 아직 하지 않아서 쓰지 못했다. 스크립트로만 찾았다.
- **쓰지 않는 import**: `src/main`, `src/test` 모두 없음
- **쓰지 않는 필드와 메서드**: `OrderController.wishRepository` 하나(보류). 그 밖에 잡힌 것은 모두 실제로 쓰인다. 엔티티의 `id`는 JPA가 쓰고, API 메서드와 `ServiceExceptionHandler`의 메서드는 Spring이 부르고, `Member.getPoint()`는 관리자 화면 템플릿이 읽고, `main`은 시작점이다.
- **되풀이 주석(9-5 대상)**: `WishController`의 `// check auth` 3곳, `WishService`의 `// check product`, `// check duplicate`, `OrderController.getOrders()`의 `// auth check`
- **남기는 주석**: 주문 흐름 주석과 주문하기 안의 단계 주석(open-questions 8번의 근거이고, 6-3이 남아 있음), `Order`와 `Wish`의 `// primitive FK` 주석(필드를 엔티티로 잇지 않은 이유를 설명함), `Member`의 `// point deduction for order payment`(포인트 차감을 주문 결제에만 쓴다는 뜻을 담음)
- **Kotlin 설정(9-3)** (사용자 결정): 지운다. `git blame`으로는 프로젝트를 처음 만든 커밋(`55ca9e4`)에서 들어왔고, 이유는 적혀 있지 않다.
| (보류) | `OrderController`의 `wishRepository` 지우기 | S-6 | B의 T-4와 open-questions 8, 9번이 정해진 뒤에 다시 본다 | |

### 10. 마무리

| 번호 | 작업 | 관련 | 확인 |
|---|---|---|---|
| 10-1 | 컨트롤러에 Repository 주입이 남았는지 확인 (`OrderController`의 `wishRepository`는 B의 T-4 결정 전까지 남는다) | S-1, S-6 | 코드 읽기 |
| 10-2 | 줄 번호가 바뀐 문서 정리 (`AGENTS.md`의 "코드가 오해를 부르는 곳" 표 등) | | 사용자 확인 후 |

### 진행 기록

1-1부터는 작업마다 `docs/work/` 아래에 폴더를 만들고, 그 안의 `task.md`에 작업 목록과 결과를 적는다. 폴더 번호는 `03`부터 이어서 매긴다(예: 1-1은 `03-category-list-service`). 여기에는 폴더가 없는 준비 단위의 결과만 적는다.

| 단위 | 날짜 | 명령 | 걸린 시간 | 결과 | 출처 |
|---|---|---|---|---|---|
| 0-1 | 2026-11-22 | `.\gradlew.bat test --tests 'gift.acceptance.CucumberTest' --rerun-tasks` | 명령 전체 19.5초, 테스트 13.1초 | 47개 중 통과 47, 실패 0 | AI가 실행 |

- 0-1 메모: 첫 시나리오(23-1)만 7.9초다. 서버를 띄우는 시간이 함께 잡힌 것으로 보인다. 나머지는 0.03~1.1초다.
