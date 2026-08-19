# Day 2 실험표

각 조합은 similarity threshold 0.3을 고정하고 한 번에 하나의 값만 바꾼다. 서버에서 수동 실험할 때는
청크 크기를 바꾼 뒤 `POST /lab2/ingest`를 다시 호출한다. 아래 골든 테스트는 문서를 자동으로 두 번 재인제스트한다.

| 조합 | 청크 | top-k | 저장 청크(return/shipping/member) | 통과율 / 관찰 |
|---|---:|---:|---|---|
| A (기준) | 400 | 4 | 3 / 2 / 3 | 9/10 — 구어체 반품 질문의 검색 결과가 비었음 |
| B (작게) | 200 | 4 | 5 / 5 / 5 | 9/10 — 같은 질문에 하자 규정의 `30일` 청크를 골라 오답 |
| C (크게) | 800 | 4 | 2 / 1 / 2 | 9/10 — 구어체 반품 질문의 검색 결과가 비었음 |
| D (넓게) | 400 | 8 | 3 / 2 / 3 | 9/10 — threshold를 넘는 후보가 없어 top-k 확대 효과 없음 |

평가 명령은 `./gradlew test -Peval --tests com.sk.skala.day02.LabGoldenTest`이다.
각 실행에서 통과 문항 수, 실패 질문, 잘못된 출처, 응답 시간을 함께 기록한다.

```bash
# A
LAB2_CHUNK_SIZE=400 LAB2_TOP_K=4 ./gradlew test -Peval --tests com.sk.skala.day02.LabGoldenTest
# B
LAB2_CHUNK_SIZE=200 LAB2_TOP_K=4 ./gradlew test -Peval --tests com.sk.skala.day02.LabGoldenTest
# C
LAB2_CHUNK_SIZE=800 LAB2_TOP_K=4 ./gradlew test -Peval --tests com.sk.skala.day02.LabGoldenTest
# D
LAB2_CHUNK_SIZE=400 LAB2_TOP_K=8 ./gradlew test -Peval --tests com.sk.skala.day02.LabGoldenTest
```

초기 threshold 0.5에서는 정상 질문 7건의 검색 결과도 비어 3/10이었다. 점수 분포를
확인해 threshold만 0.3으로 낮추자 9/10으로 개선되어 이를 기준값으로 채택했다.
