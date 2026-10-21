package com.jobsprout.job.service;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.job.dto.CompanyDTO;
import com.jobsprout.job.dto.JobDTO;
import com.jobsprout.job.entity.CompanyEntity;
import com.jobsprout.job.entity.JobEntity;
import com.jobsprout.job.mapper.*;
import com.jobsprout.job.service.impl.CompanyServiceImpl;
import com.jobsprout.job.service.impl.JobServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** 同时覆盖两个发布入口，防止绕过企业认证及职位所有权限制。 */
class PublishingRulesTest {
    CompanyMapper companies;
    JobMapper jobs;
    JobApplyMapper applies;
    CompanyServiceImpl companyService;
    JobServiceImpl jobService;
    CompanyEntity company;
    JobEntity job;

    @BeforeEach
    void setup() {
        companies = mock(CompanyMapper.class);
        jobs = mock(JobMapper.class);
        applies = mock(JobApplyMapper.class);
        companyService = new CompanyServiceImpl(jobs, applies);
        ReflectionTestUtils.setField(companyService, "baseMapper", companies);
        jobService = new JobServiceImpl(companies, mock(JobFavoriteMapper.class), applies);
        ReflectionTestUtils.setField(jobService, "baseMapper", jobs);
        company = new CompanyEntity();
        company.setId(10L);
        company.setUserId(2L);
        company.setCompanyName("职芽测试企业");
        company.setStatus(1);
        company.setAuditStatus(1);
        when(companies.selectByUserId(2L)).thenReturn(company);
        job = new JobEntity();
        job.setId(20L);
        job.setCompanyId(10L);
        job.setStatus(1);
        job.setAuditStatus(1);
        job.setDeleted(0);
        when(jobs.selectById(20L)).thenReturn(job);
    }

    @ParameterizedTest
    @CsvSource({"1,0", "1,2", "0,1"})
    void unapprovedOrFrozenCompaniesCannotPublishOrRepublish(int status, int audit) {
        company.setStatus(status);
        company.setAuditStatus(audit);
        assertThrows(BusinessException.class, () -> companyService.createJob(2L, new JobDTO()));
        assertThrows(BusinessException.class, () -> jobService.createJob(2L, new JobDTO()));
        assertThrows(BusinessException.class, () -> companyService.updateJob(2L, 20L, new JobDTO()));
        assertThrows(BusinessException.class, () -> jobService.updateJob(2L, 20L, new JobDTO()));
        assertThrows(BusinessException.class, () -> companyService.toggleJobStatus(2L, 20L, 1));
        verify(jobs, never()).insert(any(JobEntity.class));
        verify(jobs, never()).updateById(any(JobEntity.class));
    }

    @Test
    void approvedCompanyCreatesPendingJobAndEditingRequiresReviewAgain() {
        when(jobs.insert(any(JobEntity.class))).thenReturn(1);
        companyService.createJob(2L, new JobDTO());
        jobService.createJob(2L, new JobDTO());
        verify(jobs, times(2)).insert(org.mockito.ArgumentMatchers.<JobEntity>argThat(j -> j.getAuditStatus() == 0 && j.getCompanyId() == 10L));
        jobService.updateJob(2L, 20L, new JobDTO());
        assertEquals(0, job.getAuditStatus());
        assertEquals("", job.getAuditRemark());
    }

    @Test
    void withdrawalPreservesApplicationsEvenWhenCompanyIsRejected() {
        company.setAuditStatus(2);
        job.setAuditStatus(0);
        companyService.toggleJobStatus(2L, 20L, 0);
        assertEquals(0, job.getStatus());
        verify(jobs).updateById(job);
        verify(jobs, never()).deleteById(any(Long.class));
        verifyNoInteractions(applies);
    }

    @Test
    void cannotReadOrWithdrawAnotherCompanyJob() {
        job.setCompanyId(99L);
        assertThrows(BusinessException.class, () -> companyService.getOwnJobDetail(2L, 20L));
        assertThrows(BusinessException.class, () -> companyService.toggleJobStatus(2L, 20L, 0));
        verify(jobs, never()).updateById(any(JobEntity.class));
    }

    @Test
    void rejectedCompanyCanResubmitContactCorrection() {
        company.setAuditStatus(2);
        company.setAuditRemark("联系电话无法核实");
        CompanyDTO dto = new CompanyDTO();
        dto.setCompanyName(company.getCompanyName());
        dto.setContactPhone("13800138000");
        when(companies.selectById(10L)).thenReturn(company);
        companyService.updateCompanyInfo(2L, dto);
        assertEquals(0, company.getAuditStatus());
        assertEquals("", company.getAuditRemark());
    }

    @Test
    void companyDetailsPreserveAllFieldsAndMissingValues() {
        company.setWebsite("https://example.com");
        company.setContactEmail("hr@example.com");
        company.setLicenseUrl("/api/user/files/images/test.png");
        when(companies.selectById(10L)).thenReturn(company);
        var detail = companyService.getCompanyDetail(10L);
        assertEquals(company.getWebsite(), detail.getWebsite());
        assertEquals(company.getContactEmail(), detail.getContactEmail());
        assertEquals(company.getLicenseUrl(), detail.getLicenseUrl());
        assertNull(detail.getAddress());
        assertNull(companyService.getCompanyDetail(999L));
    }
}
