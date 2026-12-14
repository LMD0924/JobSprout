package com.jobsprout.resume.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.resume.dto.OfferDTO;
import com.jobsprout.resume.dto.OfferRespondDTO;
import com.jobsprout.resume.entity.JobApply;
import com.jobsprout.resume.entity.JobInfo;
import com.jobsprout.resume.entity.Offer;
import com.jobsprout.resume.mapper.JobApplyMapper;
import com.jobsprout.resume.mapper.JobInfoMapper;
import com.jobsprout.resume.mapper.OfferMapper;
import com.jobsprout.resume.service.OfferService;
import com.jobsprout.resume.vo.OfferVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Offer 业务：发放方必须是职位所属企业，应答方必须是收到 Offer 的学生。 */
@Service
@RequiredArgsConstructor
public class OfferServiceImpl implements OfferService {
    private final OfferMapper offerMapper;
    private final JobInfoMapper jobInfoMapper;
    private final JobApplyMapper applyMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OfferVO issue(Long companyUserId, OfferDTO request) {
        Long companyId = offerMapper.selectCompanyIdByUserId(companyUserId);
        if (companyId == null) throw new BusinessException(ResultCode.FORBIDDEN, "当前账号未绑定企业信息");

        Long jobId = request.getJobId();
        Long studentUserId = request.getStudentUserId();
        if (request.getApplyId() != null) {
            JobApply apply = applyMapper.selectById(request.getApplyId());
            if (apply == null) throw new BusinessException(ResultCode.NOT_FOUND, "投递记录不存在");
            if (!companyId.equals(apply.getCompanyId())) {
                throw new BusinessException(ResultCode.FORBIDDEN, "无权基于该投递发放 Offer");
            }
            jobId = apply.getJobId();
            studentUserId = apply.getUserId();
            long pending = offerMapper.selectCount(new LambdaQueryWrapper<Offer>()
                    .eq(Offer::getApplyId, request.getApplyId()).eq(Offer::getStatus, 0));
            if (pending > 0) throw new BusinessException(ResultCode.BAD_REQUEST, "该投递已有待接受的 Offer");
        }
        if (jobId == null || studentUserId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "jobId 与 studentUserId 不能为空");
        }

        JobInfo job = jobInfoMapper.selectJobById(jobId);
        if (job == null) throw new BusinessException(ResultCode.NOT_FOUND, "职位不存在或已下架");
        if (!companyId.equals(job.getCompanyId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权对该职位发放 Offer");
        }

        Offer offer = new Offer();
        offer.setApplyId(request.getApplyId());
        offer.setJobId(jobId);
        offer.setCompanyId(companyId);
        offer.setStudentUserId(studentUserId);
        offer.setPosition(text(request.getPosition()) ? request.getPosition() : job.getTitle());
        offer.setSalary(text(request.getSalary()) ? request.getSalary() : job.getSalary());
        offer.setOnboardDate(request.getOnboardDate());
        offer.setDeadline(request.getDeadline());
        offer.setStatus(0);
        offer.setRemark(request.getRemark());
        offer.setDeleted(0);
        if (offerMapper.insert(offer) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "Offer 发放失败");
        }
        return offerMapper.selectDetailById(offer.getId());
    }

    @Override
    public List<OfferVO> getMine(Long userId) {
        return offerMapper.selectMine(userId);
    }

    @Override
    public List<OfferVO> getCompany(Long userId) {
        Long companyId = offerMapper.selectCompanyIdByUserId(userId);
        if (companyId == null) throw new BusinessException(ResultCode.FORBIDDEN, "当前账号未绑定企业信息");
        return offerMapper.selectByCompany(companyId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OfferVO respond(Long userId, Long id, OfferRespondDTO request) {
        Offer offer = offerMapper.selectById(id);
        if (offer == null) throw new BusinessException(ResultCode.NOT_FOUND, "Offer 不存在");
        if (!userId.equals(offer.getStudentUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有收到 Offer 的学生可以应答");
        }
        if (!Integer.valueOf(0).equals(offer.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该 Offer 已处理，不能重复应答");
        }
        if (offer.getDeadline() != null && offer.getDeadline().isBefore(LocalDate.now())) {
            offer.setStatus(3);
            offerMapper.updateById(offer);
            throw new BusinessException(ResultCode.BAD_REQUEST, "该 Offer 已超过接受期限");
        }
        offer.setStatus(Boolean.TRUE.equals(request.getAccept()) ? 1 : 2);
        offerMapper.updateById(offer);
        return offerMapper.selectDetailById(id);
    }

    @Override
    public OfferVO getDetail(Long userId, Long id) {
        OfferVO offer = offerMapper.selectDetailById(id);
        if (offer == null) throw new BusinessException(ResultCode.NOT_FOUND, "Offer 不存在");
        if (!userId.equals(offer.getStudentUserId()) && !userId.equals(offer.getCompanyUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权查看该 Offer");
        }
        return offer;
    }

    private boolean text(String value) {
        return value != null && !value.isBlank();
    }
}
