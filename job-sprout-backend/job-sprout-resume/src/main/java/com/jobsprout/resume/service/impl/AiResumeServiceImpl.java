package com.jobsprout.resume.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.llm.LlmClient;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.resume.dto.AiDiagnoseDTO;
import com.jobsprout.resume.entity.Resume;
import com.jobsprout.resume.entity.ResumeReport;
import com.jobsprout.resume.entity.UserSkill;
import com.jobsprout.resume.mapper.ResumeMapper;
import com.jobsprout.resume.mapper.ResumeReportMapper;
import com.jobsprout.resume.mapper.UserSkillMapper;
import com.jobsprout.resume.service.AiResumeService;
import com.jobsprout.resume.vo.LlmDiagnosis;
import com.jobsprout.resume.vo.ResumeReportVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 简历诊断：大模型优先 + 本地规则引擎降级。
 *
 * <p>大模型按六个维度打分并给出针对性建议；总分仍由固定权重计算，避免模型自相矛盾。
 * 未配置 key 或调用失败时，回落到基于字段完整度、技能数量、描述长度与量化信号的规则评分。
 */
@Service
@RequiredArgsConstructor
public class AiResumeServiceImpl implements AiResumeService {
    private final ResumeMapper resumeMapper;
    private final UserSkillMapper userSkillMapper;
    private final ResumeReportMapper reportMapper;
    private final ObjectMapper objectMapper;
    private final LlmClient llmClient;

    private static final Map<String, Double> WEIGHTS = new LinkedHashMap<>();
    private static final Map<String, String> STRENGTH_HINTS = new LinkedHashMap<>();
    private static final Map<String, String> WEAKNESS_HINTS = new LinkedHashMap<>();
    private static final Map<String, String> SUGGESTIONS = new LinkedHashMap<>();
    private static final Pattern NUMBER = Pattern.compile("\\d+(?:\\.\\d+)?");
    private static final Pattern RESULT_VERB = Pattern.compile("提升|降低|增长|减少|优化|缩短|提高|节省|达成|支撑");

    private static final String DIAGNOSIS_SYSTEM_PROMPT = """
            你是一位有十年经验的资深简历顾问与 HR，请对求职者的简历做专业诊断。
            请严格只输出一个 JSON 对象，不要输出 Markdown、解释或任何多余文字。
            JSON 结构：
            {"dimensions":{"信息完整度":80,"技能丰富度":70,"项目经验":85,"教育背景":90,"自我介绍质量":60,"量化成果":50},
            "strengths":"优势概述","weaknesses":"短板概述","suggestions":"每行一条建议","overallComment":"总体评价"}
            要求：
            - dimensions 必须包含且仅包含这六个键：信息完整度、技能丰富度、项目经验、教育背景、自我介绍质量、量化成果；
            - 每个分数为 0-100 的整数，必须依据简历实际内容打分，不要一律给高分；
            - strengths 与 weaknesses 要具体指出简历中做得好和不足的地方；
            - suggestions 用换行分隔 3-5 条可落地的修改建议，每条一句话；
            - overallComment 用一段话概括，100 字以内；
            - 全部使用中文。
            """;

    static {
        WEIGHTS.put("信息完整度", 0.20);
        WEIGHTS.put("技能丰富度", 0.15);
        WEIGHTS.put("项目经验", 0.25);
        WEIGHTS.put("教育背景", 0.15);
        WEIGHTS.put("自我介绍质量", 0.15);
        WEIGHTS.put("量化成果", 0.10);

        STRENGTH_HINTS.put("信息完整度", "联系方式与基本信息齐全，HR 能快速了解你的情况。");
        STRENGTH_HINTS.put("技能丰富度", "技能关键词覆盖较广，更容易通过技术栈初筛。");
        STRENGTH_HINTS.put("项目经验", "项目与实习描述详实，能看到完整的职责和技术细节。");
        STRENGTH_HINTS.put("教育背景", "学历、学校、专业与毕业时间信息完整。");
        STRENGTH_HINTS.put("自我介绍质量", "自我评价篇幅适中并包含求职方向，个人重点清晰。");
        STRENGTH_HINTS.put("量化成果", "描述中包含可验证的数据，成果更有说服力。");

        WEAKNESS_HINTS.put("信息完整度", "手机号、邮箱、学校等字段有缺失，会降低简历可信度。");
        WEAKNESS_HINTS.put("技能丰富度", "识别到的技能关键词偏少，技术栈覆盖不足，容易错过关键词筛选。");
        WEAKNESS_HINTS.put("项目经验", "项目/实习描述过短，缺少职责、技术栈与结果的展开说明。");
        WEAKNESS_HINTS.put("教育背景", "学历、学校、专业或毕业年份未填写完整。");
        WEAKNESS_HINTS.put("自我介绍质量", "自我介绍过于简短或缺少求职方向，难以体现个人亮点。");
        WEAKNESS_HINTS.put("量化成果", "描述中缺少具体数字，成果难以衡量。");

        SUGGESTIONS.put("信息完整度", "补齐手机号、邮箱、学校、专业等基础字段；HR 首屏筛选时这些信息缺失会直接降低可信度。");
        SUGGESTIONS.put("技能丰富度", "在「专业技能」中列出至少 6-8 个与目标岗位相关的关键词，并在「我的技能」中标注 1-5 级熟练度；把 Java、Spring Boot、MySQL、Redis 分开列，不要只写「熟悉后端开发」。");
        SUGGESTIONS.put("项目经验", "每个项目按「业务背景 → 我负责的模块 → 使用的技术栈 → 上线结果」四段式重写，单项目描述不少于 150 字；实习经历同样补充具体职责与产出。");
        SUGGESTIONS.put("教育背景", "填写学历（本科/硕士等）、学校全称、专业名称与毕业年份；在读生注明预计毕业时间。");
        SUGGESTIONS.put("自我介绍质量", "将自我评价改写为三段：①经验年限与核心能力概括；②两个最能体现能力的项目亮点；③明确求职方向，全文控制在 150-250 字。");
        SUGGESTIONS.put("量化成果", "为项目补充可验证的数字，例如「接口 QPS 提升 40%」「日活从 1 万增长到 5 万」「查询耗时从 800ms 降到 120ms」「独立负责 3 个核心模块」。");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResumeReportVO diagnose(Long userId, AiDiagnoseDTO request) {
        Resume resume = request.getResumeId() != null
                ? ownedResume(userId, request.getResumeId()) : defaultResume(userId);
        if (resume == null) throw new BusinessException(ResultCode.NOT_FOUND, "请先创建简历再进行诊断");

        List<UserSkill> userSkills = userSkillMapper.selectList(
                new LambdaQueryWrapper<UserSkill>().eq(UserSkill::getUserId, userId));
        int skillCount = skillTokenCount(resume.getSkills()) + (userSkills == null ? 0 : userSkills.size());

        String targetJob = request.getTargetJob() == null || request.getTargetJob().isBlank()
                ? null : request.getTargetJob().trim();

        Map<String, Integer> dimensions = new LinkedHashMap<>();
        dimensions.put("信息完整度", scoreCompleteness(resume));
        dimensions.put("技能丰富度", scoreSkills(resume, userSkills));
        dimensions.put("项目经验", scoreProjects(resume));
        dimensions.put("教育背景", scoreEducation(resume));
        dimensions.put("自我介绍质量", scoreSelfIntro(resume));
        dimensions.put("量化成果", scoreQuantitative(resume));

        Optional<LlmDiagnosis> llm = requestLlmDiagnosis(resume, userSkills, targetJob);
        Map<String, Integer> finalDimensions = llm.isPresent()
                ? mergeDimensions(dimensions, llm.get()) : dimensions;

        double weighted = 0;
        for (Map.Entry<String, Integer> entry : finalDimensions.entrySet()) {
            weighted += entry.getValue() * WEIGHTS.get(entry.getKey());
        }
        int total = Math.max(0, Math.min(100, (int) Math.round(weighted)));

        ResumeReport report = new ResumeReport();
        report.setUserId(userId);
        report.setResumeId(resume.getId());
        report.setTargetJob(targetJob);
        report.setScore(total);
        report.setDimensions(writeDimensions(finalDimensions));
        report.setStrengths(preferLlmText(llm.map(LlmDiagnosis::getStrengths).orElse(null),
                buildStrengths(finalDimensions)));
        report.setWeaknesses(preferLlmText(llm.map(LlmDiagnosis::getWeaknesses).orElse(null),
                buildWeaknesses(finalDimensions, skillCount)));
        report.setSuggestions(preferLlmText(llm.map(LlmDiagnosis::getSuggestions).orElse(null),
                buildSuggestions(finalDimensions, targetJob)));
        if (reportMapper.insert(report) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "诊断报告保存失败");
        }
        return ResumeReportVO.from(report, finalDimensions);
    }

    @Override
    public List<ResumeReportVO> history(Long userId) {
        List<ResumeReport> reports = reportMapper.selectList(new LambdaQueryWrapper<ResumeReport>()
                .eq(ResumeReport::getUserId, userId).orderByDesc(ResumeReport::getCreateTime));
        return reports.stream()
                .map(report -> ResumeReportVO.from(report, readDimensions(report.getDimensions())))
                .collect(Collectors.toList());
    }

    @Override
    public ResumeReportVO detail(Long userId, Long id) {
        ResumeReport report = reportMapper.selectById(id);
        if (report == null || !userId.equals(report.getUserId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "诊断报告不存在");
        }
        return ResumeReportVO.from(report, readDimensions(report.getDimensions()));
    }

    /** 组装简历诊断提示词。手机号与邮箱不发送给模型，避免不必要地暴露隐私。 */
    private Optional<LlmDiagnosis> requestLlmDiagnosis(Resume resume,
                                                        List<UserSkill> userSkills,
                                                        String targetJob) {
        if (!llmClient.isAvailable()) return Optional.empty();
        StringBuilder prompt = new StringBuilder();
        prompt.append("目标岗位：").append(targetJob == null ? "不限" : targetJob).append('\n')
                .append("姓名：").append(nullToEmpty(resume.getRealName())).append('\n')
                .append("学历：").append(nullToEmpty(resume.getEducation()))
                .append("，学校：").append(nullToEmpty(resume.getSchool()))
                .append("，专业：").append(nullToEmpty(resume.getMajor()))
                .append("，毕业年份：")
                .append(resume.getGraduationYear() == null ? "未填写" : resume.getGraduationYear()).append('\n')
                .append("专业技能：").append(nullToEmpty(resume.getSkills())).append('\n');
        if (userSkills != null && !userSkills.isEmpty()) {
            prompt.append("结构化技能：")
                    .append(userSkills.stream().map(UserSkill::getSkillName).collect(Collectors.joining("、")))
                    .append('\n');
        }
        prompt.append("自我介绍：").append(nullToEmpty(resume.getSelfIntro())).append('\n')
                .append("项目经历：").append(nullToEmpty(resume.getProjectExperience())).append('\n')
                .append("实习经历：").append(nullToEmpty(resume.getInternshipExperience())).append('\n')
                .append("\n请基于以上简历内容输出诊断 JSON。");
        return llmClient.chatJson(DIAGNOSIS_SYSTEM_PROMPT, prompt.toString(), LlmDiagnosis.class);
    }

    /** 模型维度分必须覆盖全部六项，否则整体回落规则分，保证总分计算口径一致。 */
    private Map<String, Integer> mergeDimensions(Map<String, Integer> ruleDimensions, LlmDiagnosis llm) {
        if (llm.getDimensions() == null || llm.getDimensions().isEmpty()) return ruleDimensions;
        Map<String, Integer> merged = new LinkedHashMap<>();
        for (String key : ruleDimensions.keySet()) {
            Integer value = llm.getDimensions().get(key);
            if (value == null) return ruleDimensions;
            merged.put(key, Math.max(0, Math.min(100, value)));
        }
        return merged;
    }

    private String preferLlmText(String llmText, String fallback) {
        return llmText == null || llmText.isBlank() ? fallback : llmText.trim();
    }

    private Resume ownedResume(Long userId, Long id) {
        Resume resume = resumeMapper.selectOne(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getId, id).eq(Resume::getUserId, userId));
        if (resume == null) throw new BusinessException(ResultCode.NOT_FOUND, "简历不存在或不属于当前用户");
        return resume;
    }

    private Resume defaultResume(Long userId) {
        return resumeMapper.selectOne(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getUserId, userId).orderByDesc(Resume::getIsDefault)
                .orderByDesc(Resume::getId).last("LIMIT 1"));
    }

    /** 信息完整度：核心字段权重高，次要字段权重低，总分 100。 */
    private int scoreCompleteness(Resume r) {
        int score = 0;
        if (has(r.getRealName())) score += 15;
        if (has(r.getPhone())) score += 15;
        if (has(r.getEmail())) score += 15;
        if (r.getGender() != null) score += 10;
        if (r.getBirthday() != null) score += 10;
        if (has(r.getEducation())) score += 10;
        if (has(r.getSchool())) score += 10;
        if (has(r.getMajor())) score += 10;
        if (has(r.getGraduationYear())) score += 5;
        return score;
    }

    /** 技能丰富度：简历技能词数量为主，结构化技能标签额外加分。 */
    private int scoreSkills(Resume r, List<UserSkill> userSkills) {
        int count = skillTokenCount(r.getSkills()) + (userSkills == null ? 0 : userSkills.size());
        return Math.min(100, count * 12);
    }

    /** 项目经验：项目描述长度与实习描述长度分段计分。 */
    private int scoreProjects(Resume r) {
        int project = length(r.getProjectExperience());
        int internship = length(r.getInternshipExperience());
        int score = 0;
        if (project >= 200) score += 70;
        else if (project >= 100) score += 55;
        else if (project >= 50) score += 40;
        else if (project > 0) score += 20;

        if (internship >= 150) score += 30;
        else if (internship >= 80) score += 22;
        else if (internship >= 30) score += 14;
        else if (internship > 0) score += 6;
        return Math.min(100, score);
    }

    private int scoreEducation(Resume r) {
        int score = 0;
        if (has(r.getEducation())) score += 30;
        if (has(r.getSchool())) score += 30;
        if (has(r.getMajor())) score += 25;
        if (has(r.getGraduationYear())) score += 15;
        return score;
    }

    /** 自我介绍质量：篇幅 + 是否点明求职方向 + 是否含数字。 */
    private int scoreSelfIntro(Resume r) {
        String intro = nullToEmpty(r.getSelfIntro());
        int len = intro.length();
        int score;
        if (len >= 200) score = 80;
        else if (len >= 100) score = 65;
        else if (len >= 50) score = 45;
        else if (len > 0) score = 25;
        else score = 0;
        if (intro.contains("岗位") || intro.contains("职位") || intro.contains("方向") || intro.contains("求职意向")) {
            score += 10;
        }
        if (NUMBER.matcher(intro).find()) score += 10;
        return Math.min(100, score);
    }

    /** 量化成果：百分号、数字个数、结果动词共同决定。 */
    private int scoreQuantitative(Resume r) {
        String text = nullToEmpty(r.getProjectExperience()) + " " + nullToEmpty(r.getInternshipExperience())
                + " " + nullToEmpty(r.getSelfIntro());
        int score = 0;
        if (text.contains("%") || text.contains("％")) score += 30;
        Matcher matcher = NUMBER.matcher(text);
        int numbers = 0;
        while (matcher.find()) numbers++;
        score += Math.min(50, numbers * 10);
        if (RESULT_VERB.matcher(text).find()) score += 20;
        return Math.min(100, score);
    }

    private String buildStrengths(Map<String, Integer> dimensions) {
        List<String> items = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : dimensions.entrySet()) {
            if (entry.getValue() >= 75) {
                items.add(entry.getKey() + "表现突出（" + entry.getValue() + "分）：" + STRENGTH_HINTS.get(entry.getKey()));
            }
        }
        if (items.isEmpty()) items.add("各维度暂未达到优秀线，但基础信息已具备，按下方建议逐项完善即可快速提升。");
        return String.join("\n", items);
    }

    private String buildWeaknesses(Map<String, Integer> dimensions, int skillCount) {
        List<String> items = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : dimensions.entrySet()) {
            if (entry.getValue() < 60) {
                String hint = "技能丰富度".equals(entry.getKey())
                        ? "当前仅识别到 " + skillCount + " 项技能，技术栈覆盖不足，容易错过关键词筛选。"
                        : WEAKNESS_HINTS.get(entry.getKey());
                items.add(entry.getKey() + "偏弱（" + entry.getValue() + "分）：" + hint);
            }
        }
        if (items.isEmpty()) items.add("六个维度均在 60 分以上，暂无明显短板，保持内容更新即可。");
        return String.join("\n", items);
    }

    private String buildSuggestions(Map<String, Integer> dimensions, String targetJob) {
        List<String> items = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : dimensions.entrySet()) {
            if (entry.getValue() < 80) items.add(SUGGESTIONS.get(entry.getKey()));
        }
        if (targetJob != null) {
            items.add("针对「" + targetJob + "」岗位，请把招聘描述中出现的高频技术词原样写进「专业技能」与项目描述，"
                    + "并确保至少两个项目能对应这些关键词；投递前可到「人岗匹配」查看具体缺失技能。");
        }
        if (items.isEmpty()) {
            items.add("简历整体质量较好；建议针对不同岗位调整技能关键词顺序，并在每次项目迭代后补充新的量化成果。");
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(i + 1).append(". ").append(items.get(i));
        }
        return sb.toString();
    }

    private String writeDimensions(Map<String, Integer> dimensions) {
        try {
            return objectMapper.writeValueAsString(dimensions);
        } catch (Exception ex) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "维度评分序列化失败");
        }
    }

    private Map<String, Integer> readDimensions(String json) {
        if (json == null || json.isBlank()) return Collections.emptyMap();
        try {
            return objectMapper.readValue(json, new TypeReference<LinkedHashMap<String, Integer>>() {});
        } catch (Exception ex) {
            return Collections.emptyMap();
        }
    }

    private int skillTokenCount(String skills) {
        if (skills == null || skills.isBlank()) return 0;
        String[] parts = skills.split("[,，、;；\\n\\r\\t/|]+");
        List<String> tokens = new ArrayList<>();
        for (String part : parts) {
            String token = part.trim();
            if (!token.isEmpty() && !tokens.contains(token)) tokens.add(token);
        }
        return tokens.size();
    }

    private boolean has(String value) { return value != null && !value.isBlank(); }
    private int length(String value) { return value == null ? 0 : value.trim().length(); }
    private String nullToEmpty(String value) { return value == null ? "" : value; }
}
