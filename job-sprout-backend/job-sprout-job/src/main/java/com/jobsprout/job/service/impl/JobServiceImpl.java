package com.jobsprout.job.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.job.dto.JobDTO;
import com.jobsprout.job.entity.CompanyEntity;
import com.jobsprout.job.entity.JobApplyEntity;
import com.jobsprout.job.entity.JobEntity;
import com.jobsprout.job.entity.JobFavoriteEntity;
import com.jobsprout.job.mapper.CompanyMapper;
import com.jobsprout.job.mapper.JobApplyMapper;
import com.jobsprout.job.mapper.JobFavoriteMapper;
import com.jobsprout.job.mapper.JobMapper;
import com.jobsprout.job.service.JobService;
import com.jobsprout.job.service.CompanyPublishingPolicy;
import java.util.HashSet;
import java.util.Set;
import com.jobsprout.job.vo.JobVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** 职位业务实现。 */
@Service
@RequiredArgsConstructor
public class JobServiceImpl extends ServiceImpl<JobMapper, JobEntity> implements JobService {

    private final CompanyMapper companyMapper;
    private final JobFavoriteMapper favoriteMapper;
    private final JobApplyMapper applyMapper;

    @Override
    public Page<JobVO> searchJobs(long pageNum, long pageSize, String search, String city,
                                  String salary, String exp, String tag, String sort, Long userId) {
        Integer salaryMin = null;
        Integer salaryMax = null;
        if (salary != null && !salary.isBlank()) {
            String[] parts = salary.split("-");
            try {
                salaryMin = Integer.parseInt(parts[0].trim());
                if (parts.length > 1) {
                    salaryMax = Integer.parseInt(parts[1].trim());
                }
            } catch (NumberFormatException ignored) {
            }
        }
        Page<JobVO> page = new Page<>(safePage(pageNum), safeSize(pageSize));
        Page<JobVO> result = baseMapper.searchJobs(page, search, city, salaryMin, salaryMax, exp, tag, sort);
        Set<Long> favorites = userId == null ? Set.of() : new HashSet<>(favoriteMapper.selectFavoriteJobIds(userId));
        result.getRecords().forEach(job -> job.setIsFavorited(favorites.contains(job.getId())));
        return result;
    }

    @Override
    public JobVO getJobDetail(Long id, Long userId) {
        JobVO vo = baseMapper.selectJobDetail(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "职位不存在或已下架");
        }
        if (userId != null) {
            vo.setIsFavorited(isFavorited(userId, id));
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JobVO createJob(Long userId, JobDTO request) {
        CompanyEntity company = requireCompanyByUserId(userId);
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
        if (baseMapper.insert(job) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "职位发布失败");
        }
        return baseMapper.selectJobDetail(job.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JobVO updateJob(Long userId, Long id, JobDTO request) {
        CompanyPublishingPolicy.requireApproved(requireCompanyByUserId(userId));
        JobEntity job = ownedJob(userId, id);
        BeanUtils.copyProperties(request, job);
        job.setAuditStatus(0);
        job.setAuditRemark("");
        job.setStatus(1);
        job.setId(id);
        baseMapper.updateById(job);
        return baseMapper.selectJobDetail(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteJob(Long userId, Long id) {
        ownedJob(userId, id);
        baseMapper.deleteById(id);
    }

    @Override
    public List<JobVO> recommendJobs() {
        return baseMapper.recommendJobs();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setFavorite(Long userId, Long jobId, boolean favorite) {
        if (favorite) {
            if (baseMapper.selectById(jobId) == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "职位不存在");
            }
            // 唯一键 user_id + job_id：恢复软删除记录，重复收藏也保持已收藏。
            favoriteMapper.saveFavorite(userId, jobId);
        } else {
            favoriteMapper.removeFavorite(userId, jobId);
        }
        return favorite;
    }

    @Override
    public boolean isFavorited(Long userId, Long jobId) {
        return favoriteMapper.countFavorite(userId, jobId) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyJob(Long userId, Long jobId, Long resumeId) {
        if (resumeId == null) throw new BusinessException("简历不能为空");
        JobEntity job = baseMapper.selectById(jobId);
        if (job == null || job.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "职位不存在或已下架");
        }
        if (job.getStatus() != 1 || job.getAuditStatus() != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该职位暂不可投递");
        }
        CompanyPublishingPolicy.requireApproved(companyMapper.selectById(job.getCompanyId()));
        if (applyMapper.countUserResume(resumeId, userId) == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "简历不存在或不属于当前用户");
        }
        if (applyMapper.countUserJobApply(jobId, userId) > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "同一职位不能重复投递");
        }
        JobApplyEntity apply = new JobApplyEntity();
        apply.setJobId(jobId);
        apply.setUserId(userId);
        apply.setResumeId(resumeId);
        apply.setCompanyId(job.getCompanyId());
        apply.setStatus(0);
        apply.setApplyTime(LocalDateTime.now());
        apply.setDeleted(0);
        if (applyMapper.insert(apply) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "投递失败");
        }
    }

    private CompanyEntity requireCompanyByUserId(Long userId) {
        CompanyEntity company = companyMapper.selectByUserId(userId);
        if (company == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "企业信息不存在，请先完善企业资料");
        }
        return company;
    }

    private JobEntity ownedJob(Long userId, Long id) {
        CompanyEntity company = requireCompanyByUserId(userId);
        JobEntity job = baseMapper.selectById(id);
        if (job == null || !company.getId().equals(job.getCompanyId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "职位不存在或无权操作");
        }
        return job;
    }

    private long safePage(long value) {
        return value < 1 ? 1 : value;
    }

    private long safeSize(long value) {
        return value < 1 ? 10 : Math.min(value, 1000);
    }
}
