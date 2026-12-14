package com.jobsprout.resume.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.resume.dto.SkillDTO;
import com.jobsprout.resume.dto.UserSkillsDTO;
import com.jobsprout.resume.entity.JobInfo;
import com.jobsprout.resume.entity.Resume;
import com.jobsprout.resume.entity.UserSkill;
import com.jobsprout.resume.mapper.JobInfoMapper;
import com.jobsprout.resume.mapper.ResumeMapper;
import com.jobsprout.resume.mapper.UserSkillMapper;
import com.jobsprout.resume.service.MatchService;
import com.jobsprout.resume.vo.MatchResultVO;
import com.jobsprout.resume.vo.UserSkillVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 人岗匹配：用关键词库从职位文本中识别技术要求，与用户简历技能及结构化技能标签比对，
 * 输出已覆盖/缺失技能与可操作的补齐建议。关键词库覆盖常见前后端、运维与算法栈。
 */
@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {
    private final ResumeMapper resumeMapper;
    private final UserSkillMapper userSkillMapper;
    private final JobInfoMapper jobInfoMapper;

    /** 技能名 -> 别名词列表，别名统一按小写、去分隔符后匹配。 */
    private static final Map<String, List<String>> KEYWORDS = new LinkedHashMap<>();

    static {
        KEYWORDS.put("Java", List.of("java", "jdk"));
        KEYWORDS.put("Spring Boot", List.of("spring boot", "springboot", "spring-boot", "spring"));
        KEYWORDS.put("Spring Cloud", List.of("spring cloud", "springcloud", "eureka", "nacos", "feign"));
        KEYWORDS.put("MySQL", List.of("mysql"));
        KEYWORDS.put("Redis", List.of("redis"));
        KEYWORDS.put("MongoDB", List.of("mongodb", "mongo"));
        KEYWORDS.put("Elasticsearch", List.of("elasticsearch", "es"));
        KEYWORDS.put("MyBatis", List.of("mybatis"));
        KEYWORDS.put("Vue", List.of("vue"));
        KEYWORDS.put("React", List.of("react"));
        KEYWORDS.put("JavaScript", List.of("javascript", "js", "typescript", "ts"));
        KEYWORDS.put("HTML/CSS", List.of("html", "css"));
        KEYWORDS.put("Node.js", List.of("node.js", "nodejs"));
        KEYWORDS.put("Python", List.of("python"));
        KEYWORDS.put("Go", List.of("golang", "go"));
        KEYWORDS.put("C++", List.of("c++", "cpp"));
        KEYWORDS.put("PHP", List.of("php"));
        KEYWORDS.put("Docker", List.of("docker", "容器化"));
        KEYWORDS.put("Kubernetes", List.of("kubernetes", "k8s"));
        KEYWORDS.put("Linux", List.of("linux", "shell"));
        KEYWORDS.put("Git", List.of("git"));
        KEYWORDS.put("消息队列", List.of("kafka", "rabbitmq", "rocketmq", "消息队列"));
        KEYWORDS.put("分布式", List.of("分布式", "distributed", "zookeeper", "dubbo"));
        KEYWORDS.put("微服务", List.of("微服务", "microservice"));
        KEYWORDS.put("多线程与并发", List.of("多线程", "并发", "thread", "线程池"));
        KEYWORDS.put("JVM 调优", List.of("jvm", "gc调优", "性能调优"));
        KEYWORDS.put("算法", List.of("算法", "数据结构", "leetcode", "动态规划"));
        KEYWORDS.put("机器学习", List.of("机器学习", "深度学习", "machine learning", "pytorch", "tensorflow"));
        KEYWORDS.put("数据分析", List.of("数据分析", "excel", "数据仓库", "bi"));
        KEYWORDS.put("软件测试", List.of("测试", "junit", "qa", "自动化测试"));
        KEYWORDS.put("Nginx", List.of("nginx"));
        KEYWORDS.put("Android", List.of("android", "kotlin"));
        KEYWORDS.put("iOS", List.of("ios", "swift"));
        KEYWORDS.put("产品设计", List.of("产品经理", "需求分析", "原型设计"));
    }

    @Override
    public MatchResultVO matchJob(Long userId, Long jobId) {
        JobInfo job = jobInfoMapper.selectJobById(jobId);
        if (job == null) throw new BusinessException(ResultCode.NOT_FOUND, "职位不存在或已下架");
        return compute(job, loadUserSkillText(userId), loadUserSkills(userId));
    }

    @Override
    public List<MatchResultVO> matchJobs(Long userId) {
        String userText = loadUserSkillText(userId);
        List<UserSkill> skills = loadUserSkills(userId);
        return jobInfoMapper.selectRecommendJobs().stream()
                .map(job -> compute(job, userText, skills))
                .sorted(Comparator.comparing(MatchResultVO::getScore).reversed())
                .limit(10)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSkills(Long userId, UserSkillsDTO request) {
        userSkillMapper.delete(new LambdaQueryWrapper<UserSkill>().eq(UserSkill::getUserId, userId));
        if (request.getSkills() == null || request.getSkills().isEmpty()) return;
        Set<String> seen = new HashSet<>();
        for (SkillDTO item : request.getSkills()) {
            if (item == null || item.getName() == null || item.getName().isBlank()) continue;
            String name = item.getName().trim();
            if (!seen.add(name)) continue;
            UserSkill skill = new UserSkill();
            skill.setUserId(userId);
            skill.setSkillName(name);
            int level = item.getLevel() == null ? 3 : Math.max(1, Math.min(5, item.getLevel()));
            skill.setLevel(level);
            skill.setCategory(item.getCategory() == null || item.getCategory().isBlank()
                    ? null : item.getCategory().trim());
            skill.setCreateTime(LocalDateTime.now());
            userSkillMapper.insert(skill);
        }
    }

    @Override
    public List<UserSkillVO> listSkills(Long userId) {
        return loadUserSkills(userId).stream().map(skill -> {
            UserSkillVO vo = new UserSkillVO();
            vo.setId(skill.getId());
            vo.setName(skill.getSkillName());
            vo.setLevel(skill.getLevel());
            vo.setCategory(skill.getCategory());
            return vo;
        }).collect(Collectors.toList());
    }

    private MatchResultVO compute(JobInfo job, String userText, List<UserSkill> userSkills) {
        String jobText = normalize(job.getTitle() + " " + job.getDescription() + " "
                + job.getResponsibilities() + " " + job.getRequirements() + " " + job.getTags());
        List<String> required = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : KEYWORDS.entrySet()) {
            if (matchesAny(jobText, entry.getValue())) required.add(entry.getKey());
        }

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String skill : required) {
            if (matchesAny(userText, KEYWORDS.get(skill))) matched.add(skill);
            else missing.add(skill);
        }

        int score;
        String suggestion;
        if (required.isEmpty()) {
            score = 60;
            suggestion = "该职位描述中未识别到明确的技术栈关键词，建议在简历中补充技能标签，"
                    + "或优先选择技术栈描述更具体的岗位以获得精准匹配。";
        } else {
            int levelSum = 0;
            int levelCount = 0;
            for (String skill : matched) {
                Integer level = findLevel(skill, userSkills);
                if (level != null) { levelSum += level; levelCount++; }
            }
            double bonus = levelCount > 0 ? levelSum / (double) levelCount - 3 : 0;
            score = Math.max(0, Math.min(100,
                    (int) Math.round(matched.size() * 100.0 / required.size() + bonus)));
            suggestion = buildSuggestion(score, job.getTitle(), matched, missing, required.size());
        }

        MatchResultVO vo = new MatchResultVO();
        vo.setJobId(job.getId());
        vo.setJobTitle(job.getTitle());
        vo.setScore(score);
        vo.setMatchedSkills(matched);
        vo.setMissingSkills(missing);
        vo.setSuggestion(suggestion);
        return vo;
    }

    private String buildSuggestion(int score, String jobTitle, List<String> matched,
                                   List<String> missing, int requiredCount) {
        String prefix = "针对「" + (jobTitle == null || jobTitle.isBlank() ? "该职位" : jobTitle) + "」，";
        String covered = matched.isEmpty() ? "暂无" : String.join("、", matched);
        if (score >= 85) {
            return prefix + "你的技能已覆盖 " + matched.size() + "/" + requiredCount + " 项核心要求（" + covered
                    + "），匹配度高；建议把这些技能放在简历技能列表前几位，并用至少一个项目说明使用场景与成果。";
        }
        if (score >= 60) {
            String focus = missing.isEmpty() ? "相关项目案例"
                    : String.join("、", missing.subList(0, Math.min(3, missing.size()))) + " 相关经验";
            return prefix + "已覆盖 " + matched.size() + "/" + requiredCount + " 项要求（" + covered
                    + "），匹配度良好；建议补充 " + focus + "，并在项目描述中明确写出对应技术栈。";
        }
        return prefix + "仅覆盖 " + matched.size() + "/" + requiredCount + " 项要求，匹配度偏低；建议优先补足 "
                + String.join("、", missing) + "，把招聘描述中的高频技术词写进技能标签，并为每项补充一个可量化的项目案例。";
    }

    private String loadUserSkillText(Long userId) {
        StringBuilder sb = new StringBuilder();
        Resume resume = resumeMapper.selectOne(new LambdaQueryWrapper<Resume>()
                .eq(Resume::getUserId, userId).orderByDesc(Resume::getIsDefault)
                .orderByDesc(Resume::getId).last("LIMIT 1"));
        if (resume != null && resume.getSkills() != null) sb.append(resume.getSkills()).append(' ');
        for (UserSkill skill : loadUserSkills(userId)) {
            if (skill.getSkillName() != null) sb.append(skill.getSkillName()).append(' ');
        }
        return normalize(sb.toString());
    }

    private List<UserSkill> loadUserSkills(Long userId) {
        return userSkillMapper.selectList(new LambdaQueryWrapper<UserSkill>()
                .eq(UserSkill::getUserId, userId).orderByDesc(UserSkill::getLevel)
                .orderByAsc(UserSkill::getId));
    }

    private Integer findLevel(String skill, List<UserSkill> userSkills) {
        if (userSkills == null) return null;
        for (UserSkill userSkill : userSkills) {
            if (userSkill.getLevel() == null || userSkill.getSkillName() == null) continue;
            String name = normalize(userSkill.getSkillName());
            for (String alias : KEYWORDS.get(skill)) {
                if (containsKeyword(name, normalize(alias))) return userSkill.getLevel();
            }
        }
        return null;
    }

    private boolean matchesAny(String text, List<String> aliases) {
        for (String alias : aliases) {
            if (containsKeyword(text, normalize(alias))) return true;
        }
        return false;
    }

    /** 短别名用词边界避免误命中（如 go 不应命中 django），长别名直接包含匹配。 */
    private boolean containsKeyword(String text, String keyword) {
        if (keyword == null || keyword.isEmpty()) return false;
        if (keyword.length() <= 2) {
            return Pattern.compile("(?<![a-z0-9])" + Pattern.quote(keyword) + "(?![a-z0-9])")
                    .matcher(text).find();
        }
        return text.contains(keyword);
    }

    private String normalize(String value) {
        if (value == null) return "";
        return value.toLowerCase(Locale.ROOT).replaceAll("[\\s\\-./_]+", "");
    }
}
