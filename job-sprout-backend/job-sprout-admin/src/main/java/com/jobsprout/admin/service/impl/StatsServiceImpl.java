package com.jobsprout.admin.service.impl;

import com.jobsprout.admin.mapper.StatsMapper;
import com.jobsprout.admin.service.StatsService;
import com.jobsprout.admin.vo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final StatsMapper statsMapper;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** 薪资分布固定档位，保证无数据时也返回完整结构。 */
    private static final List<String> SALARY_RANGES =
            List.of("10K以下", "10K-20K", "20K-30K", "30K-50K", "50K以上", "面议");

    // ==================== A. 个人求职数据驾驶舱 ====================

    @Override
    public MyOverviewVO getMyOverview(Long userId) {
        Map<String, Object> row = statsMapper.selectMyOverview(userId);
        long total = longValue(row, "totalApplied");
        long responded = longValue(row, "responded");

        MyOverviewVO vo = new MyOverviewVO();
        vo.setTotalApplied(total);
        vo.setInterviews(longValue(row, "interviews"));
        vo.setFavorites(longValue(row, "favorites"));
        vo.setOffers(longValue(row, "offers"));
        vo.setPendingCount(longValue(row, "pendingCount"));
        vo.setResponseRate(total > 0 ? round2(responded * 100.0 / total) : 0.0);
        vo.setAvgResponseDays(round2(doubleValue(row, "avgResponseDays")));
        return vo;
    }

    @Override
    public MyFunnelVO getMyFunnel(Long userId) {
        Map<String, Object> row = statsMapper.selectMyFunnel(userId);
        MyFunnelVO vo = new MyFunnelVO();
        vo.setApplied(longValue(row, "applied"));
        vo.setViewed(longValue(row, "viewed"));
        vo.setInterviewInvited(longValue(row, "interviewInvited"));
        vo.setInterviewed(longValue(row, "interviewed"));
        vo.setOfferReceived(longValue(row, "offerReceived"));
        return vo;
    }

    @Override
    public List<TrendPointVO> getMyTrend(Long userId) {
        Map<String, Long> counts = toCountMap(statsMapper.selectMyApplyTrend(userId), "count");
        List<TrendPointVO> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 29; i >= 0; i--) {
            String date = today.minusDays(i).format(DATE_FMT);
            TrendPointVO point = new TrendPointVO();
            point.setDate(date);
            point.setCount(counts.getOrDefault(date, 0L));
            result.add(point);
        }
        return result;
    }

    @Override
    public List<SalaryRangeVO> getMySalary(Long userId) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String range : SALARY_RANGES) {
            counts.put(range, 0L);
        }
        for (Map<String, Object> row : statsMapper.selectMySalaryDistribution(userId)) {
            String range = stringValue(row, "range");
            if (!range.isEmpty()) {
                counts.put(range, longValue(row, "count"));
            }
        }

        List<SalaryRangeVO> result = new ArrayList<>();
        for (Map.Entry<String, Long> entry : counts.entrySet()) {
            SalaryRangeVO vo = new SalaryRangeVO();
            vo.setRange(entry.getKey());
            vo.setCount(entry.getValue());
            result.add(vo);
        }
        return result;
    }

    @Override
    public AbilityVO getMyAbility(Long userId) {
        Map<String, Object> row = statsMapper.selectMyAbilityRaw(userId);
        long skillCount = longValue(row, "skillCount");
        long applyCount = longValue(row, "applyCount");
        double avgRating = doubleValue(row, "avgRating");
        long creditScore = longValue(row, "creditScore");
        long interviewCount = longValue(row, "interviewCount");
        long favoriteCount = longValue(row, "favoriteCount");

        AbilityVO vo = new AbilityVO();
        vo.getDimensions().add(dimension("简历技能", skillCount * 15));
        vo.getDimensions().add(dimension("投递活跃", applyCount * 20));
        vo.getDimensions().add(dimension("面试表现", avgRating * 20));
        vo.getDimensions().add(dimension("信誉度", creditScore));
        vo.getDimensions().add(dimension("面试经验", interviewCount * 25));
        vo.getDimensions().add(dimension("求职互动", favoriteCount * 20));
        return vo;
    }

    // ==================== B. 企业招聘漏斗 ====================

    @Override
    public CompanyFunnelVO getCompanyFunnel(Long userId) {
        Map<String, Object> row = statsMapper.selectCompanyFunnel(userId);
        CompanyFunnelVO vo = new CompanyFunnelVO();
        vo.setPublished(longValue(row, "published"));
        vo.setApplications(longValue(row, "applications"));
        vo.setScreened(longValue(row, "screened"));
        vo.setInterviews(longValue(row, "interviews"));
        vo.setOffers(longValue(row, "offers"));
        return vo;
    }

    @Override
    public CompanyOverviewVO getCompanyOverview(Long userId) {
        Map<String, Object> row = statsMapper.selectCompanyOverview(userId);
        long totalApplications = longValue(row, "totalApplications");
        long screened = longValue(row, "screened");
        double avgRating = doubleValue(row, "avgRating");
        // 平均匹配度：优先按面试评分折算（1-5 分制放大到百分制）；无评分时按简历筛选率折算。
        double matchScore = avgRating > 0
                ? avgRating * 20
                : (totalApplications > 0 ? screened * 100.0 / totalApplications : 0.0);

        CompanyOverviewVO vo = new CompanyOverviewVO();
        vo.setActiveJobs(longValue(row, "activeJobs"));
        vo.setTotalApplications(totalApplications);
        vo.setPendingResumes(longValue(row, "pendingResumes"));
        vo.setInterviewCount(longValue(row, "interviewCount"));
        vo.setAvgMatchScore(round2(matchScore));
        return vo;
    }

    // ==================== C. 审计风控看板 ====================

    @Override
    public AuditOverviewVO getAuditOverview() {
        Map<String, Object> row = statsMapper.selectAuditOverview();
        AuditOverviewVO vo = new AuditOverviewVO();
        vo.setTodayOperations(longValue(row, "todayOperations"));
        vo.setFailedOperations(longValue(row, "failedOperations"));
        vo.setActiveUsers(longValue(row, "activeUsers"));
        vo.setSuspiciousIps(longValue(row, "suspiciousIps"));
        return vo;
    }

    @Override
    public List<RiskItemVO> getAuditRisk() {
        List<RiskItemVO> result = new ArrayList<>();
        for (Map<String, Object> row : statsMapper.selectAuditRisk()) {
            long count = longValue(row, "count");
            long failed = longValue(row, "failedCount");
            RiskItemVO vo = new RiskItemVO();
            vo.setIp(stringValue(row, "ip"));
            Object userId = row.get("userId");
            vo.setUserId(userId instanceof Number ? ((Number) userId).longValue() : null);
            vo.setOperation(stringValue(row, "operation"));
            vo.setCount(count);
            vo.setLevel(riskLevel(count, failed));
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<AuditTrendPointVO> getAuditTrend() {
        List<Map<String, Object>> rows = statsMapper.selectAuditTrend();
        Map<String, Long> totals = toCountMap(rows, "total");
        Map<String, Long> failed = toCountMap(rows, "failed");

        List<AuditTrendPointVO> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            String date = today.minusDays(i).format(DATE_FMT);
            AuditTrendPointVO point = new AuditTrendPointVO();
            point.setDate(date);
            point.setTotal(totals.getOrDefault(date, 0L));
            point.setFailed(failed.getOrDefault(date, 0L));
            result.add(point);
        }
        return result;
    }

    // ==================== 工具方法 ====================

    private static Map<String, Long> toCountMap(List<Map<String, Object>> rows, String countKey) {
        Map<String, Long> map = new LinkedHashMap<>();
        if (rows == null) {
            return map;
        }
        for (Map<String, Object> row : rows) {
            String date = stringValue(row, "date");
            if (!date.isEmpty()) {
                map.put(date, longValue(row, countKey));
            }
        }
        return map;
    }

    private static long longValue(Map<String, Object> row, String key) {
        if (row == null) {
            return 0L;
        }
        Object value = row.get(key);
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }

    private static double doubleValue(Map<String, Object> row, String key) {
        if (row == null) {
            return 0.0;
        }
        Object value = row.get(key);
        return value instanceof Number ? ((Number) value).doubleValue() : 0.0;
    }

    private static String stringValue(Map<String, Object> row, String key) {
        if (row == null) {
            return "";
        }
        Object value = row.get(key);
        return value == null ? "" : value.toString();
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static AbilityDimensionVO dimension(String name, double rawScore) {
        AbilityDimensionVO vo = new AbilityDimensionVO();
        vo.setName(name);
        vo.setScore(clampScore(rawScore));
        return vo;
    }

    private static int clampScore(double score) {
        if (Double.isNaN(score) || score <= 0) {
            return 0;
        }
        return (int) Math.round(Math.min(100.0, score));
    }

    /** 风险等级：高频或多次失败优先判为 high。 */
    private static String riskLevel(long count, long failed) {
        if (count >= 20 || failed >= 5) {
            return "high";
        }
        if (count >= 10 || failed >= 2) {
            return "medium";
        }
        return "low";
    }
}
