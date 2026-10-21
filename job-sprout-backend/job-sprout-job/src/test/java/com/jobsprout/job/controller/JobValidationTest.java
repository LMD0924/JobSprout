package com.jobsprout.job.controller;

import com.jobsprout.common.exception.GlobalExceptionHandler;
import com.jobsprout.job.service.CompanyService;
import com.jobsprout.job.service.JobService;
import com.jobsprout.job.vo.CompanyVO;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class JobValidationTest {
    @Test
    void missingResumeReturnsExactChineseValidationMessage() throws Exception {
        JobService service = mock(JobService.class);
        var mvc = MockMvcBuilders.standaloneSetup(new JobController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(post("/api/jobs/20/apply").header("X-User-Id", "3").header("X-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("简历不能为空"));
        verifyNoInteractions(service);
        mvc.perform(post("/api/jobs/20/apply").header("X-User-Id", "3").header("X-Role", "STUDENT")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"resumeId\":5}"))
                .andExpect(jsonPath("$.code").value(200));
        verify(service).applyJob(3L, 20L, 5L);
    }

    @Test
    void studentAndAdminCanReadCompanyDetailsButAnonymousCannot() throws Exception {
        CompanyService service = mock(CompanyService.class);
        CompanyVO company = new CompanyVO();
        company.setId(10L);
        company.setContactPhone("13800138000");
        when(service.getCompanyDetail(10L)).thenReturn(company);
        var mvc = MockMvcBuilders.standaloneSetup(new CompanyController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        for (String role : new String[]{"STUDENT", "ADMIN", "COMPANY"}) {
            mvc.perform(get("/api/company/10").header("X-User-Id", "3").header("X-Role", role))
                    .andExpect(jsonPath("$.data.contactPhone").value("13800138000"));
        }
        mvc.perform(get("/api/company/10")).andExpect(jsonPath("$.code").value(401));
    }
}
