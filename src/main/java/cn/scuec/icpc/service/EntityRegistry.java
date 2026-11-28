package cn.scuec.icpc.service;

import cn.scuec.icpc.common.BaseEntity;
import cn.scuec.icpc.repository.BaseRepository;
import cn.scuec.icpc.security.Module;
import lombok.Getter;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class EntityRegistry {

    @Getter
    public static class Meta {
        private final String key;
        private final String label;
        private final Module module;
        private final Class<? extends BaseEntity> type;
        private final String[] searchFields;
        private final boolean readOnly;

        public Meta(String key, String label, Module module, Class<? extends BaseEntity> type,
                    String[] searchFields, boolean readOnly) {
            this.key = key;
            this.label = label;
            this.module = module;
            this.type = type;
            this.searchFields = searchFields;
            this.readOnly = readOnly;
        }
    }

    private final Map<String, Meta> metas = new LinkedHashMap<>();
    private final ApplicationContext context;

    public EntityRegistry(ApplicationContext context) {
        this.context = context;
        register("members", "会员档案", Module.MEMBER,
                cn.scuec.icpc.entity.Member.class, new String[]{"name", "studentNo", "major"}, false);
        register("departments", "部门", Module.ORG,
                cn.scuec.icpc.entity.Department.class, new String[]{"name", "code"}, false);
        register("applications", "入会申请", Module.MEMBER,
                cn.scuec.icpc.entity.MembershipApplication.class, new String[]{"applicantName", "studentNo"}, false);
        register("appointments", "职务任免", Module.ORG,
                cn.scuec.icpc.entity.PositionAppointment.class, new String[]{"position"}, false);
        register("elections", "换届选举", Module.ELECTION,
                cn.scuec.icpc.entity.Election.class, new String[]{"title"}, false);
        register("election-candidates", "选举候选人", Module.ELECTION,
                cn.scuec.icpc.entity.ElectionCandidate.class, new String[]{"memberName", "position"}, false);
        register("documents", "章程制度", Module.DOCUMENT,
                cn.scuec.icpc.entity.PolicyDocument.class, new String[]{"title", "version"}, false);
        register("rewards", "奖惩记录", Module.REWARD,
                cn.scuec.icpc.entity.RewardPunishment.class, new String[]{"title", "memberName"}, false);
        register("semester-registrations", "学期注册", Module.MEMBER,
                cn.scuec.icpc.entity.SemesterRegistration.class, new String[]{"memberName", "semester"}, false);
        register("attendances", "考勤记录", Module.TRAINING,
                cn.scuec.icpc.entity.Attendance.class, new String[]{"memberName", "eventName"}, false);
        register("activities", "活动管理", Module.ACTIVITY,
                cn.scuec.icpc.entity.Activity.class, new String[]{"title", "location"}, false);
        register("activity-signups", "活动报名", Module.ACTIVITY,
                cn.scuec.icpc.entity.ActivitySignup.class, new String[]{"memberName"}, false);
        register("finances", "财务收支", Module.FINANCE,
                cn.scuec.icpc.entity.FinanceRecord.class, new String[]{"description", "counterparty", "category"}, false);
        register("assets", "资产台账", Module.ASSET,
                cn.scuec.icpc.entity.Asset.class, new String[]{"name", "category", "keeper"}, false);
        register("knowledge-points", "知识点", Module.KNOWLEDGE,
                cn.scuec.icpc.entity.KnowledgePoint.class, new String[]{"name", "description"}, false);
        register("problems", "题目", Module.PROBLEM,
                cn.scuec.icpc.entity.Problem.class, new String[]{"title", "tags", "externalId"}, false);
        register("solutions", "题解", Module.PROBLEM,
                cn.scuec.icpc.entity.Solution.class, new String[]{"title", "authorName"}, false);
        register("problem-sets", "题单", Module.PROBLEM,
                cn.scuec.icpc.entity.ProblemSet.class, new String[]{"name", "description"}, false);
        register("problem-set-items", "题单题目", Module.PROBLEM,
                cn.scuec.icpc.entity.ProblemSetItem.class, new String[]{}, false);
        register("training-plans", "训练计划", Module.TRAINING,
                cn.scuec.icpc.entity.TrainingPlan.class, new String[]{"title", "term"}, false);
        register("training-tasks", "训练任务", Module.TRAINING,
                cn.scuec.icpc.entity.TrainingTask.class, new String[]{"title", "requirement"}, false);
        register("checkins", "训练打卡", Module.TRAINING,
                cn.scuec.icpc.entity.TrainingCheckin.class, new String[]{"memberName", "note"}, false);
        register("simulation-matches", "模拟赛", Module.TRAINING,
                cn.scuec.icpc.entity.SimulationMatch.class, new String[]{"contestName", "teamName"}, false);
        register("camps", "集训", Module.CAMP,
                cn.scuec.icpc.entity.TrainingCamp.class, new String[]{"name", "location"}, false);
        register("camp-members", "集训名单", Module.CAMP,
                cn.scuec.icpc.entity.CampMember.class, new String[]{"memberName", "teamName"}, false);
        register("camp-schedules", "集训日程", Module.CAMP,
                cn.scuec.icpc.entity.CampSchedule.class, new String[]{}, false);
        register("contests", "赛事", Module.CONTEST,
                cn.scuec.icpc.entity.Contest.class, new String[]{"name", "organizer", "location"}, false);
        register("contest-registrations", "赛事报名", Module.CONTEST,
                cn.scuec.icpc.entity.ContestRegistration.class, new String[]{"memberName", "contestName", "teamName"}, false);
        register("contest-results", "竞赛成绩", Module.CONTEST,
                cn.scuec.icpc.entity.ContestResult.class, new String[]{"memberName", "teamName", "contestName"}, false);
        register("xcpc-rankings", "XCPC 排名", Module.CONTEST,
                cn.scuec.icpc.entity.XcpcRanking.class, new String[]{"teamName", "season"}, false);
        register("teams", "队伍", Module.TEAM,
                cn.scuec.icpc.entity.Team.class, new String[]{"name", "captainName"}, false);
        register("team-members", "队伍成员", Module.TEAM,
                cn.scuec.icpc.entity.TeamMember.class, new String[]{"memberName"}, false);
        register("assessments", "能力评估", Module.TEAM,
                cn.scuec.icpc.entity.AbilityAssessment.class, new String[]{"memberName", "assessor"}, false);
        register("announcements", "通知公告", Module.NOTICE,
                cn.scuec.icpc.entity.Announcement.class, new String[]{"title", "summary"}, false);
        register("messages", "消息中心", Module.NOTICE,
                cn.scuec.icpc.entity.Notification.class, new String[]{"title", "content"}, false);
        register("dict-items", "数据字典", Module.SYSTEM,
                cn.scuec.icpc.entity.DictItem.class, new String[]{"type", "label", "value"}, false);
        register("configs", "系统参数", Module.SYSTEM,
                cn.scuec.icpc.entity.SystemConfig.class, new String[]{"configKey", "description"}, false);
        register("backups", "备份记录", Module.SYSTEM,
                cn.scuec.icpc.entity.BackupRecord.class, new String[]{"fileName"}, true);
        register("logs", "操作日志", Module.SYSTEM,
                cn.scuec.icpc.entity.OperationLog.class, new String[]{"operator", "target", "module"}, true);
    }

    private void register(String key, String label, Module module,
                          Class<? extends BaseEntity> type, String[] search, boolean readOnly) {
        metas.put(key, new Meta(key, label, module, type, search, readOnly));
    }

    public Meta get(String key) {
        Meta meta = metas.get(key);
        if (meta == null) throw new cn.scuec.icpc.common.BusinessException("未知的数据实体：" + key);
        return meta;
    }

    public Meta getByType(Class<?> type) {
        return metas.values().stream().filter(m -> m.getType().equals(type)).findFirst().orElse(null);
    }

    public List<Meta> all() { return List.copyOf(metas.values()); }

    public BaseRepository<BaseEntity> repository(Meta meta) {
        String beanName = Character.toLowerCase(meta.getType().getSimpleName().charAt(0))
                + meta.getType().getSimpleName().substring(1) + "Repository";
        return (BaseRepository<BaseEntity>) context.getBean(beanName, BaseRepository.class);
    }
}
