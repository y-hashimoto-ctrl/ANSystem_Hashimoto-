package jp.co.ansystem.attendance.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiSessionInterceptorTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void protectedApiRejectsRequestsWithoutSession() throws Exception {
        mockMvc.perform(get("/api/attendance-notices"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void demoLoginIsNotRegisteredOutsideDevProfile() throws Exception {
        mockMvc.perform(get("/api/auth/demo-users"))
                .andExpect(status().isNotFound());
    }

    @Test
    void stateChangingApiRequiresCsrfToken() throws Exception {
        MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) csrfResult.getRequest().getSession(false);

        mockMvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isForbidden());
    }
}
