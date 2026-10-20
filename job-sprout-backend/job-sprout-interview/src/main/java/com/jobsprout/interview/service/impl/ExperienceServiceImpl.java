package com.jobsprout.interview.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.interview.dto.ExperienceDTO;
import com.jobsprout.interview.entity.InterviewExperience;
import com.jobsprout.interview.mapper.ExperienceMapper;
import com.jobsprout.interview.service.ExperienceService;
import com.jobsprout.interview.vo.InterviewExperienceVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 面经业务，支持关键词检索与发布。 */
@Service
@RequiredArgsConstructor
public class ExperienceServiceImpl implements ExperienceService {
    private final ExperienceMapper experienceMapper;

    @Override
    public Page<InterviewExperienceVO> getExperiences(String search, long pageNum, long pageSize) {
        return experienceMapper.selectExperiencePage(
                new Page<>(safePage(pageNum), safeSize(pageSize)),
                search == null ? "" : search.trim());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createExperience(Long userId, ExperienceDTO request) {
        InterviewExperience experience = new InterviewExperience();
        experience.setUserId(userId);
        experience.setCompanyName(request.getCompanyName());
        experience.setJobTitle(request.getJobTitle());
        experience.setExperienceContent(request.getExperienceContent());
        experience.setRating(request.getRating());
        experience.setTags(request.getTags());
        experience.setDeleted(0);
        if (experienceMapper.insert(experience) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "发布面经失败");
        }
    }

    private long safePage(long value) { return value < 1 ? 1 : value; }
    private long safeSize(long value) { return value < 1 ? 10 : Math.min(value, 1000); }
}
