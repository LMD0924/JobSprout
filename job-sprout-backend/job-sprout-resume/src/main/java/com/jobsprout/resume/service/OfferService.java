package com.jobsprout.resume.service;

import com.jobsprout.resume.dto.OfferDTO;
import com.jobsprout.resume.dto.OfferRespondDTO;
import com.jobsprout.resume.vo.OfferVO;

import java.util.List;

/** Offer 发放、查询与应答业务。 */
public interface OfferService {
    OfferVO issue(Long companyUserId, OfferDTO request);
    List<OfferVO> getMine(Long userId);
    List<OfferVO> getCompany(Long userId);
    OfferVO respond(Long userId, Long id, OfferRespondDTO request);
    OfferVO getDetail(Long userId, Long id);
}
