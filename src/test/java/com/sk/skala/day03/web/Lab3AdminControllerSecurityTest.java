package com.sk.skala.day03.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.sk.skala.day03.audit.AuditLogService;
import com.sk.skala.day03.config.Lab3PropertiesConfig;
import com.sk.skala.day03.security.Lab3SecurityConfig;
import com.sk.skala.day03.service.RefundService;

/** 관리자 승인 API가 일반 사용자와 비로그인 사용자에게 열리지 않는지 확인한다. */
@WebMvcTest(controllers = Lab3AdminController.class, properties = "lab3.enabled=true")
@Import({Lab3AdminController.class, Lab3SecurityConfig.class, Lab3PropertiesConfig.class})
@ContextConfiguration(classes = Lab3AdminControllerSecurityTest.TestApplication.class)
class Lab3AdminControllerSecurityTest {

    @Autowired MockMvc mvc;
    @MockitoBean RefundService refunds;
    @MockitoBean AuditLogService audit;

    /** JPA를 제외한 Web MVC 슬라이스의 시작점. 실제 보안 설정과 컨트롤러만 검증한다. */
    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class TestApplication {
    }

    @Test
    void anonymousCannotReadPendingTickets() throws Exception {
        mvc.perform(get("/lab3/admin/tickets/pending"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "user1", roles = "USER")
    void normalUserCannotReadPendingTickets() throws Exception {
        mvc.perform(get("/lab3/admin/tickets/pending"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanReadPendingTickets() throws Exception {
        when(refunds.pending()).thenReturn(List.of());
        mvc.perform(get("/lab3/admin/tickets/pending"))
                .andExpect(status().isOk());
    }
}
