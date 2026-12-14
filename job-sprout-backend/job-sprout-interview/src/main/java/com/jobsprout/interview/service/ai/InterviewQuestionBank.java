package com.jobsprout.interview.service.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * 内置面试题库与选题规则。不依赖外部大模型，按面试方向和职位关键词返回有质量的题目。
 */
public final class InterviewQuestionBank {

    public static final String DIRECTION_TECH = "技术面";
    public static final String DIRECTION_PROJECT = "项目面";
    public static final String DIRECTION_HR = "HR面";

    private static final List<BankQuestion> JAVA = List.of(
            new BankQuestion("JAVA", "Java基础", "请解释 Java 中 == 与 equals 的区别，并说明为什么重写 equals 时必须重写 hashCode？",
                    "从对象引用比较、值比较、HashMap 哈希冲突三个层次展开。",
                    List.of("equals", "hashCode", "引用", "对象", "HashMap", "重写", "内存地址", "哈希")),
            new BankQuestion("JAVA", "Java集合", "谈谈 HashMap 的底层实现原理以及扩容机制。",
                    "说明数组加链表/红黑树结构、负载因子与扩容触发条件。",
                    List.of("数组", "链表", "红黑树", "扩容", "负载因子", "哈希", "冲突", "节点", "put")),
            new BankQuestion("JAVA", "并发编程", "什么是 Java 内存模型（JMM）？volatile 关键字的作用是什么？",
                    "从可见性、有序性和禁止指令重排序角度回答。",
                    List.of("可见性", "有序性", "主内存", "工作内存", "volatile", "指令重排", "原子性", "线程")),
            new BankQuestion("JAVA", "并发编程", "请说明 synchronized 和 ReentrantLock 的区别及适用场景。",
                    "对比可重入性、公平性、可中断性和释放锁方式。",
                    List.of("锁", "可重入", "公平", "中断", "synchronized", "ReentrantLock", "释放", "性能", "并发")),
            new BankQuestion("JAVA", "Java基础", "Java 的异常体系是怎样的？受检异常和运行时异常有何区别？",
                    "说明 Throwable、Error、Exception 层级及 try/catch/finally 语义。",
                    List.of("Exception", "Error", "运行时异常", "受检异常", "try", "catch", "finally", "Throwable", "处理")),
            new BankQuestion("JAVA", "Java 8", "说说 Java 8 中 Stream API 的常用操作及其优势。",
                    "结合 filter、map、collect 说明函数式风格与并行能力。",
                    List.of("Stream", "lambda", "filter", "map", "collect", "函数式", "并行", "管道", "集合")),
            new BankQuestion("JAVA", "并发编程", "请解释线程池的核心参数以及常见的拒绝策略。",
                    "说明核心线程数、最大线程数、队列、存活时间和拒绝策略。",
                    List.of("核心线程", "最大线程", "队列", "拒绝策略", "存活时间", "线程池", "复用", "资源", "提交")),
            new BankQuestion("JAVA", "JVM", "什么是类加载机制？双亲委派模型的作用是什么？",
                    "描述加载、验证、准备、解析、初始化阶段与委派顺序。",
                    List.of("类加载", "双亲委派", "启动", "扩展", "应用", "安全", "加载器", "加载", "父加载器")),
            new BankQuestion("JAVA", "JVM", "谈一谈你对 JVM 垃圾回收机制的理解，常见 GC 算法有哪些？",
                    "从标记清除、复制、标记整理和分代收集角度说明。",
                    List.of("GC", "标记", "清除", "复制", "整理", "分代", "新生代", "老年代", "根")),
            new BankQuestion("JAVA", "Java基础", "接口和抽象类有什么区别？分别在什么场景下使用？",
                    "从继承方式、默认方法、多实现与模板设计角度对比。",
                    List.of("接口", "抽象类", "继承", "实现", "默认方法", "模板", "多态", "约束", "复用"))
    );

    private static final List<BankQuestion> FRONTEND = List.of(
            new BankQuestion("FRONTEND", "CSS基础", "请解释 CSS 盒模型，以及标准盒模型与 IE 盒模型的区别。",
                    "说明 content、padding、border、margin 与 box-sizing 属性。",
                    List.of("content", "padding", "border", "margin", "box-sizing", "宽度", "标准", "怪异", "布局")),
            new BankQuestion("FRONTEND", "JavaScript", "谈谈你对 JavaScript 事件循环的理解，宏任务和微任务有何区别？",
                    "从调用栈、任务队列、Promise 与 setTimeout 执行顺序说明。",
                    List.of("事件循环", "宏任务", "微任务", "Promise", "调用栈", "队列", "异步", "setTimeout", "执行")),
            new BankQuestion("FRONTEND", "Vue框架", "Vue 的响应式原理是什么？Vue2 和 Vue3 在实现上有何差异？",
                    "对比 Object.defineProperty 与 Proxy 的依赖收集方式。",
                    List.of("响应式", "Proxy", "defineProperty", "依赖收集", "发布订阅", "Vue2", "Vue3", "双向绑定", "数据")),
            new BankQuestion("FRONTEND", "React框架", "React 中虚拟 DOM 的作用是什么？Diff 算法的基本策略有哪些？",
                    "说明 key 的作用、同层比较和节点复用。",
                    List.of("虚拟DOM", "Diff", "key", "组件", "渲染", "复用", "同层", "节点", "性能")),
            new BankQuestion("FRONTEND", "浏览器", "什么是跨域？浏览器中如何解决跨域问题？",
                    "从同源策略、CORS、JSONP 与开发代理角度回答。",
                    List.of("同源策略", "跨域", "CORS", "JSONP", "代理", "域名", "端口", "协议", "请求")),
            new BankQuestion("FRONTEND", "CSS布局", "CSS 中如何实现垂直居中？请列举至少三种方式。",
                    "可结合 flex、grid、绝对定位与 transform 说明。",
                    List.of("flex", "absolute", "transform", "grid", "居中", "line-height", "定位", "布局", "元素")),
            new BankQuestion("FRONTEND", "JavaScript", "请说明 Promise 的三种状态以及 async/await 的原理。",
                    "说明状态流转、微任务队列与语法糖本质。",
                    List.of("pending", "fulfilled", "rejected", "Promise", "async", "await", "微任务", "状态", "异步")),
            new BankQuestion("FRONTEND", "性能优化", "前端性能优化有哪些常见手段？",
                    "从网络加载、渲染、缓存和资源体积三个维度展开。",
                    List.of("缓存", "压缩", "懒加载", "CDN", "合并", "图片", "首屏", "预加载", "HTTP"))
    );

    private static final List<BankQuestion> DATABASE = List.of(
            new BankQuestion("DATABASE", "事务基础", "请解释数据库事务的 ACID 特性。",
                    "分别解释原子性、一致性、隔离性、持久性及其实现意义。",
                    List.of("原子性", "一致性", "隔离性", "持久性", "事务", "回滚", "提交", "ACID", "数据")),
            new BankQuestion("DATABASE", "MySQL", "MySQL 的事务隔离级别有哪些？分别解决了什么问题？",
                    "结合脏读、不可重复读和幻读说明四种隔离级别。",
                    List.of("读未提交", "读已提交", "可重复读", "串行化", "脏读", "不可重复读", "幻读", "隔离", "级别")),
            new BankQuestion("DATABASE", "索引", "什么是索引？MySQL 中 B+ 树索引的结构特点是什么？",
                    "说明叶子节点、聚簇索引、回表与范围查询优势。",
                    List.of("索引", "B+树", "叶子节点", "聚簇", "非聚簇", "查询", "排序", "回表", "范围")),
            new BankQuestion("DATABASE", "SQL优化", "请说明 SQL 优化的一般思路，并举例说明如何分析慢查询。",
                    "结合 EXPLAIN 执行计划、索引命中与 SQL 改写说明。",
                    List.of("EXPLAIN", "索引", "慢查询", "执行计划", "全表扫描", "联表", "where", "limit", "优化")),
            new BankQuestion("DATABASE", "连接管理", "什么是数据库连接池？为什么需要使用连接池？",
                    "从连接复用、资源控制与性能开销角度说明。",
                    List.of("连接池", "复用", "连接", "性能", "资源", "最大连接", "超时", "初始化", "管理")),
            new BankQuestion("DATABASE", "SQL基础", "请解释左连接、右连接和内连接的区别。",
                    "结合主表、从表与匹配条件说明结果集差异。",
                    List.of("LEFT JOIN", "RIGHT JOIN", "INNER JOIN", "关联", "主表", "从表", "条件", "结果", "匹配")),
            new BankQuestion("DATABASE", "存储引擎", "MySQL 中 InnoDB 和 MyISAM 存储引擎有哪些区别？",
                    "从事务、锁粒度、外键和崩溃恢复角度对比。",
                    List.of("InnoDB", "MyISAM", "事务", "行锁", "表锁", "外键", "崩溃恢复", "索引", "计数")),
            new BankQuestion("DATABASE", "设计范式", "什么是数据库范式？简述第一、二、三范式的要求。",
                    "说明原子性、部分依赖与传递依赖的消除方式。",
                    List.of("范式", "第一范式", "第二范式", "第三范式", "原子性", "依赖", "主键", "冗余", "设计"))
    );

    private static final List<BankQuestion> ALGORITHM = List.of(
            new BankQuestion("ALGORITHM", "排序算法", "请描述快速排序的基本思路、时间复杂度及其稳定性。",
                    "说明分治、基准选取、分区过程与最坏情况。",
                    List.of("快速排序", "分治", "基准", "分区", "递归", "O(nlogn)", "不稳定", "最坏", "交换")),
            new BankQuestion("ALGORITHM", "数据结构", "什么是哈希表？如何解决哈希冲突？",
                    "对比链地址法与开放寻址法并说明负载因子。",
                    List.of("哈希", "冲突", "链地址", "开放寻址", "散列", "负载因子", "映射", "再哈希", "查找")),
            new BankQuestion("ALGORITHM", "树与遍历", "请说明二叉树的遍历方式有哪些，并描述中序遍历的思路。",
                    "说明前序、中序、后序、层序遍历及递归实现。",
                    List.of("前序", "中序", "后序", "层序", "递归", "栈", "左子树", "右子树", "根节点")),
            new BankQuestion("ALGORITHM", "动态规划", "谈一谈你对动态规划的理解，适合解决哪类问题？",
                    "从最优子结构、重叠子问题和状态转移方程说明。",
                    List.of("动态规划", "状态转移", "最优子结构", "重叠子问题", "背包", "递推", "备忘录", "子问题", "最优")),
            new BankQuestion("ALGORITHM", "链表", "如何判断一个链表是否有环？请至少给出一种方法。",
                    "快慢指针法或哈希集合法均可，说明时间与空间复杂度。",
                    List.of("链表", "环", "快慢指针", "哈希", "集合", "遍历", "相遇", "复杂度", "节点")),
            new BankQuestion("ALGORITHM", "算法思想", "请解释贪心算法与动态规划的区别，并各举一个例子。",
                    "说明局部最优与全局最优的取舍及适用条件。",
                    List.of("贪心", "动态规划", "局部最优", "全局最优", "最优子结构", "背包", "活动选择", "例子", "决策")),
            new BankQuestion("ALGORITHM", "复杂度分析", "什么是时间复杂度和空间复杂度？如何分析一个算法？",
                    "说明大 O 表示法、循环与递归的分析方法。",
                    List.of("时间复杂度", "空间复杂度", "大O", "循环", "递归", "增长趋势", "常数", "对数", "规模")),
            new BankQuestion("ALGORITHM", "图论", "请描述 BFS 和 DFS 的区别及各自的适用场景。",
                    "结合队列、栈、遍历顺序与最短路径说明。",
                    List.of("BFS", "DFS", "广度", "深度", "队列", "栈", "遍历", "图", "最短路径"))
    );

    private static final List<BankQuestion> PROJECT = List.of(
            new BankQuestion("PROJECT", "项目介绍", "请介绍一个你主导或深度参与的项目，包括背景、目标和你的职责。",
                    "建议用一分钟讲清楚业务背景、技术栈与个人贡献。",
                    List.of("项目", "背景", "目标", "职责", "团队", "技术栈", "业务", "规模", "负责")),
            new BankQuestion("PROJECT", "问题解决", "在项目开发中遇到过哪些技术难点？你是如何定位和解决的？",
                    "按现象、排查过程、根因、方案、结果组织答案。",
                    List.of("难点", "问题", "定位", "排查", "方案", "日志", "调试", "解决", "复盘")),
            new BankQuestion("PROJECT", "团队协作", "请描述一次你与团队意见不一致的经历，你是如何处理的？",
                    "体现沟通、换位思考与以结果为导向的决策。",
                    List.of("团队", "沟通", "分歧", "意见", "协商", "方案", "协作", "结果", "理解")),
            new BankQuestion("PROJECT", "工程质量", "项目如何保证代码质量？你有哪些具体实践？",
                    "可谈代码评审、单元测试、规范与持续集成。",
                    List.of("代码评审", "测试", "规范", "单元测试", "重构", "质量", "持续集成", "静态检查", "文档")),
            new BankQuestion("PROJECT", "复盘反思", "如果让你重新做这个项目，你会做哪些改进？",
                    "从架构、技术选型、性能与协作效率角度反思。",
                    List.of("改进", "反思", "复盘", "优化", "架构", "技术选型", "性能", "扩展", "不足")),
            new BankQuestion("PROJECT", "项目管理", "请举例说明你如何在项目中进行需求拆解和排期。",
                    "说明任务拆分、优先级、里程碑与风险预案。",
                    List.of("需求", "拆解", "排期", "任务", "里程碑", "优先级", "评审", "进度", "交付")),
            new BankQuestion("PROJECT", "性能优化", "项目中如何做性能优化？请结合具体指标说明。",
                    "给出响应时间、QPS 等可量化指标与优化前后对比。",
                    List.of("性能", "优化", "指标", "响应时间", "QPS", "监控", "瓶颈", "缓存", "压测")),
            new BankQuestion("PROJECT", "价值呈现", "请谈谈你做过的最有成就感的一个功能，以及它带来的价值。",
                    "用数据说明用户价值或业务结果。",
                    List.of("成就感", "功能", "价值", "用户", "业务", "数据", "效果", "交付", "影响"))
    );

    private static final List<BankQuestion> HR = List.of(
            new BankQuestion("HR", "自我介绍", "请做一下自我介绍，并说明你为什么选择这个岗位？",
                    "控制在两分钟，突出与岗位匹配的经历和能力。",
                    List.of("自我介绍", "岗位", "动机", "经历", "优势", "兴趣", "匹配", "能力", "规划")),
            new BankQuestion("HR", "自我认知", "你最大的优点和缺点分别是什么？",
                    "缺点要真实且说明正在如何改进。",
                    List.of("优点", "缺点", "优势", "不足", "改进", "学习", "沟通", "反思", "成长")),
            new BankQuestion("HR", "抗压能力", "请描述一次你遇到的失败经历，以及你从中学到了什么。",
                    "使用 STAR 法则，重点落在复盘与成长。",
                    List.of("失败", "挫折", "反思", "总结", "成长", "复盘", "教训", "改进", "经历")),
            new BankQuestion("HR", "离职原因", "你为什么从上家公司离职？",
                    "保持客观，聚焦发展空间与岗位匹配。",
                    List.of("离职", "原因", "发展", "机会", "规划", "平台", "挑战", "团队", "选择")),
            new BankQuestion("HR", "职业规划", "你的职业规划是什么？未来 3-5 年想达到什么目标？",
                    "结合行业、岗位能力成长给出清晰路径。",
                    List.of("职业规划", "目标", "三年", "五年", "成长", "方向", "定位", "学习", "发展")),
            new BankQuestion("HR", "压力管理", "请举例说明你如何在压力下按时完成工作。",
                    "说明任务优先级、沟通协作与最终结果。",
                    List.of("压力", "期限", "紧急", "优先级", "安排", "沟通", "结果", "按时", "交付")),
            new BankQuestion("HR", "薪资期望", "你期望的薪资是多少？如何看待加班？",
                    "给出合理区间，表达效率与责任并重的态度。",
                    List.of("薪资", "期望", "加班", "抗压", "效率", "付出", "回报", "合理", "沟通")),
            new BankQuestion("HR", "岗位匹配", "你认为自己最大的职业优势是什么？为什么我们应该录用你？",
                    "用经历与数据证明能快速为团队创造价值。",
                    List.of("优势", "录用", "能力", "经验", "匹配", "贡献", "价值", "团队", "独特")),
            new BankQuestion("HR", "学习能力", "请描述一次你快速学习新技术并落地的经历。",
                    "说明学习方法、实践过程与产出结果。",
                    List.of("学习", "新技术", "快速", "自学", "文档", "实践", "项目", "掌握", "应用")),
            new BankQuestion("HR", "反向提问", "你有什么问题想问我们吗？",
                    "可围绕团队协作、业务发展方向与岗位成长提问。",
                    List.of("问题", "团队", "业务", "发展", "岗位", "技术", "文化", "培养", "了解"))
    );

    private static final Map<String, List<String>> KEYWORDS_BY_QUESTION = buildKeywordIndex();

    private InterviewQuestionBank() {
    }

    /**
     * 推断面试方向：优先使用传入方向，其次根据职位关键词判断。
     */
    public static String normalizeDirection(String direction, String jobTitle) {
        String raw = direction == null ? "" : direction.trim();
        if (!raw.isEmpty()) {
            String lower = raw.toLowerCase(Locale.ROOT);
            if (lower.contains("hr") || raw.contains("人事") || raw.contains("招聘") || raw.contains("行为")) {
                return DIRECTION_HR;
            }
            if (raw.contains("项目") || lower.contains("product")) {
                return DIRECTION_PROJECT;
            }
            if (raw.contains("技术") || raw.contains("算法") || raw.contains("前端") || raw.contains("后端")) {
                return DIRECTION_TECH;
            }
            return raw;
        }
        String title = (jobTitle == null ? "" : jobTitle).toLowerCase(Locale.ROOT);
        if (title.contains("hr") || title.contains("人事") || title.contains("招聘")) {
            return DIRECTION_HR;
        }
        if (title.contains("项目") || title.contains("产品")) {
            return DIRECTION_PROJECT;
        }
        return DIRECTION_TECH;
    }

    /**
     * 按方向与职位关键词抽取 5-8 道题，使用时间与职位共同扰动选题以覆盖不同题目。
     */
    public static List<BankQuestion> pick(String direction, String jobTitle, int count) {
        String dir = normalizeDirection(direction, jobTitle);
        List<List<BankQuestion>> pools = poolsFor(dir, jobTitle);
        Random random = new Random(Objects.hash(jobTitle == null ? "" : jobTitle, dir, System.nanoTime()));
        List<List<BankQuestion>> shuffled = new ArrayList<>();
        for (List<BankQuestion> pool : pools) {
            List<BankQuestion> copy = new ArrayList<>(pool);
            Collections.shuffle(copy, random);
            shuffled.add(copy);
        }
        List<BankQuestion> result = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            List<BankQuestion> pool = shuffled.get(i % shuffled.size());
            result.add(pool.get((i / shuffled.size()) % pool.size()));
        }
        return result;
    }

    /** 评分时按题面取回关键词，未在题库中的题目使用通用关键词。 */
    public static List<String> keywordsOf(String question) {
        List<String> keywords = KEYWORDS_BY_QUESTION.get(question);
        return keywords == null ? List.of("背景", "思路", "方法", "结果", "收获", "分析") : keywords;
    }

    private static List<List<BankQuestion>> poolsFor(String direction, String jobTitle) {
        if (DIRECTION_HR.equals(direction)) {
            return List.of(HR);
        }
        if (DIRECTION_PROJECT.equals(direction)) {
            return List.of(PROJECT, techPoolFor(jobTitle));
        }
        return techPoolForOrdered(jobTitle);
    }

    private static List<BankQuestion> techPoolFor(String jobTitle) {
        return techPoolForOrdered(jobTitle).get(0);
    }

    /** 根据职位关键词调整技术题库优先级，未命中时按 Java、数据库、算法、前端排列。 */
    private static List<List<BankQuestion>> techPoolForOrdered(String jobTitle) {
        String title = (jobTitle == null ? "" : jobTitle).toLowerCase(Locale.ROOT);
        List<List<BankQuestion>> pools = new ArrayList<>();
        if (title.contains("前端") || title.contains("web") || title.contains("vue") || title.contains("react")) {
            pools.add(FRONTEND);
        }
        if (title.contains("算法") || title.contains("ai") || title.contains("机器学习") || title.contains("数据")) {
            pools.add(ALGORITHM);
        }
        if (title.contains("java") || title.contains("后端") || title.contains("后台") || title.contains("服务端")) {
            pools.add(JAVA);
        }
        pools.add(DATABASE);
        if (!pools.contains(JAVA)) pools.add(JAVA);
        if (!pools.contains(ALGORITHM)) pools.add(ALGORITHM);
        if (!pools.contains(FRONTEND)) pools.add(FRONTEND);
        return pools;
    }

    private static Map<String, List<String>> buildKeywordIndex() {
        Map<String, List<String>> index = new HashMap<>();
        for (List<BankQuestion> pool : List.of(JAVA, FRONTEND, DATABASE, ALGORITHM, PROJECT, HR)) {
            for (BankQuestion question : pool) {
                index.put(question.getQuestion(), question.getKeywords());
            }
        }
        return index;
    }
}
