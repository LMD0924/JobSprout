package com.jobsprout.interview.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.interview.dto.ExperienceCommentDTO;
import com.jobsprout.interview.dto.ExperienceDTO;
import com.jobsprout.interview.vo.ExperienceCommentVO;
import com.jobsprout.interview.vo.InterviewExperienceVO;
import com.jobsprout.interview.vo.LikeResultVO;

import java.util.List;

public interface ExperienceService {
    Page<InterviewExperienceVO> getExperiences(String search, long pageNum, long pageSize);
    void createExperience(Long userId, ExperienceDTO request);
    LikeResultVO toggleLike(Long userId, Long experienceId);
    List<ExperienceCommentVO> getComments(Long experienceId);
    ExperienceCommentVO addComment(Long userId, Long experienceId, ExperienceCommentDTO request);
    void increaseView(Long experienceId);
}
