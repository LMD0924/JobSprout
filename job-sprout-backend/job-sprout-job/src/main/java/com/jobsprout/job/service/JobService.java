package com.jobsprout.job.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jobsprout.job.dto.JobDTO;
import com.jobsprout.job.entity.JobEntity;
import com.jobsprout.job.vo.JobVO;

import java.util.List;

/** 职位业务接口，面向学生搜索、收藏、投递及企业管理职位。 */
public interface JobService extends IService<JobEntity> {

    /** 分页搜索职位。 */
    Page<JobVO> searchJobs(long pageNum, long pageSize, String search, String city,
                            String salary, String exp, String tag, String sort, Long userId);

    /** 查询职位详情，若 userId 非空则附带收藏状态。 */
    JobVO getJobDetail(Long id, Long userId);

    /** 企业发布职位。 */
    JobVO createJob(Long userId, JobDTO request);

    /** 企业更新职位。 */
    JobVO updateJob(Long userId, Long id, JobDTO request);

    /** 企业删除/下架职位。 */
    void deleteJob(Long userId, Long id);

    /** 推荐职位列表。 */
    List<JobVO> recommendJobs();

    /** 幂等设置收藏状态，重复取消不会重新收藏。 */
    boolean setFavorite(Long userId, Long jobId, boolean favorite);

    /** 判断用户是否已收藏某职位。 */
    boolean isFavorited(Long userId, Long jobId);

    /** 学生投递职位。 */
    void applyJob(Long userId, Long jobId, Long resumeId);
}
