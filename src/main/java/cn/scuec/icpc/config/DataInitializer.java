package cn.scuec.icpc.config;

import cn.scuec.icpc.entity.*;
import cn.scuec.icpc.repository.UserAccountRepository;
import cn.scuec.icpc.security.PasswordEncoder;
import cn.scuec.icpc.security.Role;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 演示种子数据：首次启动（账号表为空）时写入。
 * 所有演示账号初始密码均为 123456。
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final EntityManager em;
    private final UserAccountRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepo.count() > 0) return;

        Department xs = dept("新生部", "XSB", "负责新生招募、观察会员培养与考核", "陈雨桐", 1);
        Department jspx = dept("竞赛培训部", "JSPX", "负责知识点教学、训练计划与模拟赛", "王浩然", 2);
        Department kfb = dept("开发部", "KFB", "负责协会系统开发与技术支持", "李思远", 3);
        Department bgs = dept("办公室", "BGS", "负责财务、资产、活动与档案", "刘子涵", 4);

        Member m1 = member("202201001", "张明远", "男", "2022", "计算机科学与技术", "计科2201",
                "LAB_MEMBER", jspx.getId(), "ACTIVE", "算法、图论、动态规划");
        Member m2 = member("202201002", "李思远", "男", "2022", "软件工程", "软工2202",
                "LAB_MEMBER", jspx.getId(), "ACTIVE", "数据结构、字符串");
        Member m3 = member("202202003", "王浩然", "男", "2022", "计算机科学与技术", "计科2202",
                "LAB_MEMBER", jspx.getId(), "ACTIVE", "数学、组合计数");
        Member m4 = member("202301004", "陈雨桐", "女", "2023", "软件工程", "软工2301",
                "MEMBER", kfb.getId(), "ACTIVE", "Java、Spring Boot");
        Member m5 = member("202301005", "刘子涵", "女", "2023", "信息管理与信息系统", "信管2301",
                "MEMBER", bgs.getId(), "ACTIVE", "Excel、财务");
        Member m6 = member("202301006", "赵嘉禾", "男", "2023", "计算机科学与技术", "计科2301",
                "MEMBER", xs.getId(), "ACTIVE", "搜索、模拟");
        Member m7 = member("202401007", "孙悦", "女", "2024", "软件工程", "软工2401",
                "OBSERVER", xs.getId(), "ACTIVE", "枚举、贪心");
        Member m8 = member("202401008", "周子墨", "男", "2024", "计算机科学与技术", "计科2401",
                "OBSERVER", xs.getId(), "ACTIVE", "排序、前缀和");
        Member m9 = member("202302009", "吴桐", "男", "2023", "网络工程", "网工2301",
                "MEMBER", jspx.getId(), "ACTIVE", "线段树、树状数组");
        Member m10 = member("202302010", "郑凯", "男", "2023", "软件工程", "软工2302",
                "MEMBER", kfb.getId(), "ACTIVE", "Vue、前端工程化");
        Member m11 = member("202303011", "何静", "女", "2023", "会计学", "会计2301",
                "MEMBER", bgs.getId(), "ACTIVE", "活动策划、档案");
        Member m12 = member("202401012", "林晓", "女", "2024", "计算机科学与技术", "计科2402",
                "OBSERVER", xs.getId(), "ACTIVE", "递归、DFS");

        account("admin", "系统管理员", Role.ADMIN, m4.getId(), "13800000001");
        account("president", "张明远", Role.PRESIDENT, m1.getId(), "13800000002");
        account("vice_president", "李思远", Role.VICE_PRESIDENT, m2.getId(), "13800000003");
        account("minister", "王浩然", Role.MINISTER, m3.getId(), "13800000004");
        account("deputy_minister", "吴桐", Role.DEPUTY_MINISTER, m9.getId(), "13800000005");
        account("staff", "郑凯", Role.STAFF, m10.getId(), "13800000006");
        account("lab01", "张明远", Role.LAB_MEMBER, m1.getId(), "13800000002");
        account("member01", "何静", Role.MEMBER, m11.getId(), "13800000007");
        account("observer01", "孙悦", Role.OBSERVER, m7.getId(), "13800000008");
        account("advisor", "周老师", Role.ADVISOR, null, "13800000009");
        account("member02", "刘子涵", Role.MEMBER, m5.getId(), "13800000010");
        account("member03", "赵嘉禾", Role.MEMBER, m6.getId(), "13800000011");

        KnowledgePoint basic = kp("基础算法", null, 1, "ENTRY", "入门必学的算法基础", 1);
        KnowledgePoint sort = kp("排序与查找", basic.getId(), 2, "ENTRY", "排序、二分查找", 1);
        KnowledgePoint greedy = kp("贪心与枚举", basic.getId(), 2, "ENTRY", "枚举、贪心、模拟", 2);
        KnowledgePoint ds = kp("数据结构", null, 1, "ADVANCED", "常用数据结构与维护技巧", 2);
        KnowledgePoint dsu = kp("并查集", ds.getId(), 2, "ADVANCED", "路径压缩、按秩合并", 1);
        KnowledgePoint seg = kp("线段树与树状数组", ds.getId(), 2, "COMPETITION", "区间维护、懒标记", 2);
        KnowledgePoint graph = kp("图论", null, 1, "COMPETITION", "图上的经典问题", 3);
        KnowledgePoint spfa = kp("最短路", graph.getId(), 2, "COMPETITION", "Dijkstra、SPFA、Floyd", 1);
        KnowledgePoint mst = kp("最小生成树", graph.getId(), 2, "ADVANCED", "Kruskal、Prim", 2);
        KnowledgePoint dp = kp("动态规划", null, 1, "COMPETITION", "状态设计与优化", 4);
        KnowledgePoint knap = kp("背包问题", dp.getId(), 2, "ADVANCED", "01 背包、完全背包、多重背包", 1);
        KnowledgePoint interval = kp("区间与树形 DP", dp.getId(), 2, "COMPETITION", "区间合并、树上转移", 2);
        KnowledgePoint math = kp("数学", null, 1, "COMPETITION", "数论、组合、概率", 5);
        KnowledgePoint number = kp("数论基础", math.getId(), 2, "ADVANCED", "GCD、同余、逆元", 1);
        KnowledgePoint string = kp("字符串", null, 1, "ADVANCED", "哈希、KMP、Trie", 6);

        Problem p1 = problem("两数之和", "LOCAL", "入门题：哈希表入门", sort.getId(), "ENTRY", "哈希,数组", "给定数组与目标值，判断是否存在两数之和等于目标值。");
        Problem p2 = problem("区间求和", "LOCAL", "前缀和模板", sort.getId(), "ENTRY", "前缀和", "多次查询区间和，要求 O(1) 回答。");
        Problem p3 = problem("合并果子", "LUOGU", "P1090 贪心与优先队列", greedy.getId(), "ENTRY", "贪心,优先队列", "每次合并两堆，代价为两堆之和，求最小总代价。");
        Problem p4 = problem("亲戚", "LUOGU", "P1551 并查集模板", dsu.getId(), "ENTRY", "并查集", "判断两人是否属于同一集合。");
        Problem p5 = problem("区间加法与区间最值", "LOCAL", "线段树懒标记", seg.getId(), "ASIA_BRONZE", "线段树,懒标记", "支持区间加与区间最大值查询。");
        Problem p6 = problem("单源最短路", "LUOGU", "P4779 堆优化 Dijkstra", spfa.getId(), "ASIA_SILVER", "最短路,Dijkstra", "求源点到所有点的最短距离。");
        Problem p7 = problem("货车运输", "LUOGU", "P1967 最大生成树 + LCA", mst.getId(), "ASIA_SILVER", "生成树,LCA", "求两点间路径最小边权的最大值。");
        Problem p8 = problem("01 背包", "LOCAL", "背包 DP 入门", knap.getId(), "ADVANCED", "动态规划,背包", "每个物品只能选一次，求最大价值。");
        Problem p9 = problem("石子合并", "LUOGU", "P1880 区间 DP", interval.getId(), "ASIA_SILVER", "区间DP", "环形石子合并，求最小与最大得分。");
        Problem p10 = problem("扩展欧几里得", "LOCAL", "同余方程基础", number.getId(), "ADVANCED", "数论,exgcd", "求解 ax ≡ 1 (mod b) 的最小正整数解。");
        Problem p11 = problem("字符串哈希", "LOCAL", "哈希判断回文", string.getId(), "ADVANCED", "字符串哈希", "多次询问子串是否回文。");
        Problem p12 = problem("网络预选赛签到题", "CODEFORCES", "CF 风格签到题", greedy.getId(), "ENTRY", "模拟", "按题意模拟比赛排名规则。");

        TrainingPlan plan = new TrainingPlan();
        plan.setTitle("2026-2027 学年第一学期基础训练计划");
        plan.setTerm("2026-2027-1");
        plan.setPhase("BASIC");
        plan.setStartDate(LocalDate.of(2026, 9, 14));
        plan.setEndDate(LocalDate.of(2027, 1, 10));
        plan.setWeeklyFrequency(3);
        plan.setDailyHours(3);
        plan.setModules("基础算法,数据结构,动态规划,图论");
        plan.setGoal("完成 120 道入门至进阶题，具备参加网络预选赛的能力");
        plan.setStatus("PUBLISHED");
        plan.setDepartmentId(jspx.getId());
        save(plan);

        TrainingTask t1 = task(plan.getId(), "第一周：排序、二分与前缀和", "WEEKLY", LocalDateTime.now().plusDays(3),
                "完成题单 1-8 题，提交题解至题库");
        TrainingTask t2 = task(plan.getId(), "第二周：贪心与模拟", "WEEKLY", LocalDateTime.now().plusDays(10),
                "完成题单 9-16 题，参加周六模拟赛");
        TrainingTask t3 = task(plan.getId(), "国庆专项：动态规划入门", "DAILY", LocalDateTime.now().minusDays(2),
                "完成 01 背包与完全背包共 6 题");
        for (int i = 0; i < 8; i++) {
            Member m = List.of(m1, m2, m3, m4, m6, m9, m10, m11).get(i);
            TrainingCheckin c = new TrainingCheckin();
            c.setTaskId(t1.getId());
            c.setMemberId(m.getId());
            c.setMemberName(m.getName());
            c.setStatus("DONE");
            c.setCompletedAt(LocalDateTime.now().minusDays(1).plusHours(i));
            c.setDurationMinutes(100 + i * 10);
            c.setProblemsSolved(3 + i % 4);
            c.setNote("按时完成");
            save(c);
        }

        for (int day = 1; day <= 10; day++) {
            LocalDate d = LocalDate.now().minusDays(day);
            for (Member m : List.of(m1, m2, m3, m9)) {
                Attendance a = new Attendance();
                a.setMemberId(m.getId());
                a.setMemberName(m.getName());
                a.setEventType("TRAINING");
                a.setEventId(t1.getId());
                a.setEventName("周常训练");
                a.setAttendDate(d);
                a.setStatus(day == 4 ? "ABSENT" : "PRESENT");
                a.setNote(day == 4 ? "未请假缺勤" : "正常出勤");
                save(a);
            }
        }

        finance("INCOME", "会费收入", new BigDecimal("3000.00"), LocalDate.now().minusDays(80),
                "2026 级会员", "2026 年秋季会费", "APPROVED", true, true, true, "2026-2027-1");
        finance("INCOME", "学院拨款", new BigDecimal("5000.00"), LocalDate.now().minusDays(60),
                "计算机学院", "实验室建设专项拨款", "APPROVED", true, true, true, "2026-2027-1");
        finance("EXPENSE", "比赛报名费", new BigDecimal("1200.00"), LocalDate.now().minusDays(20),
                "ICPC 组委会", "网络预选赛报名费", "PENDING", true, false, false, "2026-2027-1");
        finance("EXPENSE", "资料打印", new BigDecimal("320.00"), LocalDate.now().minusDays(30),
                "校内打印店", "训练题单与讲义打印", "APPROVED", true, true, true, "2026-2027-1");
        finance("EXPENSE", "活动物资", new BigDecimal("680.00"), LocalDate.now().minusDays(14),
                "校园超市", "新生赛宣讲会物资", "APPROVED", true, true, true, "2026-2027-1");
        finance("EXPENSE", "集训餐饮", new BigDecimal("2400.00"), LocalDate.now().minusDays(3),
                "食堂", "寒假集训工作餐", "PENDING", true, false, false, "2026-2027-1");

        asset("服务器", "电子设备", "竞赛培训部", "实验室 A301", 1, new BigDecimal("12000.00"));
        asset("台式机", "电子设备", "竞赛培训部", "实验室 A301", 10, new BigDecimal("56000.00"));
        asset("投影仪", "电子设备", "办公室", "会议室", 1, new BigDecimal("3800.00"));
        asset("竞赛用书", "图书资料", "办公室", "资料柜", 45, new BigDecimal("2600.00"));
        asset("打印机", "办公设备", "办公室", "办公室", 2, new BigDecimal("2400.00"));

        Activity act1 = activity("2026 级新生程序设计宣讲会", "LECTURE", "APPROVED",
                LocalDateTime.now().plusDays(2).withHour(19).withMinute(0),
                LocalDateTime.now().plusDays(2).withHour(21).withMinute(0), "学术交流中心 301");
        Activity act2 = activity("秋季程序设计大赛", "CONTEST", "PENDING",
                LocalDateTime.now().plusDays(12).withHour(9).withMinute(0),
                LocalDateTime.now().plusDays(12).withHour(17).withMinute(0), "计算机学院机房");
        Activity act3 = activity("寒假集训动员会", "MEETING", "DRAFT",
                LocalDateTime.now().plusDays(25).withHour(14).withMinute(0),
                LocalDateTime.now().plusDays(25).withHour(16).withMinute(0), "实验室 A301");

        Contest c1 = contest("2026 ICPC 网络预选赛（第一场）", "XCPC", "NETWORK",
                LocalDate.of(2026, 9, 20), LocalDate.of(2026, 9, 10), 5);
        Contest c2 = contest("2026 CCPC 网络预选赛", "XCPC", "NETWORK",
                LocalDate.of(2026, 10, 11), LocalDate.of(2026, 9, 30), 5);
        Contest c3 = contest("2026 ICPC 网络预选赛（第二场）", "XCPC", "NETWORK",
                LocalDate.of(2026, 10, 25), LocalDate.of(2026, 10, 15), 5);
        Contest c4 = contest("第十届蓝桥杯校内选拔赛", "NON_XCPC", "SCHOOL",
                LocalDate.now().plusDays(20), LocalDate.now().plusDays(12), 30);
        c4.setCategory("NON_XCPC");
        c4.setLevel("SCHOOL");
        em.merge(c4);

        Team teamA = team("拓扑排序队", m1, m2, m3, "ICPC 武汉站", 8.7);
        Team teamB = team("线段树三人组", m4, m5, m9, "ICPC 武汉站", 8.1);
        Team teamC = team("贪心必胜队", m6, m10, m11, "CCPC 郑州站", 7.6);
        Team teamD = team("新生冲锋队", m7, m8, m12, "新生赛", 6.5);

        for (int i = 0; i < 3; i++) {
            SimulationMatch s = new SimulationMatch();
            s.setContestName("周末模拟赛第 " + (i + 1) + " 场");
            s.setMatchDate(LocalDate.now().minusWeeks(3 - i));
            s.setTeamId(teamA.getId());
            s.setTeamName(teamA.getName());
            s.setRankNo(3 + i);
            s.setSolvedCount(4 + i);
            s.setPenalties(120 + i * 30);
            s.setAnalysis("罚时偏高，需加强签到题速度");
            save(s);
        }

        result(c1, teamA, m1, 12, "银奖", 7);
        result(c1, teamB, m4, 38, "铜奖", 5);
        result(c2, teamA, m1, 9, "金奖", 8);
        result(c2, teamC, m6, 55, "优胜奖", 4);
        result(c3, teamA, m1, 15, "银奖", 6);

        XcpcRanking r1 = ranking("2026-2027", teamA, 12, 15, 9);
        XcpcRanking r2 = ranking("2026-2027", teamB, 38, null, 30);
        XcpcRanking r3 = ranking("2026-2027", teamC, null, 55, 48);
        ranking("2026-2027", teamD, 80, 90, 72);

        Election election = new Election();
        election.setTitle("2026 年 ICPC 协会换届选举");
        election.setType("ELECTION");
        election.setStartDate(LocalDate.now().minusDays(30));
        election.setEndDate(LocalDate.now().minusDays(23));
        election.setStatus("FINISHED");
        election.setTotalVoters(12);
        election.setActualVoters(11);
        election.setDescription("选举会长、副会长与竞赛培训部部长，任期一年");
        election.setResultNote("张明远当选会长，李思远当选副会长，王浩然当选竞赛培训部部长");
        save(election);
        candidate(election.getId(), m1, "会长", 9);
        candidate(election.getId(), m2, "副会长", 8);
        candidate(election.getId(), m3, "竞赛培训部部长", 7);

        TrainingCamp camp = new TrainingCamp();
        camp.setName("2027 年寒假集训");
        camp.setType("WINTER");
        camp.setYear(2027);
        camp.setStartDate(LocalDate.of(2027, 1, 12));
        camp.setEndDate(LocalDate.of(2027, 2, 8));
        camp.setLocation("实验室 A301");
        camp.setSchedule("周一至周六训练，周日休息；每天 9:00-12:00 专题，14:00-18:00 模拟赛");
        camp.setStatus("PUBLISHED");
        camp.setMemberCount(6);
        save(camp);
        for (Member m : List.of(m1, m2, m3, m9, m4, m6)) {
            CampMember cm = new CampMember();
            cm.setCampId(camp.getId());
            cm.setMemberId(m.getId());
            cm.setMemberName(m.getName());
            cm.setTeamId(teamA.getId());
            cm.setTeamName(teamA.getName());
            cm.setAttendanceRate(new BigDecimal("0.92"));
            cm.setTaskCompletion(new BigDecimal("0.85"));
            cm.setNote("寒假留校集训");
            save(cm);
        }

        reward(m1, "REWARD", "竞赛", "校级一等奖", "ICPC 网络预选赛表现优异");
        reward(m4, "REWARD", "工作", "优秀干事", "协会系统开发贡献突出");
        reward(m7, "PUNISHMENT", "纪律", "通报批评", "连续两次训练未请假缺勤");

        policy("中南民族大学 ICPC 协会章程", "RULE", "2.1", "ACTIVE",
                "第一章 总则……第二章 会员……第三章 组织架构……第四章 财务与资产……", "更新换届选举条款");
        policy("ICPC 协会财务管理制度", "FINANCE", "1.2", "ACTIVE",
                "单笔支出超过 500 元须会长与指导老师双审批；学期末生成财务报表并公示不少于 3 个工作日。", "新增公示要求");

        application("黄子轩", "202601101", "男", "2026", "计算机科学与技术", "13600000001");
        application("徐若曦", "202601102", "女", "2026", "软件工程", "13600000002");
        application("马晨曦", "202601103", "男", "2026", "人工智能", "13600000003");

        position(m1, "会长", null, 1);
        position(m2, "副会长", null, 1);
        position(m3, "部长", jspx.getId(), 1);
        position(m9, "副部长", jspx.getId(), 1);
        position(m4, "部长", kfb.getId(), 1);
        position(m5, "部长", bgs.getId(), 1);
        position(m6, "部长", xs.getId(), 1);

        dict("FINANCE_CATEGORY", "会费收入", "MEMBERSHIP_FEE", 1);
        dict("FINANCE_CATEGORY", "学院拨款", "SCHOOL_FUND", 2);
        dict("FINANCE_CATEGORY", "比赛报名费", "CONTEST_FEE", 3);
        dict("FINANCE_CATEGORY", "资料打印", "PRINT", 4);
        dict("FINANCE_CATEGORY", "活动物资", "ACTIVITY", 5);
        dict("FINANCE_CATEGORY", "集训餐饮", "CAMP_MEAL", 6);
        dict("ACTIVITY_TYPE", "讲座", "LECTURE", 1);
        dict("ACTIVITY_TYPE", "比赛", "CONTEST", 2);
        dict("ACTIVITY_TYPE", "会议", "MEETING", 3);
        dict("ACTIVITY_TYPE", "团建", "TEAM_BUILDING", 4);
        dict("PROBLEM_DIFFICULTY", "入门", "ENTRY", 1);
        dict("PROBLEM_DIFFICULTY", "提高", "ADVANCED", 2);
        dict("PROBLEM_DIFFICULTY", "进阶", "ADVANCED_PLUS", 3);
        dict("PROBLEM_DIFFICULTY", "亚洲区域赛铜", "ASIA_BRONZE", 4);
        dict("PROBLEM_DIFFICULTY", "亚洲区域赛银", "ASIA_SILVER", 5);
        dict("PROBLEM_DIFFICULTY", "亚洲区域赛金", "ASIA_GOLD", 6);
        dict("MEMBER_TYPE", "竞赛实验室成员", "LAB_MEMBER", 1);
        dict("MEMBER_TYPE", "正式会员", "MEMBER", 2);
        dict("MEMBER_TYPE", "观察会员", "OBSERVER", 3);

        config("system.name", "中南民族大学 ICPC 协会实验室管理系统", "BASIC", "系统名称");
        config("finance.doubleApprovalThreshold", "500", "FINANCE", "单笔支出双审批金额阈值（元）");
        config("attendance.warningThreshold", "3", "TRAINING", "缺勤预警次数");
        config("training.observerMinSessions", "8", "TRAINING", "观察会员第一学期最少训练次数");
        config("training.observerMinMinutes", "90", "TRAINING", "观察会员单次训练最少时长（分钟）");

        announcement("2026-2027 学年第一学期训练计划发布", "NOTICE", true,
                "本学期基础训练计划已发布，请全体会员登录系统查看周任务并按时打卡。", 8);
        announcement("关于 2026 年 ICPC 网络预选赛报名的通知", "CONTEST", true,
                "三场网络预选赛报名通道已开启，请各队伍在截止日期前完成报名。", 6);
        announcement("协会财务报销流程说明", "FINANCE", false,
                "单笔支出超过 500 元须会长与指导老师双审批，报销材料请上传系统。", 5);
        announcement("实验室开放时间调整", "SYSTEM", false,
                "自本周起实验室开放时间调整为 8:30-22:30，请遵守实验室管理规定。", 3);
        Announcement scheduled = new Announcement();
        scheduled.setTitle("寒假集训名单公示");
        scheduled.setContent("2027 年寒假集训名单将于近期公示，请关注系统通知。");
        scheduled.setCategory("CAMP");
        scheduled.setScope("ALL");
        scheduled.setStatus("SCHEDULED");
        scheduled.setPublishAt(LocalDateTime.now().plusDays(5));
        scheduled.setPublisher("张明远");
        save(scheduled);

        String[][] regs = {{"2026-2027-1", "600", "DONE"}, {"2026-2027-1", "480", "DONE"},
                {"2026-2027-1", "720", "DONE"}, {"2026-2027-1", "300", "DONE"}};
        Member[] regMembers = {m1, m2, m3, m4};
        for (int i = 0; i < regMembers.length; i++) {
            SemesterRegistration sr = new SemesterRegistration();
            sr.setMemberId(regMembers[i].getId());
            sr.setMemberName(regMembers[i].getName());
            sr.setSemester("2026-2027-1");
            sr.setRegistered(true);
            sr.setRegisteredAt(LocalDateTime.now().minusDays(60));
            sr.setTrainingCompletionRate(new BigDecimal(regs[i][1]).divide(new BigDecimal("800"), 2, java.math.RoundingMode.HALF_UP));
            sr.setAttendanceRate(new BigDecimal(regs[i][2].equals("DONE") ? "0.90" : "0.55"));
            sr.setCompletedTasks(12 + i);
            sr.setTotalTasks(16);
            sr.setAssessmentStatus("QUALIFIED");
            sr.setAssessedAt(LocalDateTime.now().minusDays(2));
            sr.setComment("训练与出勤达标");
            save(sr);
        }
        em.flush();
    }

    private <T> T save(T e) {
        em.persist(e);
        return e;
    }

    private Department dept(String name, String code, String description, String leader, int sort) {
        Department d = new Department();
        d.setName(name);
        d.setCode(code);
        d.setType("FUNCTIONAL");
        d.setDescription(description);
        d.setLeaderName(leader);
        d.setSortOrder(sort);
        return save(d);
    }

    private Member member(String no, String name, String gender, String grade, String major, String className,
                          String type, Long deptId, String status, String skills) {
        Member m = new Member();
        m.setStudentNo(no);
        m.setName(name);
        m.setGender(gender);
        m.setGrade(grade);
        m.setMajor(major);
        m.setClassName(className);
        m.setMemberType(type);
        m.setDepartmentId(deptId);
        m.setStatus(status);
        m.setSkills(skills);
        m.setPhone("139" + no.substring(no.length() - 8));
        m.setEmail(no + "@stu.scuec.edu.cn");
        m.setJoinDate(LocalDate.of(2026, 9, 1));
        m.setAssessmentStatus("QUALIFIED");
        m.setCompetitionExperience(type.equals("LAB_MEMBER") ? "ICPC 网络预选赛、CCPC 网络预选赛" : "校级程序设计竞赛");
        return save(m);
    }

    private void account(String username, String realName, Role role, Long memberId, String phone) {
        UserAccount u = new UserAccount();
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode("123456"));
        u.setRealName(realName);
        u.setRole(role);
        u.setMemberId(memberId);
        u.setPhone(phone);
        u.setStatus("ACTIVE");
        save(u);
    }

    private KnowledgePoint kp(String name, Long parentId, int level, String difficulty, String desc, int sort) {
        KnowledgePoint k = new KnowledgePoint();
        k.setName(name);
        k.setParentId(parentId);
        k.setLevel(level);
        k.setDifficulty(difficulty);
        k.setDescription(desc);
        k.setSortOrder(sort);
        return save(k);
    }

    private Problem problem(String title, String source, String brief, Long kpId, String difficulty, String tags, String content) {
        Problem p = new Problem();
        p.setTitle(title);
        p.setSource(source);
        p.setContentBrief(brief);
        p.setKnowledgePointId(kpId);
        p.setDifficulty(difficulty);
        p.setTags(tags);
        p.setLink(source.equals("LOCAL") ? null : "https://www.luogu.com.cn/problem/list");
        p.setPassCount(30 + title.length());
        p.setSubmitCount(80 + title.length() * 2);
        save(p);
        return p;
    }

    private TrainingTask task(Long planId, String title, String type, LocalDateTime deadline, String requirement) {
        TrainingTask t = new TrainingTask();
        t.setPlanId(planId);
        t.setTitle(title);
        t.setType(type);
        t.setDeadline(deadline);
        t.setRequirement(requirement);
        t.setStatus("OPEN");
        t.setPublishAt(LocalDateTime.now().minusDays(1));
        t.setAssigneeScope("ALL");
        return save(t);
    }

    private void finance(String type, String category, BigDecimal amount, LocalDate date, String party,
                         String desc, String status, boolean president, boolean advisor, boolean finance, String semester) {
        FinanceRecord f = new FinanceRecord();
        f.setType(type);
        f.setCategory(category);
        f.setAmount(amount);
        f.setOccurDate(date);
        f.setCounterparty(party);
        f.setDescription(desc);
        f.setApprovalStatus(status);
        f.setPresidentApproved(president);
        f.setAdvisorApproved(advisor);
        f.setFinanceApproved(finance);
        f.setRequiresDoubleApproval(amount.compareTo(new BigDecimal("500")) > 0);
        f.setApprover("刘子涵");
        f.setSemester(semester);
        if ("APPROVED".equals(status)) f.setPublicUntil(LocalDate.now().plusDays(10));
        save(f);
    }

    private void asset(String name, String category, String keeper, String location, int qty, BigDecimal value) {
        Asset a = new Asset();
        a.setName(name);
        a.setCategory(category);
        a.setKeeper(keeper);
        a.setLocation(location);
        a.setQuantity(qty);
        a.setValue(value);
        a.setStatus("IN_USE");
        a.setPurchaseDate(LocalDate.now().minusMonths(10));
        save(a);
    }

    private Activity activity(String title, String type, String status, LocalDateTime start, LocalDateTime end, String location) {
        Activity a = new Activity();
        a.setTitle(title);
        a.setType(type);
        a.setStatus(status);
        a.setStartTime(start);
        a.setEndTime(end);
        a.setLocation(location);
        a.setOrganizer("ICPC 协会");
        a.setBudget(new BigDecimal("800.00"));
        a.setPlanContent("活动目标、流程安排、人员分工、宣传方案");
        a.setSafetyPlan("场地安全检查、应急预案、签到管理");
        if ("APPROVED".equals(status)) a.setApprovalNote("同意举办，注意安全与宣传");
        save(a);
        return a;
    }

    private Contest contest(String name, String category, String stage, LocalDate date, LocalDate deadline, int quota) {
        Contest c = new Contest();
        c.setName(name);
        c.setCategory(category);
        c.setStage(stage);
        c.setLevel("NATIONAL");
        c.setContestDate(date);
        c.setRegistrationDeadline(deadline);
        c.setLocation("线上");
        c.setQuota(quota);
        c.setOrganizer("ICPC 亚洲区组委会");
        c.setFee(new BigDecimal("200.00"));
        c.setStatus("FINISHED");
        c.setRegistrationCount(4);
        c.setRules("三人一队，5 小时，英文题面");
        c.setDescription("网络预选赛，按排名分配现场赛名额");
        return save(c);
    }

    private Team team(String name, Member a, Member b, Member c, String target, double avg) {
        Team t = new Team();
        t.setName(name);
        t.setCaptainId(a.getId());
        t.setCaptainName(a.getName());
        t.setTargetContest(target);
        t.setFormedDate(LocalDate.now().minusDays(40));
        t.setStatus("ACTIVE");
        t.setPublished(true);
        t.setMemberCount(3);
        t.setAvgScore(new BigDecimal(avg));
        save(t);
        for (Member m : List.of(a, b, c)) {
            TeamMember tm = new TeamMember();
            tm.setTeamId(t.getId());
            tm.setMemberId(m.getId());
            tm.setMemberName(m.getName());
            tm.setRoleInTeam(m.getId().equals(a.getId()) ? "CAPTAIN" : "MEMBER");
            tm.setJoinDate(t.getFormedDate());
            save(tm);
        }
        return t;
    }

    private void result(Contest contest, Team team, Member member, int rank, String award, int solved) {
        ContestResult r = new ContestResult();
        r.setContestId(contest.getId());
        r.setContestName(contest.getName());
        r.setTeamId(team.getId());
        r.setTeamName(team.getName());
        r.setMemberId(member.getId());
        r.setMemberName(member.getName());
        r.setRankNo(rank);
        r.setAward(award);
        r.setSolvedCount(solved);
        r.setIsTeam(true);
        r.setScore(new BigDecimal(rank));
        r.setNote("按队伍排名归档");
        save(r);
    }

    private XcpcRanking ranking(String season, Team team, Integer icpc1, Integer icpc2, Integer ccpc) {
        XcpcRanking r = new XcpcRanking();
        r.setSeason(season);
        r.setTeamId(team.getId());
        r.setTeamName(team.getName());
        r.setIcpcRank1(icpc1);
        r.setIcpcRank2(icpc2);
        r.setCcpcRank(ccpc);
        save(r);
        return r;
    }

    private void candidate(Long electionId, Member m, String position, int votes) {
        ElectionCandidate c = new ElectionCandidate();
        c.setElectionId(electionId);
        c.setMemberId(m.getId());
        c.setMemberName(m.getName());
        c.setPosition(position);
        c.setVotes(votes);
        c.setVoteRate(Math.round(votes * 100.0 / 11) / 100.0);
        c.setStatus("ELECTED");
        c.setStatement("致力于提升协会训练质量与竞赛成绩");
        save(c);
    }

    private void reward(Member m, String type, String category, String level, String reason) {
        RewardPunishment r = new RewardPunishment();
        r.setMemberId(m.getId());
        r.setMemberName(m.getName());
        r.setType(type);
        r.setCategory(category);
        r.setLevel(level);
        r.setTitle(level);
        r.setReason(reason);
        r.setDecisionDate(LocalDate.now().minusDays(10));
        r.setApprover("张明远");
        save(r);
    }

    private void policy(String title, String category, String version, String status, String content, String change) {
        PolicyDocument d = new PolicyDocument();
        d.setTitle(title);
        d.setCategory(category);
        d.setVersion(version);
        d.setStatus(status);
        d.setEffectiveDate(LocalDate.now().minusMonths(6));
        d.setContent(content);
        d.setChangeNote(change);
        save(d);
    }

    private void application(String name, String no, String gender, String grade, String major, String phone) {
        MembershipApplication a = new MembershipApplication();
        a.setApplicantName(name);
        a.setStudentNo(no);
        a.setGender(gender);
        a.setGrade(grade);
        a.setMajor(major);
        a.setPhone(phone);
        a.setEmail(no + "@stu.scuec.edu.cn");
        a.setDirection("COMPETITION");
        a.setExperience("参加过校级程序设计竞赛");
        a.setStatus("SUBMITTED");
        save(a);
    }

    private void position(Member m, String position, Long deptId, int term) {
        PositionAppointment p = new PositionAppointment();
        p.setMemberId(m.getId());
        p.setPosition(position);
        p.setDepartmentId(deptId);
        p.setStartDate(LocalDate.now().minusMonths(2));
        p.setTermNo(term);
        p.setApprovedBy("指导老师");
        save(p);
    }

    private void dict(String type, String label, String value, int sort) {
        DictItem d = new DictItem();
        d.setType(type);
        d.setLabel(label);
        d.setValue(value);
        d.setSortOrder(sort);
        d.setEnabled(true);
        save(d);
    }

    private void config(String key, String value, String category, String desc) {
        SystemConfig c = new SystemConfig();
        c.setConfigKey(key);
        c.setConfigValue(value);
        c.setCategory(category);
        c.setDescription(desc);
        save(c);
    }

    private void announcement(String title, String category, boolean pinned, String content, int readCount) {
        Announcement a = new Announcement();
        a.setTitle(title);
        a.setContent(content);
        a.setSummary(content);
        a.setCategory(category);
        a.setPinned(pinned);
        a.setScope("ALL");
        a.setStatus("PUBLISHED");
        a.setPublisher("张明远");
        a.setPublishAt(LocalDateTime.now().minusDays(readCount));
        a.setReadCount(readCount);
        save(a);
    }
}
