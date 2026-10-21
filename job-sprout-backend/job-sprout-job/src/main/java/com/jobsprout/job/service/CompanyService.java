package com.jobsprout.job.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.jobsprout.job.dto.ApplyStatusDTO;
import com.jobsprout.job.dto.CompanyDTO;
import com.jobsprout.job.dto.JobDTO;
import com.jobsprout.job.entity.CompanyEntity;
import com.jobsprout.job.vo.CompanyApplyVO;
import com.jobsprout.job.vo.CompanyDashboardVO;
import com.jobsprout.job.vo.CompanyVO;
import com.jobsprout.job.vo.InterviewVO;
import com.jobsprout.job.vo.JobVO;

import java.util.List;

/** 企业业务接口，覆盖企业信息、职位管理、简历处理及工作台数据。 */
public interface CompanyService extends IService<CompanyEntity> {

    /** 获取当前企业信息。 */
    CompanyVO getCompanyInfo(Long userId);

    CompanyVO getCompanyDetail(Long companyId);

    JobVO getOwnJobDetail(Long userId, Long jobId);

    /** 更新企业信息。 */
    CompanyVO updateCompanyInfo(Long userId, CompanyDTO request);

    /** 分页查询企业职位。 */
    Page<JobVO> getCompanyJobs(Long userId, long pageNum, long pageSize, Integer status);

    /** 企业发布职位。 */
    JobVO createJob(Long userId, JobDTO request);

    /** 企业更新职位。 */
    JobVO updateJob(Long userId, Long id, JobDTO request);

    /** 企业删除职位。 */
    void deleteJob(Long userId, Long id);

    /** 切换职位上下架状态。 */
    void toggleJobStatus(Long userId, Long id, Integer status);

    /** 分页查询收到的投递简历。 */
    Page<CompanyApplyVO> getCompanyResumes(Long userId, long pageNum, long pageSize,
                                           Long jobId, Integer status);

    /** 查看投递简历详情。 */
    CompanyApplyVO getResumeDetail(Long userId, Long id);

    /** 更新投递处理状态。 */
    void updateResumeStatus(Long userId, Long id, ApplyStatusDTO request);

    /** 工作台统计数据。 */
    CompanyDashboardVO getDashboard(Long userId);

    /** 最近投递记录。 */
    List<CompanyApplyVO> getRecentApplications(Long userId);

    /** 即将到来的面试安排。 */
    List<InterviewVO> getInterviewSchedule(Long userId, String range);
}
