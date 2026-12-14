package com.jobsprout.resume.service;

import com.jobsprout.resume.dto.UserSkillsDTO;
import com.jobsprout.resume.vo.MatchResultVO;
import com.jobsprout.resume.vo.UserSkillVO;

import java.util.List;

/** 人岗匹配与用户技能标签业务。 */
public interface MatchService {
    MatchResultVO matchJob(Long userId, Long jobId);
    List<MatchResultVO> matchJobs(Long userId);
    void saveSkills(Long userId, UserSkillsDTO request);
    List<UserSkillVO> listSkills(Long userId);
}
