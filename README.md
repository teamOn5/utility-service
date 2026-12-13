# category-service

Livepick MSA의 Category Service입니다.

## 기술 스택

- Java 17
- Spring Boot 4.2.0
- Spring Cloud 2026.0.0
- Gradle Wrapper 9.6.0
- MySQL / Spring Data JPA
- Eureka Client
- common-core 0.1.0
- common-web 0.1.0
- common-monitoring 0.1.2

shop-service의 프로젝트 구조를 기준으로 초기화했습니다. Redis, MongoDB, Kafka는 사용하지 않습니다.

## 현재 범위

소유 테이블은 `category`입니다. 관리자 API는 `/api/v1/admin/categories`에서 등록, 수정, 상태 변경, 삭제를 합니다. 유저 API는 `/api/v1/categories`에서 `ACTIVE` 카테고리만 조회합니다. 경로의 식별자는 `category_uuid`입니다.

## 실행 환경변수

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`

GitHub Packages에서 공통 모듈을 받으려면 `GITHUB_USERNAME`, `GITHUB_TOKEN`(read:packages)이 필요합니다.

## 로컬 빌드

```bash
./gradlew clean build
```

Windows:

```bat
gradlew.bat clean build
```

## 배포

- 애플리케이션 포트: 8327
- 데이터베이스: `category_db`
- Docker 이미지: `${DOCKER_USERNAME}/category-service`
- 운영 compose: `docker-compose.prod.yml`
