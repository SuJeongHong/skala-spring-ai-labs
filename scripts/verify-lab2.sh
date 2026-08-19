#!/usr/bin/env bash

set -uo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
SECTION="${1:-}"

usage() {
    echo "사용법: ./scripts/verify-lab2.sh 6"
    echo "  6  골든 세트 평가 결과를 간단히 출력"
}

run_golden_evaluation() {
    local chunk_size="${LAB2_CHUNK_SIZE:-400}"
    local top_k="${LAB2_TOP_K:-4}"
    local threshold="${LAB2_SIMILARITY_THRESHOLD:-0.3}"
    local result_xml="${PROJECT_DIR}/build/test-results/test/TEST-com.sk.skala.day02.LabGoldenTest.xml"
    local eval_log
    local marker
    local gradle_status
    local score
    local passed
    local total

    echo "▶ 6. 골든 세트 평가"
    echo "설정 : Lab2 평가 설정 chunkSize=${chunk_size} topK=${top_k} threshold=${threshold}"

    if [[ -z "${OPENAI_API_KEY:-}" ]]; then
        echo "결과 : 실행하지 못함"
        echo "판정 : FAIL — OPENAI_API_KEY가 설정되지 않았습니다."
        return 2
    fi

    if ! nc -z localhost 15432 >/dev/null 2>&1; then
        echo "결과 : 실행하지 못함"
        echo "판정 : FAIL — pgvector가 실행 중이 아닙니다. docker compose up -d를 먼저 실행하세요."
        return 2
    fi

    eval_log="$(mktemp "${TMPDIR:-/tmp}/lab2-eval.XXXXXX")"
    marker="$(mktemp "${TMPDIR:-/tmp}/lab2-marker.XXXXXX")"

    (
        cd "${PROJECT_DIR}"
        LAB2_CHUNK_SIZE="${chunk_size}" \
        LAB2_TOP_K="${top_k}" \
        LAB2_SIMILARITY_THRESHOLD="${threshold}" \
        ./gradlew test -Peval \
            --tests com.sk.skala.day02.LabGoldenTest \
            --rerun-tasks
    ) >"${eval_log}" 2>&1
    gradle_status=$?

    score=""
    if [[ -f "${result_xml}" && "${result_xml}" -nt "${marker}" ]]; then
        score="$(sed -n 's/.*골든 세트 통과: \([0-9][0-9]*\/[0-9][0-9]*\).*/\1/p' "${result_xml}" | tail -1)"
    fi

    if [[ -z "${score}" ]]; then
        echo "결과 : 평가 결과를 읽지 못했습니다."
        echo "판정 : FAIL — Gradle 실행 로그의 마지막 부분입니다."
        tail -12 "${eval_log}"
        rm -f "${eval_log}" "${marker}"
        return "${gradle_status:-1}"
    fi

    passed="${score%/*}"
    total="${score#*/}"
    echo "결과 : ${score}"

    if (( passed >= 8 )); then
        echo "판정 : PASS — 골든 세트 8/10 이상"
        rm -f "${eval_log}" "${marker}"
        return 0
    fi

    echo "판정 : FAIL — 골든 세트 8/10 미만"
    rm -f "${eval_log}" "${marker}"
    return 1
}

case "${SECTION}" in
    6)
        run_golden_evaluation
        ;;
    *)
        usage
        exit 1
        ;;
esac
