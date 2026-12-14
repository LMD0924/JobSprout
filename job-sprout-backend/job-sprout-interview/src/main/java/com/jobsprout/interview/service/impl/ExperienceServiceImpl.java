package com.jobsprout.interview.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.interview.dto.ExperienceCommentDTO;
import com.jobsprout.interview.dto.ExperienceDTO;
import com.jobsprout.interview.entity.ExperienceComment;
import com.jobsprout.interview.entity.ExperienceLike;
import com.jobsprout.interview.entity.InterviewExperience;
import com.jobsprout.interview.mapper.ExperienceCommentMapper;
import com.jobsprout.interview.mapper.ExperienceLikeMapper;
import com.jobsprout.interview.mapper.ExperienceMapper;
import com.jobsprout.interview.service.ExperienceService;
import com.jobsprout.interview.vo.ExperienceCommentVO;
import com.jobsprout.interview.vo.InterviewExperienceVO;
import com.jobsprout.interview.vo.LikeResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 面经业务，支持关键词检索、匿名发布、点赞去重、评论与浏览量统计。 */
@Service
@RequiredArgsConstructor
public class ExperienceServiceImpl implements ExperienceService {
    private final ExperienceMapper experienceMapper;
    private final ExperienceLikeMapper experienceLikeMapper;
    private final ExperienceCommentMapper experienceCommentMapper;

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
        Integer anonymous = request.getIsAnonymous();
        experience.setIsAnonymous(anonymous != null && anonymous == 1 ? 1 : 0);
        experience.setLikeCount(0);
        experience.setCommentCount(0);
        experience.setViewCount(0);
        experience.setDeleted(0);
        if (experienceMapper.insert(experience) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "发布面经失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LikeResultVO toggleLike(Long userId, Long experienceId) {
        requireExperience(experienceId);
        LambdaQueryWrapper<ExperienceLike> wrapper = new LambdaQueryWrapper<ExperienceLike>()
                .eq(ExperienceLike::getExperienceId, experienceId)
                .eq(ExperienceLike::getUserId, userId);
        ExperienceLike existing = experienceLikeMapper.selectOne(wrapper);
        LikeResultVO result = new LikeResultVO();
        int delta;
        if (existing == null) {
            ExperienceLike like = new ExperienceLike();
            like.setExperienceId(experienceId);
            like.setUserId(userId);
            if (experienceLikeMapper.insert(like) != 1) {
                throw new BusinessException(ResultCode.INTERNAL_ERROR, "点赞失败");
            }
            delta = 1;
            result.setLiked(true);
        } else {
            experienceLikeMapper.deleteById(existing.getId());
            delta = -1;
            result.setLiked(false);
        }
        experienceMapper.adjustLikeCount(experienceId, delta);
        Integer likeCount = experienceMapper.selectById(experienceId).getLikeCount();
        result.setLikeCount(likeCount == null ? 0 : likeCount);
        return result;
    }

    @Override
    public List<ExperienceCommentVO> getComments(Long experienceId) {
        requireExperience(experienceId);
        return experienceCommentMapper.selectByExperienceId(experienceId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExperienceCommentVO addComment(Long userId, Long experienceId, ExperienceCommentDTO request) {
        requireExperience(experienceId);
        ExperienceComment comment = new ExperienceComment();
        comment.setExperienceId(experienceId);
        comment.setUserId(userId);
        comment.setContent(request.getContent().trim());
        comment.setDeleted(0);
        if (experienceCommentMapper.insert(comment) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "发表评论失败");
        }
        experienceMapper.adjustCommentCount(experienceId, 1);
        return experienceCommentMapper.selectDetailById(comment.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseView(Long experienceId) {
        requireExperience(experienceId);
        experienceMapper.increaseViewCount(experienceId);
    }

    private InterviewExperience requireExperience(Long experienceId) {
        InterviewExperience experience = experienceMapper.selectById(experienceId);
        if (experience == null) throw new BusinessException(ResultCode.NOT_FOUND, "面经不存在");
        return experience;
    }

    private long safePage(long value) { return value < 1 ? 1 : value; }
    private long safeSize(long value) { return value < 1 ? 10 : Math.min(value, 1000); }
}
