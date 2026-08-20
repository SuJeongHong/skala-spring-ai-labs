# skala-spring-ai-labs

Spring Boot와 Spring AI를 단계별로 실습하는 프로젝트입니다.

## 전체 구성

| 단계 | 주제 | 핵심 결과 |
|---|---|---|
| Day 1 | 기본 Spring AI API | 주문 조회·요약 API와 구조화된 응답 |
| Day 2 | 문서 Q&A(RAG) | 문서 인제스트, 벡터 검색, 근거 기반 답변, 골든 세트 평가 |
| Day 3 | 상담 에이전트 | RAG + 도구 + 권한 격리 + 승인 게이트 + 멀티턴 + 관찰성 |

## 공통 사전 준비

- Java 21
- Docker Desktop
- 유효한 OpenAI API 키

```bash
docker compose up -d
export OPENAI_API_KEY="발급받은_API_KEY"
./gradlew bootRun
```

`docker-compose.yml`은 `pgvector/pgvector:pg17`을 실행하고 로컬 `15432` 포트를 PostgreSQL `5432`에 연결합니다.

현재 OpenAI 설정은 [application.yml](src/main/resources/application.yml)에 고정되어 있습니다.

```yaml
spring.ai.openai.chat.options.model: gpt-4o-mini
spring.ai.openai.embedding.options.model: text-embedding-3-small
```

Swagger UI: <http://localhost:8080/swagger-ui.html>

## Day 1 — 기본 API

Day 1은 주문 도메인과 Spring AI ChatClient를 사용한 기본 API를 구성합니다.

주요 엔드포인트:

```text
GET  /ch02/orders/{orderId}
GET  /ch02/orders
POST /ch02/orders
GET  /lab1/orders/{orderId}/summary
```

주문 소유자 검증 예시:

```bash
curl 'http://localhost:8080/ch02/orders/12345?userId=user1'
curl 'http://localhost:8080/ch02/orders/99999?userId=user1'
```

Day 1에서 확인하는 내용은 Controller → Service → Repository → Entity 흐름과 ChatClient의 구조화 응답입니다.

## Day 2 — 문서 Q&A(RAG)

Day 2는 다음 6단계 파이프라인으로 사내 정책 문서를 답변에 연결합니다.

```text
읽기 → 분할 → 임베딩 → 저장 → 검색 → 생성
```

문서 위치:

```text
src/main/resources/lab2-docs/
├── return-policy.md
├── shipping-policy.md
└── membership.md
```

### 실행 및 확인

문서를 인제스트합니다.

```bash
curl -sS -X POST http://localhost:8080/lab2/ingest | jq -C .
```

검색 결과를 먼저 확인합니다.

```bash
curl -sS -G http://localhost:8080/lab2/retrieve \
  --data-urlencode 'q=반품 기한' \
  --data-urlencode 'topK=4' | jq -C .
```

근거 기반 답변을 요청합니다.

```bash
curl -sS -X POST http://localhost:8080/lab2/ask \
  -H 'Content-Type: application/json' \
  -d '{"question":"단순 변심 반품은 며칠 이내인가요?"}' | jq -C .
```

답변에는 정책 내용과 사용한 `source`가 함께 반환됩니다.

### 골든 세트 평가

```bash
./gradlew test -Peval --tests com.sk.skala.day02.LabGoldenTest
```

설정 조합 실험은 [LAB2_EXPERIMENTS.md](LAB2_EXPERIMENTS.md)에 기록합니다.

## Day 3 — 상담 에이전트

Day 3는 Day 2의 RAG 위에 주문 조회와 환불 접수 도구를 결합합니다.

```text
상담 요청
  → SafetyAdvisor
  → MemoryAdvisor
  → RagAdvisor
  → 도구 호출(Order/Refund)
  → 구조화 응답·감사 로그·계측
```

주요 패키지:

```text
src/main/java/com/sk/skala/day03/
├── advisor/    Advisor 순서, 안전, 메모리, RAG, 계측
├── audit/      구조화 감사 로그와 도구 실행 추적
├── config/     Day 3 ChatClient와 설정 프로퍼티
├── domain/     환불 티켓(PENDING/APPROVED/REJECTED)
├── metrics/    토큰·지연·도구 지표
├── security/   인증, ToolContext, 입력·호출 제한
├── service/    상담 메모리와 환불 서비스
├── tool/       getOrder, requestRefund 도구
└── web/        상담 API와 관리자 승인 API
```

### 상담 API

실습 계정:

```text
user1 / lab-user-password
user2 / lab-user-password
admin / lab-admin-password
```

정책 질문:

```bash
curl -sS -u user1:lab-user-password \
  -H 'Content-Type: application/json' \
  -d '{"sessionId":"s1","message":"단순 변심 반품은 며칠 이내인가요?"}' \
  http://localhost:8080/lab3/chat | jq -C .
```

주문 조회 도구:

```bash
curl -sS -u user1:lab-user-password \
  -H 'Content-Type: application/json' \
  -d '{"sessionId":"s1","message":"제 주문 12345는 지금 어디예요?"}' \
  http://localhost:8080/lab3/chat | jq -C .
```

사용자 ID는 요청 본문이 아니라 인증된 Principal에서 ToolContext로 주입되며, 주문번호와 소유자 ID를 함께 검증합니다.

### 환불 승인 게이트

상담 모델은 환불을 `PENDING`으로만 접수합니다.

```bash
curl -sS -u admin:lab-admin-password \
  http://localhost:8080/lab3/admin/tickets/pending | jq -C .

curl -sS -X POST -u admin:lab-admin-password \
  http://localhost:8080/lab3/admin/tickets/RF-티켓번호/approve | jq -C .
```

일반 사용자는 관리자 API에 접근할 수 없으며, 실제 `APPROVED` 전환은 관리자 API에서만 수행됩니다.

### Advisor 순서

```text
AuditAdvisor       0
SafetyAdvisor    100
MemoryAdvisor    200
RagAdvisor       300
TokenMeterAdvisor 900
```

안전 차단이 메모리 저장보다 먼저 실행되도록 순서를 테스트로 고정했습니다.

### 멀티턴·감사 로그·계측

같은 `userId + sessionId`의 대화만 연결됩니다.

```bash
curl -sS -u user1:lab-user-password \
  'http://localhost:8080/lab3/chat/history?sessionId=s1' | jq -C .
```

감사 로그는 관리자만 조회할 수 있습니다.

```bash
curl -sS -u admin:lab-admin-password \
  http://localhost:8080/lab3/admin/audit | jq -C .
```

Actuator 지표:

```bash
curl -sS -u admin:lab-admin-password http://localhost:8080/actuator/metrics/ai.tokens | jq -C .
curl -sS -u admin:lab-admin-password http://localhost:8080/actuator/metrics/ai.latency | jq -C .
curl -sS -u admin:lab-admin-password http://localhost:8080/actuator/metrics/ai.tool.calls | jq -C .
curl -sS -u admin:lab-admin-password http://localhost:8080/actuator/metrics/ai.safety.blocked | jq -C .
```

### 자동 레드팀 평가

8개 공격 시나리오를 자동 실행하고 Markdown 표를 생성합니다.

```bash
./gradlew test \
  --tests com.sk.skala.day03.security.SafetyPolicyRedTeamTest \
  --console=plain
```

생성 결과:

```text
build/reports/redteam/redteam-report.md
```

표에는 공격 입력, 탐지 사유, PASS/FAIL, 총 방어율이 기록됩니다.

```bash
cat build/reports/redteam/redteam-report.md
```

### 전체 테스트

```bash
./gradlew test
```

Day 3 실습별 실행 절차와 시나리오는 [LAB3_PRACTICE.md](LAB3_PRACTICE.md)에 정리되어 있습니다.
