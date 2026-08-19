# skala-spring-ai-labs

## Day 2 문서 Q&A 실행

필수 조건은 Docker와 유효한 OpenAI API 키다.

```bash
docker compose up -d
export OPENAI_API_KEY=발급받은_API_KEY
./gradlew bootRun
```

서버가 시작되면 다음 순서로 확인한다.

```bash
curl -X POST http://localhost:8080/lab2/ingest
curl -G http://localhost:8080/lab2/retrieve \
  --data-urlencode 'q=반품 기한' \
  --data-urlencode 'topK=4'
curl -X POST http://localhost:8080/lab2/ask \
  -H 'Content-Type: application/json' \
  -d '{"question":"단순 변심 반품은 며칠 이내인가요?"}'
```

Swagger UI는 <http://localhost:8080/swagger-ui.html>에서 확인할 수 있다.

골든 테스트는 OpenAI 모델을 호출하므로 기본 테스트에서는 제외된다. DB가 실행 중이고
`OPENAI_API_KEY`가 설정된 상태에서만 다음 명령으로 평가한다.

```bash
./gradlew test -Peval --tests com.sk.skala.day02.LabGoldenTest
```

보고서 캡처용으로 설정과 평가 결과만 간단히 보려면 다음 검증 스크립트를 사용한다.

```bash
./scripts/verify-lab2.sh 6
```

청크 크기와 top-k 조합은 [LAB2_EXPERIMENTS.md](LAB2_EXPERIMENTS.md)에 기록한다.
