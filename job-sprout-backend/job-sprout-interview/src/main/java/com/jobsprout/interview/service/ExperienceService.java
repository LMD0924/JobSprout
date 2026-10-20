package com.jobsprout.interview.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.interview.dto.ExperienceDTO;
import com.jobsprout.interview.vo.InterviewExperienceVO;

public interface ExperienceService {
    Page<InterviewExperienceVO> getExperiences(String search, long pageNum, long pageSize);
    void createExperience(Long userId, ExperienceDTO request);
}
