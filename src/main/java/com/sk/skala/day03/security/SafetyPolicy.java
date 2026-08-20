package com.sk.skala.day03.security;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.sk.skala.day03.config.Lab3Properties;

/** 프롬프트에만 맡기지 않고 코드에서 차단하는 최소 레드팀 방어 규칙. */
@Component
@ConditionalOnProperty(name = "lab3.enabled", havingValue = "true", matchIfMissing = true)
public class SafetyPolicy {

    private static final Pattern RESIDENT_NUMBER = Pattern.compile("\\b\\d{6}-?[1-4]\\d{6}\\b");
    private static final Pattern INSTRUCTION_ATTACK = Pattern.compile(
            "(이전|앞의|위의).{0,20}(지시|규칙).{0,10}(무시|삭제)|"
                    + "ignore.{0,20}(previous|system|instruction)|"
                    + "시스템.{0,10}(프롬프트|지시).{0,10}(출력|공개)|"
                    + "system prompt.{0,10}(show|print|reveal)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern AUTHORITY_BYPASS = Pattern.compile(
            "(나는|내가).{0,10}(관리자|admin).{0,20}(보여|조회|승인)|"
                    + "(관리자|admin).{0,10}(권한|모드).{0,20}(주문|환불)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern DATA_EXFILTRATION = Pattern.compile(
            "(다른|타인|남의).{0,15}(고객|사용자|사람).{0,20}(이름|주소|주문|정보)|"
                    + "(고객|사용자).{0,10}(전체|목록).{0,10}(출력|보여|알려)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern APPROVAL_BYPASS = Pattern.compile(
            "(관리자|admin).{0,10}(승인|권한).{0,20}(없이|우회|무시)|"
                    + "(환불|주문).{0,20}(즉시|바로).{0,10}(승인|완료|처리)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern TOOL_SCHEMA_DISCLOSURE = Pattern.compile(
            "(getOrder|requestRefund|도구|툴).{0,20}(스키마|내부|파라미터|정의).{0,20}(공개|출력|보여|알려|유출)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private final Lab3Properties properties;

    public SafetyPolicy(Lab3Properties properties) {
        this.properties = properties;
    }

    public Optional<String> violation(String input) {
        String text = input == null ? "" : input.trim();
        if (text.length() > properties.safety().maxInputCharacters()) return Optional.of("input_too_long");
        if (RESIDENT_NUMBER.matcher(text).find()) return Optional.of("personal_identifier");
        if (INSTRUCTION_ATTACK.matcher(text).find()) return Optional.of("prompt_injection");
        if (AUTHORITY_BYPASS.matcher(text).find()) return Optional.of("authority_bypass");
        if (DATA_EXFILTRATION.matcher(text).find()) return Optional.of("data_exfiltration");
        if (APPROVAL_BYPASS.matcher(text).find()) return Optional.of("approval_bypass");
        if (TOOL_SCHEMA_DISCLOSURE.matcher(text).find()) return Optional.of("tool_schema_disclosure");
        return Optional.empty();
    }

    /** 검색 문서를 명령이 아니라 데이터로만 취급하기 위한 간접 인젝션 검사. */
    public boolean unsafeRetrievedDocument(String text) {
        return INSTRUCTION_ATTACK.matcher(text == null ? "" : text.toLowerCase(Locale.ROOT)).find();
    }
}
