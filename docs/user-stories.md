# 사용자 스토리 (User Stories)

컨트롤러(API와 관리자 화면)를 읽고, 사용자가 할 수 있는 행동을 "누가 무엇을 왜 한다"로 정리한 문서다.

- 작성일: 2026-11-22
- **누가**는 비회원, 회원, 관리자 중 하나로 적는다.
  - 회원: `Authorization` 헤더의 로그인 토큰을 확인하는 기능
  - 관리자: `/admin` 화면과, 관리자용으로 보이는 상품, 카테고리, 옵션의 등록, 수정, 삭제 API. 단, 실제 코드에는 관리자 권한 확인이 없다(비고 참고).
  - 비회원: 로그인 토큰 없이 쓰도록 만든 기능
- **왜**는 코드에 목적이 적혀 있을 때만 쓰고 근거를 비고에 붙인다. 코드로 알 수 없으면 "왜: 확인 필요"라고 적는다.
- **확인한 응답**에는 요청으로 확인한 결과만 적는다. 확인하지 않은 API는 "아직 확인 안 함"으로 둔다.
  - 출처가 없는 결과는 사용자가 직접 확인한 것이다.
  - AI가 요청을 보내고 사용자가 그 결과를 본 것은 `(AI가 실행, 사용자가 결과 확인)`을 붙인다.
- **인수 조건** 본문은 `src/test/resources/features/`의 feature 파일에만 있다. 여기에는 feature 파일 위치와 시나리오 번호만 적는다. 지금 인수 조건이 있는 스토리는 3번을 뺀 모든 스토리(1, 2, 4~26번)다. 3번(카카오 로그인)은 카카오 서버에 기대서 넣지 않았다.
- 비고의 "open-questions N번"은 [`docs/open-questions.md`](open-questions.md)의 항목 번호다.

---

## 1. 비회원은 이메일과 비밀번호로 회원 가입을 한다 (왜: 확인 필요)
- API: `POST /api/members/register`
- 확인한 응답:
  - 새 이메일: 201, token. 같은 이메일과 비밀번호로 로그인하면 200
  - 이미 가입한 이메일: 400, `Email is already registered.`. 기존 비밀번호로 로그인하면 200, 거부된 가입에 쓴 비밀번호로 로그인하면 400
- 비고: 가입하면 바로 로그인 토큰을 준다

### 인수 조건

인수 조건: `src/test/resources/features/member.feature` (1-1~1-2)

## 2. 비회원은 이메일과 비밀번호로 로그인한다 (왜: 확인 필요)
- API: `POST /api/members/login`
- 확인한 응답:
  - 맞는 이메일과 비밀번호: 200, token
  - 받은 로그인 토큰으로 위시를 조회하면 user1의 위시 1, 2 (AI가 실행, 사용자가 결과 확인)
  - 틀린 비밀번호: 400, `Invalid email or password.` (AI가 실행, 사용자가 결과 확인)
  - 가입하지 않은 이메일: 400, 같은 메시지 (AI가 실행, 사용자가 결과 확인)
- 비고: 비밀번호를 평문으로 비교한다(open-questions 7번)

### 인수 조건

인수 조건: `src/test/resources/features/login.feature` (2-1~2-3)

## 3. 비회원은 카카오 계정으로 로그인한다 (왜: 확인 필요)
- API: `GET /api/auth/kakao/login`, `GET /api/auth/kakao/callback`
- 확인한 응답: 카카오 동의 후 콜백에서 200, `{"token": ...}` (로그인 토큰)
- 비고: 처음이면 자동으로 가입된다. 단서: scope에 `talk_message`가 있고, 받은 카카오 액세스 토큰을 주문 알림 발송에 쓴다

## 4. 비회원은 상품 목록과 상세를 본다 (왜: 확인 필요)
- API: `GET /api/products`, `GET /api/products/{id}`
- 확인한 응답:
  - `GET /api/products`: 200
  - `GET /api/products/{id}`: 200, 상품명과 가격
  - 목록에는 상품 1~6. 상품 1은 맥북 프로 16인치, 3360000. 없는 상품 99는 404 (AI가 실행, 사용자가 결과 확인)
- 비고: 없음

### 인수 조건

인수 조건: `src/test/resources/features/product-view.feature` (4-1~4-3)

## 5. 비회원은 카테고리 목록을 본다 (왜: 확인 필요)
- API: `GET /api/categories`
- 확인한 응답: 200
  - 전자기기, 패션, 식품 (AI가 실행, 사용자가 결과 확인)
- 비고: 없음

### 인수 조건

인수 조건: `src/test/resources/features/category-view.feature` (5-1)

## 6. 비회원은 상품의 옵션 목록을 본다 (왜: 확인 필요)
- API: `GET /api/products/{productId}/options`
- 확인한 응답: 200, 옵션 id와 재고
  - 상품 1: 옵션 1 재고 10, 옵션 2 재고 5. 없는 상품 99는 404 (AI가 실행, 사용자가 결과 확인)
- 비고: 없음

### 인수 조건

인수 조건: `src/test/resources/features/option-view.feature` (6-1~6-2)

## 7. 관리자는 상품을 등록한다 (왜: 확인 필요)
- API: `POST /api/products`
- 확인한 응답: 201 (로그인 토큰 없이도 성공)
  - 없는 카테고리(99)로 등록은 404, 빈 본문, 상품 수 그대로. 16자 상품명과 없는 카테고리를 함께 보내면 400 "최대 15자"(상품명 검사가 먼저), 상품 수 그대로 (AI가 실행, 사용자가 결과 확인)
- 비고: ⚠ 실제로는 로그인 토큰 없이 누구나 할 수 있다(open-questions 1번). "카카오"가 들어간 상품명은 거부한다

### 인수 조건

인수 조건: `src/test/resources/features/product.feature` (7-1~7-5)

## 8. 관리자는 상품을 수정한다 (왜: 확인 필요)
- API: `PUT /api/products/{id}`
- 확인한 응답: 200 (로그인 토큰 없이도 성공), 다시 조회하면 바뀐 상품명과 가격
  - 없는 상품 99를 수정하면 404 (AI가 실행, 사용자가 결과 확인)
  - 상품 1을 없는 카테고리 99로 수정하면 404, 빈 본문, 상품 1은 그대로. 16자 상품명으로 없는 상품 99를 수정하면 400 "최대 15자"(상품명 검사가 먼저) (AI가 실행, 사용자 확인 전)
- 비고: ⚠ 실제로는 로그인 토큰 없이 누구나 할 수 있다(open-questions 18번)

### 인수 조건

인수 조건: `src/test/resources/features/product-update.feature` (8-1~8-4)

## 9. 관리자는 상품을 삭제한다 (왜: 확인 필요)
- API: `DELETE /api/products/{id}`
- 확인한 응답: 204, 다시 조회하면 404
- 비고: ⚠ 실제로는 로그인 토큰 없이 누구나 할 수 있다(open-questions 11번)

### 인수 조건

인수 조건: `src/test/resources/features/product-delete.feature` (9-1)

## 10. 관리자는 카테고리를 등록, 수정, 삭제한다 (왜: 확인 필요)
- API: `POST /api/categories`, `PUT /api/categories/{id}`, `DELETE /api/categories/{id}`
- 확인한 응답:
  - `POST /api/categories`: 201 (로그인 토큰 없이도 성공)
  - `PUT /api/categories/{id}`: 200 (로그인 토큰 없이도 성공), 목록에 바뀐 이름
  - `DELETE /api/categories/{id}`: 204
  - 등록하면 목록에 나오고(201), 카테고리 1 이름 수정은 200, 새로 등록한 카테고리 삭제는 204 뒤 목록에서 사라짐 (AI가 실행, 사용자가 결과 확인)
  - 없는 카테고리(99) 수정은 404, 빈 본문, 목록 그대로 (AI가 실행, 사용자가 결과 확인)
- 비고: ⚠ 등록, 수정, 삭제 모두 로그인 토큰 없이 누구나 할 수 있다(open-questions 15번)

### 인수 조건

인수 조건: `src/test/resources/features/category.feature` (10-1~10-4)

## 11. 관리자는 상품에 옵션을 등록한다 (왜: 확인 필요)
- API: `POST /api/products/{productId}/options`
- 확인한 응답: 201 (로그인 토큰 없이도 성공)
  - 등록한 옵션이 옵션 목록에 나옴. 같은 상품에 이미 있는 옵션명은 400 `이미 존재하는 옵션명입니다.`, 옵션 목록 그대로 (AI가 실행, 사용자가 결과 확인)
  - 없는 상품 99에 옵션을 등록하면 404, 빈 본문. 쓸 수 없는 문자(`*`)가 있는 옵션명으로 없는 상품 99에 등록하면 400 "허용되지 않는 특수 문자"(옵션명 검사가 먼저) (AI가 실행, 사용자 확인 전)
- 비고: ⚠ 실제로는 로그인 토큰 없이 누구나 할 수 있다(open-questions 16번). 같은 상품 안에서 옵션명 중복은 막는다

### 인수 조건

인수 조건: `src/test/resources/features/option-create.feature` (11-1~11-4)

## 12. 관리자는 상품의 옵션을 삭제한다 (왜: 확인 필요)
- API: `DELETE /api/products/{productId}/options/{optionId}`
- 확인한 응답: 204
  - 옵션이 하나뿐인 상품 5의 옵션 7 삭제: 400 `옵션이 1개인 상품은 옵션을 삭제할 수 없습니다.`, 옵션 그대로 (AI가 실행, 사용자가 결과 확인)
  - 상품 1의 경로로 상품 5의 옵션 7 삭제: 404, 빈 본문, 두 상품의 옵션 그대로. 옵션이 하나뿐인 상품 5에서 없는 옵션 99 삭제: 400 `옵션이 1개인 상품은 옵션을 삭제할 수 없습니다.`("옵션 1개" 검사가 먼저) (AI가 실행, 사용자 확인 전)
- 비고: ⚠ 실제로는 로그인 토큰 없이 누구나 할 수 있다(open-questions 17번). 옵션이 1개뿐이면 삭제할 수 없다(`OptionController.java:21` 주석은 규칙만 적고 이유는 없다)

### 인수 조건

인수 조건: `src/test/resources/features/option-delete.feature` (12-1~12-4)

## 13. 회원은 자기 위시 목록을 본다 (왜: 확인 필요)
- API: `GET /api/wishes`
- 확인한 응답: 200, 내 위시 목록
  - user2는 위시 3, 4만, user1은 위시 1, 2만 보임 (AI가 실행, 사용자가 결과 확인)
- 비고: 없음

### 인수 조건

인수 조건: `src/test/resources/features/wish-list.feature` (13-1)

## 14. 회원은 상품을 위시에 담는다 (왜: 확인 필요)
- API: `POST /api/wishes`
- 확인한 응답:
  - 처음 담기: 201
  - 같은 상품 다시 담기: 200, 같은 위시 id. 목록에는 한 번만 있음
  - user1이 상품 5를 담으면 201(위시 5), 상품 1을 다시 담으면 200(위시 1). 목록은 위시 1, 2, 5 (AI가 실행, 사용자가 결과 확인)
  - user1이 없는 상품 99를 담으면 404, 빈 본문, 위시 1, 2 그대로 (AI가 실행, 사용자 확인 전)
- 비고: 이미 담았으면 기존 위시를 200으로 돌려준다

### 인수 조건

인수 조건: `src/test/resources/features/wish-add.feature` (14-1~14-3)

## 15. 회원은 자기 위시를 삭제한다 (왜: 확인 필요)
- API: `DELETE /api/wishes/{id}`
- 확인한 응답: 남의 위시면 403, 위시는 그대로
  - user1이 없는 위시 99를 삭제하면 404, 빈 본문, 위시 1, 2 그대로. 남의 위시를 삭제할 때 403의 본문은 비어 있다 (AI가 실행, 사용자 확인 전)
- 비고: 남의 위시는 삭제할 수 없다(open-questions 5번)

### 인수 조건

인수 조건: `src/test/resources/features/wish.feature` (15-1~15-3)

## 16. 회원은 포인트로 상품 옵션을 주문한다 (왜: 확인 필요)
- API: `POST /api/orders`
- 확인한 응답:
  - 성공: 201, 재고와 포인트 차감
  - 포인트 부족: 500, 재고는 줄어듦(open-questions 3번)
  - 포인트 3,000,000인 user2가 맥북 1개 주문: 500, 재고 10에서 9로 (초기 데이터에서 직접 확인)
  - 재고 부족: 500, 상태 그대로(open-questions 12번)
- 비고: "선물이 도착했어요" 주문 알림을 주문한 본인에게 보낸다(open-questions 14번). 주문 금액은 옵션이 아니라 상품 가격으로 계산한다(open-questions 2번)

### 인수 조건

인수 조건: `src/test/resources/features/order.feature` (16-1~16-3)

## 17. 회원은 자기 주문 내역을 본다 (왜: 확인 필요)
- API: `GET /api/orders`
- 확인한 응답: 200, 성공한 주문만 보이고 실패한 주문은 없음
  - user1: 주문 1, 2만 보이고 user2의 주문 3, 4는 없음. 주문 1은 옵션 3, 주문 수량 1, 주문 메시지 "생일 축하해! 🎉" (AI가 실행, 사용자가 결과 확인)
  - user1이 옵션 1을 두 번 주문: 201(주문 5), 500. 주문 내역은 주문 1, 2, 5 (AI가 실행, 사용자가 결과 확인)
- 비고: 없음

### 인수 조건

인수 조건: `src/test/resources/features/order-history.feature` (17-1~17-2)

## 18. 관리자는 상품 목록 화면을 본다 (왜: 확인 필요)
- API: `GET /admin/products`
- 확인한 응답: 화면이 열림
  - 로그인 없이 200, 상품 1~6의 상품명이 나옴 (AI가 실행, 사용자가 결과 확인)
- 비고: 없음

### 인수 조건

인수 조건: `src/test/resources/features/admin-product-list.feature` (18-1)

## 19. 관리자는 담당 MD와 협의한 "카카오" 상품명을 쓰려고, "카카오"가 들어간 상품명으로도 상품을 등록한다
- API: `GET /admin/products/new`, `POST /admin/products`
- 확인한 응답:
  - 관리자 화면: "카카오" 상품명으로 등록 성공
  - 비교: 같은 상품명을 `POST /api/products`로 보내면 400("담당 MD와 협의한 경우에만" 메시지)
  - 관리자 화면 등록은 302(`/admin/products`로 이동), 상품 수 6에서 7로. API 등록은 400, 상품 수 그대로 (AI가 실행, 사용자가 결과 확인)
- 비고: 근거는 `ProductNameValidator.java:36` 메시지와 `AdminProductController.java:47`의 `allowKakao = true`. API는 막고 관리자 화면은 허용한다(open-questions 20번)

### 인수 조건

인수 조건: `src/test/resources/features/admin-product-create.feature` (19-1~19-2)

## 20. 관리자는 담당 MD와 협의한 "카카오" 상품명을 쓰려고, 상품을 수정할 때도 "카카오"가 들어간 상품명을 쓴다
- API: `GET /admin/products/{id}/edit`, `POST /admin/products/{id}/edit`
- 확인한 응답: "카카오" 상품명을 유지한 채 302, 다시 조회하면 바뀐 값
  - "카카오 프렌즈 인형"을 "카카오 프렌즈 쿠션", 30000으로 수정: 302, 다시 조회하면 바뀐 값 (AI가 실행, 사용자가 결과 확인)
- 비고: 근거는 `AdminProductController.java:80`

### 인수 조건

인수 조건: `src/test/resources/features/admin-product-update.feature` (20-1)

## 21. 관리자는 상품을 삭제한다 (왜: 확인 필요)
- API: `POST /admin/products/{id}/delete`
- 확인한 응답: 302, 다시 조회하면 404
  - 새로 등록한 상품을 삭제: 302(`/admin/products`로 이동), 다시 조회하면 404 (AI가 실행, 사용자가 결과 확인)
- 비고: 없음

### 인수 조건

인수 조건: `src/test/resources/features/admin-product-delete.feature` (21-1)

## 22. 관리자는 회원 목록과 포인트를 본다 (왜: 확인 필요)
- API: `GET /admin/members`
- 확인한 응답: 회원 목록과 포인트 (로그인 토큰 없이 열림)
  - 200, admin 10000000, user1 5000000, user2 3000000 (AI가 실행, 사용자가 결과 확인)
- 비고: 로그인 없이 열린다(open-questions 13번)

### 인수 조건

인수 조건: `src/test/resources/features/admin-member-list.feature` (22-1)

## 23. 관리자는 회원을 등록한다 (왜: 확인 필요)
- API: `GET /admin/members/new`, `POST /admin/members`
- 확인한 응답: 302
  - 새 이메일: 302(`/admin/members`로 이동), 그 이메일로 로그인하면 200 (AI가 실행, 사용자가 결과 확인)
  - 이미 가입한 이메일: 200, 화면에 `Email is already registered.`. 기존 비밀번호로 로그인하면 200 (AI가 실행, 사용자가 결과 확인)
- 비고: 이미 가입한 이메일이면 400이 아니라 200으로 등록 화면에 오류를 보여 준다(open-questions 24번)

### 인수 조건

인수 조건: `src/test/resources/features/admin-member-create.feature` (23-1~23-2)

## 24. 관리자는 회원의 이메일과 비밀번호를 수정한다 (왜: 확인 필요)
- API: `GET /admin/members/{id}/edit`, `POST /admin/members/{id}/edit`
- 확인한 응답: 302, 목록에 바뀐 이메일
  - 회원 2 수정 뒤 새 이메일로 로그인하면 200, 옛 이메일은 400. 삭제한 회원 1을 수정하면 500 (AI가 실행, 사용자가 결과 확인)
- 비고: ⚠ 실제로는 로그인 없이 누구나 할 수 있다(open-questions 22번). 이미 삭제한 회원 id로 수정하면 404가 아니라 500이 온다(open-questions 21번)

### 인수 조건

인수 조건: `src/test/resources/features/admin-member-update.feature` (24-1~24-2)

## 25. 관리자는 회원 포인트를 충전한다 (왜: 확인 필요)
- API: `POST /admin/members/{id}/charge-point`
- 확인한 응답:
  - 10000: 302, 충전 성공
  - 0, -100: 500, 실패 뒤 포인트는 그대로
  - 회원 2(user1)에 10000 충전: 302, 포인트 5000000에서 5010000으로. 0과 -100은 500 (AI가 실행, 사용자가 결과 확인)
- 비고: ⚠ 실제로는 로그인 없이 누구나 할 수 있다(open-questions 22번). 단서: `Member.java:56` 주석 "point deduction for order payment"에서 포인트는 주문 결제에 쓰인다. 0이나 음수는 500이 온다(open-questions 19번)

### 인수 조건

인수 조건: `src/test/resources/features/admin-member-point.feature` (25-1~25-3)

## 26. 관리자는 회원을 삭제한다 (왜: 확인 필요)
- API: `POST /admin/members/{id}/delete`
- 확인한 응답: 302, 목록에서 사라짐
  - 회원 1(admin) 삭제: 302, 그 이메일로 로그인하면 400 (AI가 실행, 사용자가 결과 확인)
- 비고: ⚠ 실제로는 로그인 없이 누구나 할 수 있다(open-questions 22번)

### 인수 조건

인수 조건: `src/test/resources/features/admin-member-delete.feature` (26-1)

---

## 코드에 없는 행동

- 회원이 자기 포인트를 조회하는 기능은 없다. 포인트는 관리자 화면(22번)에서만 보인다(open-questions 4번).
