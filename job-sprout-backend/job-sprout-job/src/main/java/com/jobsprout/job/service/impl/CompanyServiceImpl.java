package com.jobsprout.job.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.job.dto.ApplyStatusDTO;
import com.jobsprout.job.dto.CompanyDTO;
import com.jobsprout.job.dto.JobDTO;
import com.jobsprout.job.entity.CompanyEntity;
import com.jobsprout.job.entity.JobEntity;
import com.jobsprout.job.mapper.CompanyMapper;
import com.jobsprout.job.mapper.JobApplyMapper;
import com.jobsprout.job.mapper.JobMapper;
import com.jobsprout.job.service.CompanyService;
import com.jobsprout.job.service.CompanyPublishingPolicy;
import java.util.Objects;
import com.jobsprout.job.vo.CompanyApplyVO;
import com.jobsprout.job.vo.CompanyDashboardVO;
import com.jobsprout.job.vo.CompanyVO;
import com.jobsprout.job.vo.InterviewVO;
import com.jobsprout.job.vo.JobVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** 企业业务实现。 */
@Service
@RequiredArgsConstructor
public class CompanyServiceImpl extends ServiceImpl<CompanyMapper, CompanyEntity> implements CompanyService {

    private final JobMapper jobMapper;
    private final JobApplyMapper applyMapper;

    @Override
    public CompanyVO getCompanyInfo(Long userId) {
        CompanyEntity company = getOrCreateCompany(userId);
        return toVO(company);
    }

    @Override
    public CompanyVO getCompanyDetail(Long companyId) {
        return toVO(baseMapper.selectById(companyId));
    }

    @Override
    public JobVO getOwnJobDetail(Long userId, Long jobId) {
        ownedJob(userId, jobId);
        return jobMapper.selectJobDetail(jobId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CompanyVO updateCompanyInfo(Long userId, CompanyDTO request) {
        CompanyEntity company = getOrCreateCompany(userId);
        // 更换认证材料后重新进入待审核状态。
        if (Integer.valueOf(2).equals(company.getAuditStatus())
                || !Objects.equals(request.getCompanyName(), company.getCompanyName())
                || !Objects.equals(request.getLicenseUrl(), company.getLicenseUrl())) {
            company.setAuditStatus(0);
            company.setAuditRemark("");
        }
        BeanUtils.copyProperties(request, company);
        company.setUserId(userId);
        baseMapper.updateById(company);
        return toVO(baseMapper.selectById(company.getId()));
    }

    @Override
    public Page<JobVO> getCompanyJobs(Long userId, long pageNum, long pageSize, Integer status) {
        CompanyEntity company = getOrCreateCompany(userId);
        Page<JobVO> page = new Page<>(safePage(pageNum), safeSize(pageSize));
        return jobMapper.selectCompanyJobs(page, company.getId(), status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JobVO createJob(Long userId, JobDTO request) {
        CompanyEntity company = getOrCreateCompany(userId);
        CompanyPublishingPolicy.requireApproved(company);
        JobEntity job = new JobEntity();
        BeanUtils.copyProperties(request, job);
        job.setCompanyId(company.getId());
        job.setStatus(1);
        job.setAuditStatus(0);
        job.setHot(request.getHot() != null ? request.getHot() : 0);
        job.setHiringCount(request.getHiringCount() != null ? request.getHiringCount() : 1);
        job.setPublishTime(LocalDateTime.now());
        job.setDeleted(0);
        if (jobMapper.insert(job) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "职位发布失败");
        }
        return jobMapper.selectJobDetail(job.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JobVO updateJob(Long userId, Long id, JobDTO request) {
        CompanyPublishingPolicy.requireApproved(getOrCreateCompany(userId));
        JobEntity job = ownedJob(userId, id);
        BeanUtils.copyProperties(request, job);
        // 修改内容后重新审核，避免修改已通过职位直接对外展示。
        job.setAuditStatus(0);
        job.setAuditRemark("");
        job.setStatus(1);
        job.setId(id);
        jobMapper.updateById(job);
        return jobMapper.selectJobDetail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteJob(Long userId, Long id) {
        ownedJob(userId, id);
        jobMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleJobStatus(Long userId, Long id, Integer status) {
        JobEntity job = ownedJob(userId, id);
        if (status == null || (status != 0 && status != 1)) throw new BusinessException("职位状态不合法");
        if (status == 1) {
            CompanyPublishingPolicy.requireApproved(getOrCreateCompany(userId));
            if (!Integer.valueOf(1).equals(job.getAuditStatus())) {
                throw new BusinessException("职位审核未通过，请编辑后重新提交审核");
            }
        }
        // 撤销只下架，保留职位和历史投递；待审核职位也允许撤销。
        job.setStatus(status);
        jobMapper.updateById(job);
    }

    @Override
    public Page<CompanyApplyVO> getCompanyResumes(Long userId, long pageNum, long pageSize,
                                                   Long jobId, Integer status) {
        CompanyEntity company = getOrCreateCompany(userId);
        Page<CompanyApplyVO> page = new Page<>(safePage(pageNum), safeSize(pageSize));
        return applyMapper.selectCompanyApplyPage(page, company.getId(), jobId, status);
    }

    @Override
    public CompanyApplyVO getResumeDetail(Long userId, Long id) {
        CompanyEntity company = getOrCreateCompany(userId);
        CompanyApplyVO vo = applyMapper.selectApplyDetail(id);
        if (vo == null || !company.getId().equals(vo.getCompanyId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "投递记录不存在或无权查看");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateResumeStatus(Long userId, Long id, ApplyStatusDTO request) {
        CompanyEntity company = getOrCreateCompany(userId);
        CompanyApplyVO vo = applyMapper.selectApplyDetail(id);
        if (vo == null || !company.getId().equals(vo.getCompanyId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "投递记录不存在或无权处理");
        }
        applyMapper.updateStatus(id, request.getStatus(), request.getRemark(), LocalDateTime.now());
    }

    @Override
    public CompanyDashboardVO getDashboard(Long userId) {
        CompanyEntity company = getOrCreateCompany(userId);
        Long companyId = company.getId();

        long totalJobs = jobMapper.selectCount(new LambdaQueryWrapper<JobEntity>()
                .eq(JobEntity::getCompanyId, companyId));
        long activeJobs = jobMapper.selectCount(new LambdaQueryWrapper<JobEntity>()
                .eq(JobEntity::getCompanyId, companyId).eq(JobEntity::getStatus, 1));
        long totalApplies = applyMapper.countByCompany(companyId);
        long pendingApplies = applyMapper.countPendingByCompany(companyId);
        long todayApplies = applyMapper.countTodayByCompany(companyId, LocalDateTime.now());

        CompanyDashboardVO dashboard = new CompanyDashboardVO();
        dashboard.setTotalJobs(totalJobs);
        dashboard.setActiveJobs(activeJobs);
        dashboard.setTotalApplies(totalApplies);
        dashboard.setPendingApplies(pendingApplies);
        dashboard.setTodayApplies(todayApplies);
        dashboard.setRecentApplications(applyMapper.selectRecentApplies(companyId, 5));
        dashboard.setUpcomingInterviews(baseMapper.selectUpcomingInterviews(companyId, LocalDateTime.now()));
        return dashboard;
    }

    @Override
    public List<CompanyApplyVO> getRecentApplications(Long userId) {
        CompanyEntity company = getOrCreateCompany(userId);
        return applyMapper.selectRecentApplies(company.getId(), 10);
    }

    @Override
    public List<InterviewVO> getInterviewSchedule(Long userId, String range) {
        CompanyEntity company = getOrCreateCompany(userId);
        LocalDateTime from = LocalDateTime.now();
        return baseMapper.selectUpcomingInterviews(company.getId(), from);
    }

    /**
     * 获取当前企业资料；企业首次访问、尚无记录时自动初始化一条待完善资料，
     * 避免企业端各页面因缺少 company_info 而直接报错。
     */
    private CompanyEntity getOrCreateCompany(Long userId) {
        CompanyEntity company = baseMapper.selectByUserId(userId);
        if (company != null) {
            return company;
        }
        company = new CompanyEntity();
        company.setUserId(userId);
        company.setCompanyName("");
        company.setStatus(1);
        company.setAuditStatus(0);
        company.setDeleted(0);
        baseMapper.insert(company);
        return company;
    }

    private JobEntity ownedJob(Long userId, Long id) {
        CompanyEntity company = getOrCreateCompany(userId);
        JobEntity job = jobMapper.selectById(id);
        if (job == null || !company.getId().equals(job.getCompanyId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "职位不存在或无权操作");
        }
        return job;
    }

    private CompanyVO toVO(CompanyEntity source) {
        if (source == null) return null;
        CompanyVO target = new CompanyVO();
        BeanUtils.copyProperties(source, target);
        return target;
    }

    private long safePage(long value) {
        return value < 1 ? 1 : value;
    }

    private long safeSize(long value) {
        return value < 1 ? 10 : Math.min(value, 1000);
    }
}
