# 공통 모듈 (`com.msa.common.*`)

GitHub Packages(`https://maven.pkg.github.com/teamon5/common-module`)에서 받는다.
사용 전에 실제 클래스와 메서드를 확인하고, 구현을 추측하지 않는다. 받은 jar는 `~/.gradle/caches/modules-2/files-2.1/com.teamon5/`에 있다.
공통 모듈이 이미 제공하는 기능은 서비스 안에 다시 구현하지 않는다.

## 사용 버전 (`build.gradle`)

| 모듈 | 버전 | 패키지 |
|---|---|---|
| common-core | 0.3.0 | `com.msa.common.core` |
| common-web | 0.2.0 | `com.msa.common.web` |
| common-monitoring | 0.1.2 | `com.msa.common.monitoring` |
| common-event | 1.10.0 | `com.msa.common.event` |
| common-auth | 0.3.1 | `com.msa.common.auth` |

## common-core 0.3.0 (`com.msa.common.core`)

- `error`
  - `ErrorCode`: `status()`, `code()`, `message()`
  - `CommonErrorCode`: 공통 에러 코드
    - 요청: `INVALID_INPUT`, `INVALID_TYPE_VALUE`, `MISSING_PARAMETER`, `INVALID_JSON`
    - 인증·권한: `UNAUTHORIZED`, `FORBIDDEN`
    - 리소스: `NOT_FOUND`, `METHOD_NOT_ALLOWED`, `CONFLICT`, `ALREADY_DELETED`
    - 서버: `INTERNAL_SERVER_ERROR`, `EXTERNAL_SERVICE_ERROR`
  - `BusinessException(errorCode)`, `(errorCode, detail)`, `(errorCode, cause)`, `getErrorCode()`
  - `ErrorCodeValidator.validate(ErrorCode[])`: 서비스 전용 에러 코드 검증
  - `ServerErrorEvent`, `ServerErrorNotifier`: 서버 에러 알림 (사용 전 시그니처 확인)
- `page`
  - `PageConstants`: `DEFAULT_PAGE=0`, `DEFAULT_SIZE=20`, `MAX_SIZE=100`
  - `PageResult<T>` (record): `of(content, page, size, totalElements)`, `map()`, `hasNext()`, `totalPages()`
  - `CursorResult<T>` (record): `of(content, nextCursor)`, `map()`, `hasNext()`
- `type`: `MediaType`, `ShopRole`, `UserRole`

## common-web 0.2.0 (`com.msa.common.web`)

- `response`
  - `ApiResponse<T>`: `status`, `code`, `message`, `data`, `errors`, `timestamp`
  - `ApiResponses`
    - `ok(data)`, `ok()`, `created(data)`
    - `fail(errorCode)`, `fail(errorCode, List<FieldErrorResponse>)`
    - 반환형은 `ResponseEntity<ApiResponse<T>>`
  - `FieldErrorResponse`, `SuccessCode`
- `exception.GlobalExceptionHandler`
  - 자동 설정(`CommonWebAutoConfiguration`)으로 등록된다.
  - `BusinessException`, 검증 예외, 타입 불일치, 404, 405, 그 밖의 `Exception`을 처리한다.
  - 같은 예외를 처리하는 `@RestControllerAdvice`를 서비스 안에 만들지 않는다.

## common-monitoring 0.1.2 (`com.msa.common.monitoring`)

EnvironmentPostProcessor가 가장 낮은 우선순위로 아래 기본값을 넣는다. 이 설정들을 `application.yaml`에 다시 작성하지 않는다.

- `management.endpoints.web.exposure.include=health,info,prometheus`
- `management.metrics.tags.application=${spring.application.name}`
- `management.metrics.distribution.percentiles-histogram.http.server.requests=true`
- `eureka.instance.metadata-map[prometheus.scrape|prometheus.path]`
- `eureka.instance.prefer-ip-address=true`

## common-event 1.10.0 (`com.msa.common.event`)

Kafka 이벤트의 공통 봉투(envelope)와 토픽 이름, 도메인별 이벤트 타입을 제공한다.

- 공통
  - `EventEnvelope<T extends EventPayload>` (record): `of(payload)`, `of(payload, occurredAt)`, `kafkaKey()`
  - `EventPayload`: `eventType()`, `aggregateType()`, `aggregateUuid()`
  - `AggregateType`: `LIVE`, `COUPON`, `PRODUCT`, `ORDER`, `PAYMENT`, `SHOP`, `USER`, `EXAMPLE`
  - `EventJson`, `EventErrorCode`
- `EventTopics`: `LIVE_EVENTS`, `COUPON_EVENTS`, `SHOP_EVENTS`, `ORDER_EVENTS`, `PRODUCT_EVENTS`, `PAYMENT_EVENTS`, `AUTH_EVENTS`, `EXAMPLE_EVENTS`
- 도메인 패키지: `auth`, `coupon`, `live`, `order`, `payment`, `product`, `shop`, `example`
  - 각 패키지에 `XxxEvent`(인터페이스)와 `XxxEventType`, 구체 이벤트 클래스가 있다.
  - 예: `order.OrderCreatedEvent`, `live.LiveStartedEvent`, `payment.PaymentApprovedEvent`

**문의(inquiry) 도메인 이벤트는 common-event에 없다.** `InquiryEvent` 등을 임의로 만들지 않는다. 필요하면 개발자에게 먼저 문의한다.

## common-auth 0.3.1 (`com.msa.common.auth`)

- `AuthUser` (record): `accountId()`(UUID), `role()`(`UserRole`), `hasAnyRole(...)`
- `CurrentUser`: 컨트롤러 파라미터에서 인증 사용자를 주입받는 어노테이션 (`required()`)
- `RequireRole`: 역할 제한 어노테이션 (`UserRole[] value()`), `RequireRoleInterceptor`가 검사한다.
- `AccessRule`, `AccessRuleFilter`, `AuthContextHolder`, `AuthHeaders`, `AuthErrorResponses`
- 내부 통신: `internal.InternalToken`, `InternalTokenSigner`, `InternalTokenFilter`, `InternalTokenFeignInterceptor`, `InternalFeignConfig`
- 자동 설정: `CommonAuthAutoConfiguration`

인증 헤더 값과 사용자 식별 방식은 `AuthHeaders`를 기준으로 확인한다. 임의로 헤더 이름을 정하지 않는다.
