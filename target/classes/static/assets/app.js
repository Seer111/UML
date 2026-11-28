(function () {
  'use strict';

  // ------------------------------------------------------------------ utils
  const $ = (sel) => document.querySelector(sel);
  const esc = (v) => String(v == null ? '' : v).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

  const LABELS = {
    id: 'ID', name: '名称', title: '标题', code: '编码', studentNo: '学号', gender: '性别',
    grade: '年级', major: '专业', className: '班级', phone: '手机号', email: '邮箱',
    memberType: '会员类型', departmentId: '部门', assessmentStatus: '考核状态', status: '状态',
    joinDate: '入会日期', leaveDate: '退会日期', skills: '技能特长', competitionExperience: '竞赛经历',
    note: '备注', description: '描述', category: '分类', label: '标签', value: '值', type: '类型',
    amount: '金额', occurDate: '发生日期', counterparty: '对方单位', voucherUrl: '凭证链接',
    approvalStatus: '审批状态', presidentApproved: '会长审批', advisorApproved: '指导老师审批',
    financeApproved: '财务审批', approver: '审批人', publicUntil: '公示至', semester: '学期',
    content: '内容', scope: '发布范围', scopeValue: '范围值', pinned: '置顶', publishAt: '发布时间',
    publisher: '发布人', readCount: '阅读数', summary: '摘要', difficulty: '难度', tags: '标签',
    externalId: '外部题号', source: '来源', ojUrl: '题目链接', knowledgePointId: '知识点',
    solutionUrl: '题解链接', authorName: '作者', problemSetId: '题单', problemId: '题目',
    sortOrder: '排序', term: '学期', startDate: '开始日期', endDate: '结束日期', planId: '所属计划',
    assigneeScope: '适用对象', scopeId: '对象 ID', deadline: '截止时间', requirement: '要求',
    durationMinutes: '时长(分钟)', problemsSolved: '解题数', completedAt: '完成时间',
    leaveReason: '请假原因', memberId: '会员', memberName: '会员姓名', contestName: '比赛名称',
    teamName: '队伍名称', matchDate: '比赛日期', rankNo: '排名', solvedCount: '解题数',
    penalties: '罚时', analysis: '复盘分析', ruleNotes: '规则说明', location: '地点',
    startTime: '开始时间', endTime: '结束时间', organizer: '组织者', budget: '预算',
    planContent: '策划内容', safetyPlan: '安全预案', approvalNote: '审批意见',
    summaryDate: '总结日期', feedback: '反馈', signupCount: '报名人数', signedIn: '已签到',
    signupTime: '报名时间', targetContest: '目标赛事', captainId: '队长', captainName: '队长姓名',
    formedDate: '组队日期', published: '已公示', memberCount: '人数', avgScore: '平均能力',
    algorithm: '算法能力', dataStructure: '数据结构', coding: '代码能力', thinking: '思维速度',
    collaboration: '协作能力', totalScore: '总分', assessor: '评估人', assessDate: '评估日期',
    report: '评估报告', season: '赛季', icpcRank1: 'ICPC 预选一', icpcRank2: 'ICPC 预选二',
    icpcCrossRank: 'ICPC 交叉排名', ccpcRank: 'CCPC 排名', overallRank: '综合排名',
    selectedStation: '分配赛站', username: '账号', realName: '姓名', role: '角色',
    passwordHash: '密码', lastLoginAt: '最近登录', operator: '操作人', target: '操作对象',
    module: '模块', action: '动作', ip: 'IP', detail: '详情', method: '方法', path: '路径',
    configKey: '参数键', configValue: '参数值', fileName: '文件名', filePath: '文件路径',
    sizeBytes: '大小(字节)', backupTime: '备份时间', stage: '阶段', level: '级别',
    contestDate: '比赛日期', registrationDeadline: '报名截止', rules: '规则', quota: '名额',
    fee: '费用', registrationCount: '报名人数', score: '分数', award: '奖项',
    certificateUrl: '证书链接', campId: '集训', roleInCamp: '集训角色', scheduleDate: '日程日期',
    version: '版本', effectiveDate: '生效日期', documentUrl: '文档链接', rewardType: '奖惩类型',
    reason: '原因', points: '积分', electionId: '选举', position: '职位', candidateId: '候选人',
    votes: '得票数', elected: '当选', voteDate: '投票日期', voterId: '投票人', voterName: '投票人',
    statement: '竞选宣言', applicantName: '申请人', direction: '申请方向', experience: '相关经历',
    interviewScore: '面试评分', interviewNote: '面试记录', resultNote: '结果说明', applyDate: '申请日期',
    email: '邮箱', currentPosition: '现任职务', appointedDate: '任命日期', endDate: '结束日期',
    isLeader: '负责人', parentId: '上级', phase: '阶段', weeklyFrequency: '每周频次',
    dailyHours: '每日小时', modules: '模块', goal: '目标', checkinCount: '打卡次数',
    signedCount: '签到人数', teamId: '队伍', contestId: '赛事', eventType: '事件类型',
    eventName: '事件名称', attendDate: '日期', qualified: '是否合格', rank: '排名',
    solved: '解题数', penalty: '罚时', awardLevel: '奖项级别', campName: '集训名称',
    required: '是否必修', startDate: '开始日期', voteCount: '投票数', totalVotes: '总票数',
    winner: '获胜者', creator: '创建人', createdAt: '创建时间', updatedAt: '更新时间',
    createdBy: '创建人', enabled: '启用', remark: '备注', lastModified: '最后修改'
  };
  const labelOf = (f) => LABELS[f] || f;

  const ENUMS = {
    members: {
      memberType: [['LAB_MEMBER', '竞赛实验室成员'], ['MEMBER', '正式会员'], ['OBSERVER', '观察会员']],
      status: [['ACTIVE', '正常'], ['LEAVE', '已退会'], ['REMOVED', '除名']],
      assessmentStatus: [['PENDING', '待考核'], ['QUALIFIED', '合格'], ['UNQUALIFIED', '不合格']],
      gender: [['M', '男'], ['F', '女']]
    },
    applications: {
      status: [['SUBMITTED', '待面试'], ['INTERVIEW', '面试中'], ['APPROVED', '已通过'], ['REJECTED', '未通过']],
      direction: [['COMPETITION', '竞赛方向'], ['MANAGEMENT', '管理方向']],
      gender: [['M', '男'], ['F', '女']]
    },
    finances: {
      type: [['INCOME', '收入'], ['EXPENSE', '支出']],
      approvalStatus: [['PENDING', '待审批'], ['PARTIAL', '部分审批'], ['APPROVED', '已通过'], ['REJECTED', '已驳回']],
      category: [['ACTIVITY', '活动经费'], ['EQUIPMENT', '设备采购'], ['CONTEST', '竞赛费用'], ['SPONSOR', '赞助收入'], ['DAILY', '日常支出'], ['OTHER', '其他']]
    },
    activities: {
      status: [['DRAFT', '草稿'], ['PENDING', '待审批'], ['APPROVED', '已通过'], ['REJECTED', '已驳回'], ['FINISHED', '已结束'], ['CANCELLED', '已取消']],
      type: [['TRAINING', '培训'], ['CONTEST', '竞赛'], ['SOCIAL', '团建'], ['OTHER', '其他']]
    },
    announcements: {
      status: [['DRAFT', '草稿'], ['SCHEDULED', '定时发布'], ['PUBLISHED', '已发布']],
      scope: [['ALL', '全体会员'], ['DEPARTMENT', '指定部门'], ['TEAM', '指定队伍'], ['MEMBER', '指定会员'], ['TYPE', '指定类型']],
      category: [['SYSTEM', '系统'], ['TRAINING', '训练'], ['CONTEST', '赛事'], ['FINANCE', '财务'], ['ACTIVITY', '活动']]
    },
    contests: {
      category: [['XCPC', 'XCPC'], ['NON_XCPC', '非 XCPC']],
      stage: [['NETWORK', '网络预选赛'], ['PROVINCIAL', '省赛'], ['REGIONAL', '区域赛'], ['NATIONAL', '国赛'], ['SCHOOL', '校赛']],
      level: [['SCHOOL', '校级'], ['PROVINCIAL', '省级'], ['NATIONAL', '国家级'], ['INTERNATIONAL', '国际级']],
      status: [['PLANNING', '筹备中'], ['REGISTERING', '报名中'], ['FINISHED', '已结束'], ['CANCELLED', '已取消']]
    },
    'contest-registrations': {
      status: [['PENDING', '待审核'], ['APPROVED', '已通过'], ['REJECTED', '已驳回']]
    },
    teams: {
      status: [['FORMING', '组建中'], ['CONFIRMED', '已确认'], ['DISSOLVED', '已解散']]
    },
    'training-plans': {
      phase: [['BASIC', '基础'], ['INTENSIVE', '强化'], ['SPRINT', '冲刺']],
      status: [['DRAFT', '草稿'], ['PUBLISHED', '已发布'], ['ARCHIVED', '已归档']]
    },
    'training-tasks': {
      type: [['WEEKLY', '周任务'], ['DAILY', '日任务'], ['SPECIAL', '专项']],
      assigneeScope: [['ALL', '全体'], ['DEPARTMENT', '部门'], ['TEAM', '队伍'], ['MEMBER', '个人']],
      status: [['OPEN', '进行中'], ['CLOSED', '已结束']]
    },
    checkins: { status: [['DONE', '已完成'], ['LEAVE', '请假'], ['MISSED', '缺勤']] },
    attendances: {
      status: [['PRESENT', '出勤'], ['ABSENT', '缺勤'], ['LEAVE', '请假'], ['LATE', '迟到']],
      eventType: [['TRAINING', '训练'], ['ACTIVITY', '活动'], ['CONTEST', '赛事']]
    },
    elections: {
      status: [['DRAFT', '草稿'], ['RUNNING', '进行中'], ['FINISHED', '已结束']],
      type: [['ELECTION', '换届选举'], ['RECALL', '罢免']]
    },
    camps: {
      season: [['WINTER', '寒假'], ['SUMMER', '暑假']],
      status: [['PLANNING', '筹备中'], ['ONGOING', '进行中'], ['FINISHED', '已结束']]
    },
    'camp-members': { roleInCamp: [['MEMBER', '成员'], ['ASSISTANT', '助理教练'], ['COACH', '教练']] },
    problems: {
      difficulty: [['ENTRY', '入门'], ['IMPROVE', '提高'], ['ADVANCED', '进阶'], ['ASIA_GOLD', '亚洲区域赛金'], ['ASIA_SILVER', '亚洲区域赛银'], ['ASIA_BRONZE', '亚洲区域赛铜']]
    },
    'semester-registrations': {
      status: [['PENDING', '待考核'], ['QUALIFIED', '合格'], ['UNQUALIFIED', '不合格']]
    },
    rewards: {
      rewardType: [['REWARD', '奖励'], ['PUNISHMENT', '惩罚']],
      level: [['ASSOCIATION', '协会'], ['SCHOOL', '校级'], ['PROVINCIAL', '省级'], ['NATIONAL', '国家级']]
    },
    assets: { status: [['IN_USE', '使用中'], ['IDLE', '闲置'], ['SCRAP', '报废'], ['BROKEN', '损坏']] },
    documents: { status: [['DRAFT', '草稿'], ['PUBLISHED', '生效'], ['ARCHIVED', '废止']] }
  };

  const enumsOf = (key, field) => (ENUMS[key] && ENUMS[key][field]) || null;
  const enumLabel = (key, field, value) => {
    if (value === null || value === undefined) return '';
    const opts = enumsOf(key, field);
    if (opts) { const hit = opts.find((o) => o[0] === value); if (hit) return hit[1]; }
    return String(value);
  };
  const CHIP_GREEN = ['ACTIVE', 'APPROVED', 'PUBLISHED', 'QUALIFIED', 'FINISHED', 'DONE', 'PRESENT', 'CONFIRMED', 'IN_USE', 'ELECTED'];
  const CHIP_AMBER = ['PENDING', 'SCHEDULED', 'SUBMITTED', 'INTERVIEW', 'FORMING', 'OPEN', 'PARTIAL', 'REGISTERING', 'RUNNING', 'ONGOING', 'DRAFT'];
  const CHIP_RED = ['REJECTED', 'REMOVED', 'ABSENT', 'UNQUALIFIED', 'DISABLED', 'CANCELLED', 'MISSED', 'SCRAP', 'BROKEN'];
  const chipClass = (v) => CHIP_GREEN.includes(v) ? 'green' : CHIP_AMBER.includes(v) ? 'amber' : CHIP_RED.includes(v) ? 'red' : v === 'LEAVE' ? 'violet' : 'blue';

  const REFS = {
    memberId: 'members', departmentId: 'departments', planId: 'training-plans', taskId: 'training-tasks',
    problemSetId: 'problem-sets', knowledgePointId: 'knowledge-points', contestId: 'contests',
    teamId: 'teams', electionId: 'elections', candidateId: 'election-candidates', campId: 'camps',
    captainId: 'members', assessorId: 'members', voterId: 'members', applicantMemberId: 'members',
    problemId: 'problems', operatorId: 'members', recipientId: 'members'
  };

  const TEXTAREA = ['content', 'description', 'summary', 'requirement', 'planContent', 'safetyPlan', 'rules',
    'statement', 'note', 'reason', 'feedback', 'analysis', 'report', 'goal', 'modules', 'skills',
    'competitionExperience', 'remark', 'approvalNote', 'leaveReason', 'resultNote', 'interviewNote', 'experience'];

  const DEFAULTS = {
    members: { memberType: 'OBSERVER', status: 'ACTIVE', assessmentStatus: 'PENDING' },
    applications: { status: 'SUBMITTED' },
    finances: { type: 'EXPENSE', approvalStatus: 'PENDING', requiresDoubleApproval: false, semester: '' },
    announcements: { category: 'SYSTEM', scope: 'ALL', status: 'DRAFT', pinned: false },
    activities: { status: 'DRAFT', type: 'OTHER' },
    contests: { category: 'XCPC', stage: 'NETWORK', level: 'PROVINCIAL', status: 'PLANNING' },
    'contest-registrations': { status: 'PENDING' },
    teams: { status: 'FORMING', published: false, targetContest: 'XCPC' },
    'training-plans': { phase: 'BASIC', status: 'DRAFT', weeklyFrequency: 3, dailyHours: 2 },
    'training-tasks': { type: 'WEEKLY', assigneeScope: 'ALL', status: 'OPEN' },
    elections: { status: 'DRAFT', type: 'ELECTION' },
    camps: { season: 'WINTER', status: 'PLANNING' },
    problems: { difficulty: 'ENTRY' },
    'semester-registrations': { status: 'PENDING' },
    'camp-members': { roleInCamp: 'MEMBER' }
  };

  const COLUMNS = {
    members: ['studentNo', 'name', 'gender', 'grade', 'major', 'memberType', 'departmentId', 'status'],
    applications: ['applicantName', 'studentNo', 'grade', 'direction', 'status', 'applyDate', 'interviewScore'],
    departments: ['name', 'code', 'type', 'leaderName', 'memberCount', 'description'],
    appointments: ['memberName', 'position', 'departmentId', 'appointedDate', 'endDate', 'isLeader', 'note'],
    elections: ['title', 'type', 'status', 'startDate', 'endDate', 'totalVotes'],
    'election-candidates': ['electionId', 'memberName', 'position', 'votes', 'elected'],
    documents: ['title', 'version', 'status', 'effectiveDate', 'publisher'],
    rewards: ['memberName', 'rewardType', 'level', 'title', 'points', 'occurDate', 'reason'],
    'semester-registrations': ['memberName', 'semester', 'status', 'trainingCount', 'assessmentNote'],
    attendances: ['memberName', 'eventName', 'attendDate', 'status', 'note'],
    activities: ['title', 'type', 'startTime', 'location', 'budget', 'status', 'signupCount'],
    'activity-signups': ['memberName', 'activityId', 'signupTime', 'signedIn'],
    finances: ['description', 'type', 'category', 'amount', 'occurDate', 'approvalStatus', 'requiresDoubleApproval'],
    assets: ['name', 'category', 'quantity', 'value', 'purchaseDate', 'keeper', 'status'],
    'knowledge-points': ['name', 'parentId', 'difficulty', 'sortOrder', 'description'],
    problems: ['title', 'externalId', 'source', 'difficulty', 'knowledgePointId', 'tags'],
    solutions: ['title', 'problemId', 'authorName', 'status', 'createdAt'],
    'problem-sets': ['name', 'description', 'creator', 'problemCount'],
    'problem-set-items': ['problemSetId', 'problemId', 'sortOrder'],
    'training-plans': ['title', 'term', 'phase', 'startDate', 'endDate', 'weeklyFrequency', 'status'],
    'training-tasks': ['title', 'planId', 'type', 'assigneeScope', 'deadline', 'status'],
    checkins: ['memberName', 'taskId', 'status', 'completedAt', 'durationMinutes', 'problemsSolved'],
    'simulation-matches': ['contestName', 'matchDate', 'teamName', 'rankNo', 'solvedCount', 'penalties'],
    camps: ['name', 'season', 'startDate', 'endDate', 'location', 'status'],
    'camp-members': ['campId', 'memberName', 'teamName', 'roleInCamp'],
    'camp-schedules': ['campId', 'scheduleDate', 'content'],
    contests: ['name', 'category', 'stage', 'contestDate', 'registrationDeadline', 'status', 'registrationCount'],
    'contest-registrations': ['contestName', 'memberName', 'teamName', 'status', 'note'],
    'contest-results': ['contestName', 'teamName', 'memberName', 'rankNo', 'award', 'score', 'solvedCount'],
    'xcpc-rankings': ['season', 'teamName', 'icpcRank1', 'icpcRank2', 'icpcCrossRank', 'ccpcRank', 'overallRank', 'selectedStation'],
    teams: ['name', 'captainName', 'targetContest', 'status', 'memberCount', 'avgScore', 'published'],
    'team-members': ['teamId', 'memberId', 'memberName', 'role', 'joinDate', 'leaveDate'],
    assessments: ['memberName', 'assessDate', 'algorithm', 'dataStructure', 'coding', 'thinking', 'collaboration', 'totalScore'],
    announcements: ['title', 'category', 'scope', 'status', 'pinned', 'publisher', 'publishAt', 'readCount'],
    messages: ['title', 'recipientName', 'type', 'readFlag', 'createdAt'],
    'dict-items': ['type', 'label', 'value', 'sortOrder', 'enabled', 'remark'],
    configs: ['configKey', 'configValue', 'category', 'description'],
    backups: ['fileName', 'sizeBytes', 'operator', 'createdAt'],
    logs: ['operator', 'module', 'action', 'target', 'ip', 'createdAt']
  };

  const MODULE_LABELS = { MEMBER: '会员与组织', ORG: '组织架构', ELECTION: '换届选举', DOCUMENT: '章程制度', REWARD: '奖惩管理', FINANCE: '财务管理', ASSET: '资产管理', ACTIVITY: '活动管理', KNOWLEDGE: '知识体系', PROBLEM: '题库', TRAINING: '训练管理', CAMP: '集训', CONTEST: '赛事管理', TEAM: '组队', NOTICE: '公告', REPORT: '报表', SYSTEM: '系统管理', SELF: '个人' };

  const NAV = [
    { group: '概览', items: [{ key: 'dashboard', label: '工作台', icon: '◒' }] },
    {
      group: '会员与组织', items: [
        { key: 'members', label: '会员档案', icon: '👥', module: 'MEMBER' },
        { key: 'applications', label: '入会申请', icon: '📝', module: 'MEMBER' },
        { key: 'semester-registrations', label: '学期注册', icon: '🗓', module: 'MEMBER' },
        { key: 'attendances', label: '考勤记录', icon: '✅', module: 'TRAINING' },
        { key: 'departments', label: '部门架构', icon: '🏛', module: 'ORG' },
        { key: 'elections', label: '换届选举', icon: '🗳', module: 'ELECTION' },
        { key: 'election-candidates', label: '候选人', icon: '🎯', module: 'ELECTION' },
        { key: 'appointments', label: '职位任命', icon: '📌', module: 'ORG' },
        { key: 'rewards', label: '奖惩记录', icon: '🏅', module: 'REWARD' },
        { key: 'documents', label: '章程制度', icon: '📜', module: 'DOCUMENT' }
      ]
    },
    {
      group: '训练与题库', items: [
        { key: 'my-training', label: '我的训练', icon: '🏃' },
        { key: 'training-plans', label: '训练计划', icon: '📚', module: 'TRAINING' },
        { key: 'training-tasks', label: '训练任务', icon: '🧩', module: 'TRAINING' },
        { key: 'checkins', label: '训练打卡', icon: '⏱', module: 'TRAINING' },
        { key: 'simulation-matches', label: '模拟赛', icon: '⚔', module: 'TRAINING' },
        { key: 'knowledge-points', label: '知识点', icon: '🌳', module: 'KNOWLEDGE' },
        { key: 'problems', label: '题库', icon: '💡', module: 'PROBLEM' },
        { key: 'problem-sets', label: '题单', icon: '🗂', module: 'PROBLEM' },
        { key: 'problem-set-items', label: '题单题目', icon: '📄', module: 'PROBLEM' },
        { key: 'solutions', label: '题解', icon: '📖', module: 'PROBLEM' }
      ]
    },
    {
      group: '赛事与队伍', items: [
        { key: 'contests', label: '赛事管理', icon: '🏆', module: 'CONTEST' },
        { key: 'contest-registrations', label: '赛事报名', icon: '✍', module: 'CONTEST' },
        { key: 'contest-results', label: '竞赛成绩', icon: '🥇', module: 'CONTEST' },
        { key: 'xcpc-rankings', label: 'XCPC 排名', icon: '📊', module: 'CONTEST' },
        { key: 'teams', label: '队伍管理', icon: '🤝', module: 'TEAM' },
        { key: 'assessments', label: '能力评估', icon: '📐', module: 'TEAM' },
        { key: 'team-members', label: '队伍成员', icon: '👥', module: 'TEAM' },
        { key: 'camps', label: '集训管理', icon: '🏕', module: 'CAMP' },
        { key: 'camp-members', label: '集训名单', icon: '👤', module: 'CAMP' },
        { key: 'camp-schedules', label: '集训日程', icon: '📅', module: 'CAMP' }
      ]
    },
    {
      group: '活动与财务', items: [
        { key: 'activities', label: '活动管理', icon: '🎪', module: 'ACTIVITY' },
        { key: 'activity-signups', label: '活动报名', icon: '🎟', module: 'ACTIVITY' },
        { key: 'finances', label: '财务收支', icon: '💰', module: 'FINANCE' },
        { key: 'assets', label: '资产台账', icon: '📦', module: 'ASSET' }
      ]
    },
    {
      group: '通知与报表', items: [
        { key: 'announcements', label: '通知公告', icon: '📢', module: 'NOTICE' },
        { key: 'messages', label: '消息中心', icon: '✉', module: 'NOTICE' },
        { key: 'reports', label: '统计报表', icon: '📈', module: 'REPORT' }
      ]
    },
    {
      group: '系统管理', items: [
        { key: 'system-users', label: '账号管理', icon: '🔑', module: 'SYSTEM' },
        { key: 'logs', label: '操作日志', icon: '🧾', module: 'SYSTEM' },
        { key: 'dict-items', label: '数据字典', icon: '🔤', module: 'SYSTEM' },
        { key: 'configs', label: '系统参数', icon: '⚙', module: 'SYSTEM' },
        { key: 'backups', label: '数据备份', icon: '💾', module: 'SYSTEM' }
      ]
    }
  ];

  const DEMO = [
    { u: 'admin', label: '系统管理员', desc: '全部权限' },
    { u: 'president', label: '会长', desc: '全业务管理' },
    { u: 'minister', label: '部长', desc: '本部门管理' },
    { u: 'staff', label: '干事', desc: '录入/发布' },
    { u: 'lab01', label: '竞赛队员', desc: '训练与报名' },
    { u: 'observer01', label: '观察会员', desc: '查看公开资源' },
    { u: 'advisor', label: '指导老师', desc: '审批与查看' }
  ];

  const state = { user: null, perms: {}, schema: {}, refs: {}, current: null };

  // ------------------------------------------------------------------ api
  async function api(path, opts) {
    opts = opts || {};
    const options = { credentials: 'same-origin', ...opts };
    if (opts.body && typeof opts.body !== 'string') {
      options.body = JSON.stringify(opts.body);
      options.headers = { 'Content-Type': 'application/json', ...(opts.headers || {}) };
    }
    const res = await fetch(path, options);
    const ct = res.headers.get('content-type') || '';
    if (res.status === 401) { showLogin(); throw new Error('登录已失效，请重新登录'); }
    if (!ct.includes('application/json')) {
      if (!res.ok) throw new Error('请求失败（' + res.status + '）');
      return res;
    }
    const body = await res.json();
    if (!res.ok || body.code !== 0) throw new Error(body.message || '请求失败');
    return body.data;
  }

  function toast(msg, kind) {
    const el = document.createElement('div');
    el.className = 'toast ' + (kind || '');
    el.textContent = msg;
    $('#toast-root').appendChild(el);
    setTimeout(() => el.remove(), 2800);
  }

  const canWrite = (module) => (state.perms[module] || 'NONE') === 'WRITE';
  const canRead = (module) => !!state.perms[module];

  function fmt(value, field) {
    if (value === null || value === undefined || value === '') return '<span class="muted">—</span>';
    if (typeof value === 'boolean') return value ? '是' : '否';
    let s = String(value);
    if (/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}/.test(s)) s = s.slice(0, 16).replace('T', ' ');
    return esc(s);
  }

  function cellValue(key, field, row) {
    const v = row[field];
    const enums = enumsOf(key, field);
    if (enums && v != null) return '<span class="chip ' + chipClass(v) + '">' + esc(enumLabel(key, field, v)) + '</span>';
    if (field.endsWith('Id') && REFS[field] && v != null) {
      const ref = state.refs[REFS[field]];
      const hit = ref && ref.find((r) => r.id === v);
      return hit ? esc(refName(hit)) : '#' + v;
    }
    return fmt(v, field);
  }

  const refName = (r) => r.name || r.title || r.label || r.realName || r.memberName || r.teamName || r.configKey || ('#' + r.id);
  const refPath = (refKey) => '/api/crud/' + refKey;

  async function loadRefs(refKeys) {
    const pending = [...new Set(refKeys)].filter((k) => k && !state.refs[k]);
    await Promise.all(pending.map(async (k) => {
      try {
        const data = await api(refPath(k) + '?all=true');
        state.refs[k] = data.items || [];
      } catch (e) { state.refs[k] = []; }
    }));
  }

  // ------------------------------------------------------------------ login / shell
  function bindLogin() {
    $('#login-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const username = $('#login-username').value.trim();
      const password = $('#login-password').value;
      $('#login-error').textContent = '';
      try {
        const data = await api('/api/auth/login', { method: 'POST', body: { username, password } });
        enterShell(data);
      } catch (err) { $('#login-error').textContent = err.message; }
    });
    const grid = $('#demo-grid');
    grid.innerHTML = DEMO.map((d) => '<button type="button" class="demo-chip" data-user="' + d.u + '"><b>' + d.label + '</b><span>' + d.u + ' · ' + d.desc + '</span></button>').join('');
    grid.addEventListener('click', (e) => {
      const b = e.target.closest('[data-user]');
      if (!b) return;
      $('#login-username').value = b.dataset.user;
      $('#login-password').value = '123456';
      $('#login-password').focus();
    });
  }

  function showLogin() {
    state.user = null;
    state.perms = {};
    state.schema = {};
    state.refs = {};
    $('#shell-view').classList.add('hidden');
    $('#login-view').classList.remove('hidden');
    $('#modal-root').innerHTML = '';
    $('#drawer').classList.add('hidden');
  }

  function enterShell(data) {
    state.user = data;
    state.perms = data.permissions || {};
    $('#login-view').classList.add('hidden');
    $('#shell-view').classList.remove('hidden');
    $('#user-name').textContent = data.realName || data.username;
    $('#user-role').textContent = data.roleLabel + ' · ' + data.username;
    $('#user-avatar').textContent = (data.realName || data.username || '?').slice(0, 1);
    buildNav();
    refreshUnread();
    if (!location.hash || location.hash === '#/') location.hash = '#/dashboard';
    else route();
  }

  let navSearch = '';
  const NAV_OPEN_KEY = 'icpc.nav.open';

  function activeNavKey() {
    return (location.hash || '#/dashboard').replace('#/', '') || 'dashboard';
  }

  function buildNav() {
    const nav = $('#side-nav');
    nav.innerHTML = '<div class="nav-search"><input id="nav-search" placeholder="搜索功能…" autocomplete="off"></div>' +
      NAV.map((group) => {
        const items = group.items.filter((it) => !it.module || canRead(it.module));
        if (!items.length) return '';
        return '<div class="nav-group" data-group="' + esc(group.group) + '">' +
          '<button type="button" class="nav-group-title"><span>' + group.group + '</span>' +
          '<span class="nav-count">' + items.length + '</span><span class="chev">▸</span></button>' +
          '<div class="nav-group-items">' +
          items.map((it) => '<div class="nav-item" data-key="' + it.key + '" data-label="' + esc(it.label + ' ' + it.key) + '">' +
            '<span class="nav-icon">' + it.icon + '</span>' + it.label + '</div>').join('') +
          '</div></div>';
      }).join('') + '<div class="nav-empty hidden" id="nav-empty">没有匹配的功能</div>';

    // 默认只展开当前页面所在分组，其余分组收起
    const active = findNav(activeNavKey());
    let openGroup = localStorage.getItem(NAV_OPEN_KEY);
    if (active) {
      for (const g of NAV) if (g.items.some((it) => it.key === active.key)) openGroup = g.group;
    }
    nav.querySelectorAll('.nav-group').forEach((el) => {
      el.classList.toggle('open', !!openGroup && el.dataset.group === openGroup);
    });

    nav.addEventListener('click', (e) => {
      const head = e.target.closest('.nav-group-title');
      if (head) {
        const group = head.parentElement;
        const willOpen = !group.classList.contains('open');
        nav.querySelectorAll('.nav-group').forEach((g) => g.classList.remove('open'));
        if (willOpen) {
          group.classList.add('open');
          localStorage.setItem(NAV_OPEN_KEY, group.dataset.group);
        } else {
          localStorage.removeItem(NAV_OPEN_KEY);
        }
        return;
      }
      const item = e.target.closest('.nav-item');
      if (item) location.hash = '#/' + item.dataset.key;
    });

    const search = $('#nav-search');
    search.value = navSearch;
    search.addEventListener('input', () => {
      navSearch = search.value.trim();
      applyNavFilter(nav, navSearch);
    });
    if (navSearch) applyNavFilter(nav, navSearch);
    markNavActive(activeNavKey());
  }

  function applyNavFilter(nav, q) {
    const query = q.toLowerCase();
    nav.classList.toggle('searching', !!query);
    let shown = 0;
    nav.querySelectorAll('.nav-item').forEach((el) => {
      const hit = !query || (el.dataset.label || '').toLowerCase().includes(query);
      el.classList.toggle('hidden', !hit);
      if (hit) shown++;
    });
    nav.querySelectorAll('.nav-group').forEach((g) => {
      g.classList.toggle('hidden', g.querySelectorAll('.nav-item:not(.hidden)').length === 0);
    });
    $('#nav-empty').classList.toggle('hidden', shown > 0 || !query);
  }

  function markNavActive(key) {
    document.querySelectorAll('.nav-item').forEach((el) => el.classList.toggle('active', el.dataset.key === key));
    if (!key || $('#side-nav').classList.contains('searching')) return;
    const item = $('#side-nav').querySelector('.nav-item[data-key="' + key + '"]');
    if (!item) return;
    const group = item.closest('.nav-group');
    if (group && !group.classList.contains('open')) {
      $('#side-nav').querySelectorAll('.nav-group').forEach((g) => g.classList.remove('open'));
      group.classList.add('open');
      localStorage.setItem(NAV_OPEN_KEY, group.dataset.group);
    }
  }

  function findNav(key) {
    for (const g of NAV) for (const it of g.items) if (it.key === key) return it;
    return null;
  }

  async function refreshUnread() {
    try {
      const data = await api('/api/notifications/unread-count');
      const n = data.count || 0;
      const badge = $('#unread-badge');
      badge.textContent = n;
      badge.classList.toggle('hidden', n === 0);
    } catch (e) { /* ignore */ }
  }

  // ------------------------------------------------------------------ modal helpers
  function openModal(opts) {
    const wrap = document.createElement('div');
    wrap.className = 'modal-mask';
    wrap.innerHTML = '<div class="modal ' + (opts.wide ? 'wide' : '') + '">' +
      '<div class="modal-head"><h3>' + esc(opts.title) + '</h3><button class="btn btn-ghost" data-close>✕</button></div>' +
      '<div class="modal-body">' + opts.body + '</div>' +
      (opts.footer === null ? '' : '<div class="modal-foot">' + (opts.footer || '<button class="btn" data-close>关闭</button>') + '</div>') +
      '</div>';
    $('#modal-root').appendChild(wrap);
    const close = () => wrap.remove();
    wrap.addEventListener('click', (e) => {
      if (e.target === wrap || e.target.closest('[data-close]')) close();
    });
    return { wrap, close, body: wrap.querySelector('.modal-body') };
  }

  function confirmDialog(title, message) {
    return new Promise((resolve) => {
      const m = openModal({
        title,
        body: '<p style="line-height:1.7">' + message + '</p>',
        footer: '<button class="btn" data-no>取消</button><button class="btn btn-primary" data-yes>确认</button>'
      });
      m.wrap.addEventListener('click', (e) => {
        if (e.target.closest('[data-yes]')) { m.close(); resolve(true); }
        if (e.target.closest('[data-no]')) { m.close(); resolve(false); }
      });
    });
  }

  function dialogForm(title, fieldsHtml, onSubmit, wide) {
    const m = openModal({
      title, wide,
      body: '<form id="dlg-form" class="form-grid">' + fieldsHtml + '</form>',
      footer: '<button class="btn" data-close>取消</button><button class="btn btn-primary" data-ok>确定</button>'
    });
    const submit = async () => {
      const form = m.wrap.querySelector('#dlg-form');
      const values = {};
      form.querySelectorAll('[data-name]').forEach((el) => {
        values[el.dataset.name] = el.type === 'checkbox' ? el.checked : (el.value === '' ? null : el.value);
      });
      const btn = m.wrap.querySelector('[data-ok]');
      btn.disabled = true;
      try { await onSubmit(values); m.close(); } catch (err) { toast(err.message, 'err'); btn.disabled = false; }
    };
    m.wrap.addEventListener('click', (e) => { if (e.target.closest('[data-ok]')) submit(); });
    m.wrap.querySelector('#dlg-form').addEventListener('submit', (e) => { e.preventDefault(); submit(); });
    return m;
  }

  // ------------------------------------------------------------------ router
  window.addEventListener('hashchange', route);

  async function route() {
    if (!state.user) return;
    const key = (location.hash || '#/dashboard').replace('#/', '') || 'dashboard';
    const nav = findNav(key);
    if (!nav) { $('#content').innerHTML = '<div class="card card-pad">页面不存在</div>'; return; }
    if (nav.module && !canRead(nav.module)) {
      $('#content').innerHTML = '<div class="card card-pad"><h3>无权访问</h3><p class="muted">当前角色没有该模块的查看权限。</p></div>';
      return;
    }
    markNavActive(key);
    $('#crumb').textContent = nav.label;
    $('#content').innerHTML = '<div class="card card-pad muted">加载中…</div>';
    try {
      if (key === 'dashboard') await renderDashboard();
      else if (key === 'my-training') await renderMyTraining();
      else if (key === 'reports') await renderReports();
      else if (key === 'messages') await renderMessages();
      else if (key === 'system-users') await renderSystemUsers();
      else await renderEntity(key);
    } catch (err) {
      $('#content').innerHTML = '<div class="card card-pad"><div class="form-error">' + esc(err.message) + '</div></div>';
    }
  }

  // ------------------------------------------------------------------ dashboard
  async function renderDashboard() {
    const d = await api('/api/dashboard');
    const byType = d.memberByType || {};
    const totalMembers = d.memberTotal || 1;
    const typeLabels = { LAB_MEMBER: '竞赛实验室', MEMBER: '正式会员', OBSERVER: '观察会员' };
    const typeBars = Object.keys(typeLabels).map((k) => {
      const c = byType[k] || 0;
      return barRow(typeLabels[k], c, totalMembers, c + ' 人');
    }).join('');
    const deptMax = Math.max(1, ...(d.departmentStats || []).map((x) => x.count));
    const deptBars = (d.departmentStats || []).map((x) => barRow(x.name, x.count, deptMax, x.count + ' 人', 'teal')).join('') || '<div class="muted">暂无部门数据</div>';
    const trend = d.checkinTrend || {};
    const trendKeys = Object.keys(trend);
    const trendMax = Math.max(1, ...trendKeys.map((k) => trend[k]));
    const trendBars = trendKeys.map((k) => barRow(k.slice(5), trend[k], trendMax, trend[k] + ' 次', 'violet')).join('');
    const f = d.finance || {};
    const pending = d.pending || {};
    const todos = [
      { label: '待审核入会申请', n: pending.applications || 0, key: 'applications' },
      { label: '待审批财务单据', n: pending.finance || 0, key: 'finances' },
      { label: '待审批活动', n: pending.activities || 0, key: 'activities' }
    ];
    const todoHtml = todos.map((t) => '<div class="todo-item"><span>' + t.label + '</span><span class="chip ' + (t.n > 0 ? 'amber' : 'green') + '">' + t.n + '</span></div>').join('');
    const notices = (d.latestAnnouncements || []).map((n) => '<div class="list-row"><div><div class="t">' + (n.pinned ? '📌 ' : '') + esc(n.title) + '</div><div class="d">' + esc((n.publisher || '') + ' · ' + (n.publishAt ? String(n.publishAt).slice(0, 10) : '')) + '</div></div></div>').join('') || '<div class="muted">暂无公告</div>';
    const acts = (d.upcomingActivities || []).map((a) => '<div class="list-row"><div><div class="t">' + esc(a.title) + '</div><div class="d">' + (a.startTime ? String(a.startTime).slice(0, 16).replace('T', ' ') : '') + ' · ' + esc(a.location || '') + '</div></div><span class="chip blue">' + esc(enumLabel('activities', 'status', a.status)) + '</span></div>').join('') || '<div class="muted">暂无近期活动</div>';

    $('#content').innerHTML =
      '<div class="page-head"><div><h2>工作台</h2><p>欢迎回来，' + esc(state.user.realName) + '（' + esc(state.user.roleLabel) + '）</p></div>' +
      '<div class="page-actions"><span class="chip blue">当前学期训练进行中</span></div></div>' +
      '<div class="grid grid-4">' +
      statCard('会员总数', d.memberTotal, '在册账号 ' + d.accountTotal + ' 个', '') +
      statCard('队伍数量', d.teamTotal, '赛事 ' + d.contestTotal + ' 场', 'teal') +
      statCard('活动总数', d.activityTotal, '训练打卡 ' + (Object.values(trend).reduce((a, b) => a + b, 0)) + ' 次（近7日）', 'violet') +
      statCard('财务结余', '¥' + Number(f.balance || 0).toFixed(2), '收入 ¥' + Number(f.income || 0).toFixed(0) + ' / 支出 ¥' + Number(f.expense || 0).toFixed(0), 'amber') +
      '</div>' +
      '<div class="grid grid-2" style="margin-top:16px">' +
      '<div class="card card-pad"><div class="section-title"><h3>会员结构</h3><a href="#/members">查看档案 →</a></div><div class="bars">' + typeBars + '</div>' +
      '<div style="height:16px"></div><div class="section-title"><h3>部门分布</h3><a href="#/departments">组织架构 →</a></div><div class="bars">' + deptBars + '</div></div>' +
      '<div class="card card-pad"><div class="section-title"><h3>近 7 日训练打卡</h3><a href="#/checkins">打卡记录 →</a></div><div class="bars">' + trendBars + '</div></div>' +
      '</div>' +
      '<div class="grid grid-3" style="margin-top:16px">' +
      '<div class="card card-pad"><div class="section-title"><h3>我的待办</h3></div>' + todoHtml +
      (d.myOpenTasks != null ? '<div class="todo-item"><span>进行中的训练任务</span><span class="chip blue">' + d.myOpenTasks + '</span></div>' : '') +
      '<div class="todo-item"><span>未读消息</span><span class="chip violet" id="dash-unread">—</span></div></div>' +
      '<div class="card card-pad"><div class="section-title"><h3>最新公告</h3><a href="#/announcements">全部 →</a></div><div class="list">' + notices + '</div></div>' +
      '<div class="card card-pad"><div class="section-title"><h3>近期活动</h3><a href="#/activities">活动管理 →</a></div><div class="list">' + acts + '</div></div>' +
      '</div>';

    try {
      const u = await api('/api/notifications/unread-count');
      const el = $('#dash-unread');
      if (el) el.textContent = (typeof u === 'number' ? u : (u && u.count) || 0);
    } catch (e) { /* ignore */ }
  }

  const statCard = (label, value, sub, tone) => '<div class="card stat ' + (tone || '') + '"><span class="stat-label">' + label + '</span><span class="stat-value">' + esc(value) + '</span><span class="stat-sub">' + esc(sub) + '</span></div>';
  const barRow = (label, value, max, text, tone) => '<div class="bar-row"><span class="muted">' + esc(label) + '</span><div class="bar-track"><div class="bar-fill ' + (tone || '') + '" style="width:' + Math.round((value / Math.max(1, max)) * 100) + '%"></div></div><span>' + esc(text) + '</span></div>';

  // ------------------------------------------------------------------ entity list
  async function getSchema(key) {
    if (!state.schema[key]) state.schema[key] = await api('/api/meta/schema/' + key);
    return state.schema[key];
  }

  function orderedFields(key, meta) {
    const pref = COLUMNS[key] || [];
    const names = meta.fields.map((f) => f.name).filter((n) => !['id', 'createdAt', 'updatedAt', 'createdBy'].includes(n));
    const ordered = pref.filter((n) => names.includes(n)).concat(names.filter((n) => !pref.includes(n)));
    return ordered;
  }

  async function renderEntity(key) {
    const meta = await getSchema(key);
    const canEdit = canWrite(meta.module) && !meta.readOnly;
    const refKeys = meta.fields.map((f) => REFS[f.name]).filter(Boolean);
    await loadRefs(refKeys);
    const cols = (COLUMNS[key] || orderedFields(key, meta)).slice(0, 9);
    const hasStatus = meta.fields.some((f) => f.name === 'status');
    const moduleLabel = MODULE_LABELS[meta.module] || meta.module;

    $('#content').innerHTML =
      '<div class="page-head"><div><h2>' + esc(meta.label) + '</h2><p>' + meta.fields.length + ' 个字段 · 模块 ' + esc(moduleLabel) + (canEdit ? ' · 可编辑' : ' · 只读') + '</p></div>' +
      '<div class="page-actions" id="entity-actions"></div></div>' +
      '<div class="card"><div class="toolbar">' +
      '<div class="search"><span>🔍</span><input id="kw" placeholder="搜索 ' + esc(meta.searchFields.map((f) => LABELS[f] || f).join(' / ') || '记录') + '" value="' + esc(state.current && state.current.key === key ? state.current.keyword : '') + '"></div>' +
      '<button class="btn" id="btn-search">查询</button>' +
      '<button class="btn btn-ghost" id="btn-reset">重置</button>' +
      '<span class="muted" id="table-count" style="margin-left:auto"></span>' +
      '</div><div class="table-wrap" id="table-wrap"></div><div class="pager"><span id="pager-info"></span><span class="pager-btns"><button class="btn btn-sm" id="prev">上一页</button><button class="btn btn-sm" id="next">下一页</button></span></div></div>';

    const actions = $('#entity-actions');
    if (canEdit) {
      const b = document.createElement('button');
      b.className = 'btn btn-primary';
      b.textContent = '＋ 新建' + meta.label;
      b.addEventListener('click', () => openForm(key, null));
      actions.appendChild(b);
    }
    if (key === 'xcpc-rankings') {
      actions.appendChild(pageButton('计算赛季排名', () => xcpcCompute()));
      actions.appendChild(pageButton('分配赛站', () => xcpcAssign()));
    }
    if (key === 'finances') actions.appendChild(pageButton('学期汇总', () => financeSummary()));

    const ctx = { key, meta, page: 1, keyword: '', total: 0, cols };
    state.current = ctx;

    $('#btn-search').addEventListener('click', () => { ctx.page = 1; ctx.keyword = $('#kw').value.trim(); loadTable(ctx); });
    $('#kw').addEventListener('keydown', (e) => { if (e.key === 'Enter') { ctx.page = 1; ctx.keyword = $('#kw').value.trim(); loadTable(ctx); } });
    $('#btn-reset').addEventListener('click', () => { $('#kw').value = ''; ctx.page = 1; ctx.keyword = ''; loadTable(ctx); });
    $('#prev').addEventListener('click', () => { if (ctx.page > 1) { ctx.page--; loadTable(ctx); } });
    $('#next').addEventListener('click', () => { if (ctx.page * 15 < ctx.total) { ctx.page++; loadTable(ctx); } });

    await loadTable(ctx);
  }

  function pageButton(text, fn) {
    const b = document.createElement('button');
    b.className = 'btn';
    b.textContent = text;
    b.addEventListener('click', fn);
    return b;
  }

  async function loadTable(ctx) {
    const wrap = $('#table-wrap');
    wrap.innerHTML = '<div class="empty">加载中…</div>';
    const params = new URLSearchParams({ page: String(ctx.page), size: '15' });
    if (ctx.keyword) params.set('keyword', ctx.keyword);
    const data = await api('/api/crud/' + ctx.key + '?' + params.toString());
    ctx.items = data.items || [];
    ctx.total = data.total || 0;
    const canEdit = canWrite(ctx.meta.module) && !ctx.meta.readOnly;

    if (!ctx.items.length) {
      wrap.innerHTML = '<div class="empty">暂无数据' + (canEdit ? '，点击右上角新建' : '') + '</div>';
      $('#pager-info').textContent = '共 0 条';
      $('#table-count').textContent = '';
      return;
    }
    const head = ctx.cols.map((c) => '<th>' + esc(labelOf(c)) + '</th>').join('') + '<th>操作</th>';
    const rows = ctx.items.map((row) => {
      const tds = ctx.cols.map((c) => '<td>' + cellValue(ctx.key, c, row) + '</td>').join('');
      let acts = '<button class="btn btn-sm" data-act="view" data-id="' + row.id + '">详情</button>';
      if (canEdit) acts += '<button class="btn btn-sm" data-act="edit" data-id="' + row.id + '">编辑</button><button class="btn btn-sm btn-danger" data-act="del" data-id="' + row.id + '">删除</button>';
      (EXTRAS[ctx.key] || []).forEach((ex) => {
        if (!ex.show || ex.show(row)) acts += '<button class="btn btn-sm" data-act="' + ex.act + '" data-id="' + row.id + '">' + ex.label + '</button>';
      });
      return '<tr>' + tds + '<td><div class="row-actions">' + acts + '</div></td></tr>';
    }).join('');
    wrap.innerHTML = '<table><thead><tr>' + head + '</tr></thead><tbody>' + rows + '</tbody></table>';
    $('#table-count').textContent = '共 ' + ctx.total + ' 条记录';
    const maxPage = Math.max(1, Math.ceil(ctx.total / 15));
    $('#pager-info').textContent = '第 ' + ctx.page + ' / ' + maxPage + ' 页';

    wrap.querySelector('tbody').addEventListener('click', (e) => {
      const btn = e.target.closest('button[data-act]');
      if (!btn) return;
      const id = Number(btn.dataset.id);
      const row = ctx.items.find((r) => r.id === id);
      if (!row) return;
      if (btn.dataset.act === 'view') showDetail(ctx, row);
      else if (btn.dataset.act === 'edit') openForm(ctx.key, row);
      else if (btn.dataset.act === 'del') deleteRow(ctx.key, id, ctx);
      else {
        const ex = (EXTRAS[ctx.key] || []).find((x) => x.act === btn.dataset.act);
        if (ex) ex.run(row, ctx);
      }
    });
  }

  async function deleteRow(key, id, ctx) {
    if (!(await confirmDialog('删除确认', '确定要删除这条' + esc(findNav(key).label) + '记录吗？删除后不可恢复。'))) return;
    try { await api('/api/crud/' + key + '/' + id, { method: 'DELETE' }); toast('已删除', 'ok'); loadTable(ctx); }
    catch (e) { toast(e.message, 'err'); }
  }

  function showDetail(ctx, row) {
    const fields = orderedFields(ctx.key, ctx.meta);
    const html = '<div class="detail-grid">' + fields.map((f) => {
      let v = row[f];
      if (f.endsWith('Id') && REFS[f] && v != null) {
        const ref = state.refs[REFS[f]];
        const hit = ref && ref.find((r) => r.id === v);
        if (hit) v = refName(hit);
      }
      if (enumsOf(ctx.key, f)) v = enumLabel(ctx.key, f, v);
      return '<div class="detail-row"><span class="k">' + esc(labelOf(f)) + '</span><span class="v">' + (v == null || v === '' ? '<span class="muted">—</span>' : fmt(v, f)) + '</span></div>';
    }).join('') + '</div>';
    openModal({ title: ctx.meta.label + '详情', body: html, wide: true });
  }

  // ------------------------------------------------------------------ generic form
  function fieldControl(key, field, value) {
    const name = field.name;
    const enums = enumsOf(key, name);
    const ref = REFS[name];
    const type = field.type;
    const v = value == null ? '' : value;
    if (enums) {
      return '<select data-name="' + name + '" data-type="text"><option value="">请选择</option>' +
        enums.map((o) => '<option value="' + esc(o[0]) + '"' + (String(v) === o[0] ? ' selected' : '') + '>' + esc(o[1]) + '</option>').join('') + '</select>';
    }
    if (ref) {
      const list = state.refs[ref] || [];
      return '<select data-name="' + name + '" data-type="Long"><option value="">请选择</option>' +
        list.map((r) => '<option value="' + r.id + '"' + (String(v) === String(r.id) ? ' selected' : '') + '>' + esc(refName(r)) + '</option>').join('') + '</select>';
    }
    if (type === 'boolean' || type === 'Boolean') {
      return '<select data-name="' + name + '" data-type="bool"><option value="">请选择</option><option value="true"' + (v === true ? ' selected' : '') + '>是</option><option value="false"' + (v === false ? ' selected' : '') + '>否</option></select>';
    }
    if (type === 'LocalDate') return '<input type="date" data-name="' + name + '" data-type="text" value="' + esc(String(v).slice(0, 10)) + '">';
    if (type === 'LocalDateTime') return '<input type="datetime-local" data-name="' + name + '" data-type="text" value="' + esc(String(v).replace(' ', 'T').slice(0, 16)) + '">';
    if (['Integer', 'Long', 'BigDecimal', 'Double', 'Float'].includes(type)) return '<input type="number" step="any" data-name="' + name + '" data-type="' + type + '" value="' + esc(v) + '">';
    if (TEXTAREA.includes(name)) return '<textarea data-name="' + name + '" data-type="text">' + esc(v) + '</textarea>';
    return '<input data-name="' + name + '" data-type="text" value="' + esc(v) + '">';
  }

  function openForm(key, record) {
    const meta = state.schema[key];
    const fields = orderedFields(key, meta).filter((n) => !['passwordHash', 'readFlag', 'readAt'].includes(n));
    const metaByName = {};
    meta.fields.forEach((f) => { metaByName[f.name] = f; });
    const defs = DEFAULTS[key] || {};
    const html = fields.map((n) => {
      const f = metaByName[n];
      if (!f) return '';
      const value = record ? record[n] : defs[n];
      const wide = TEXTAREA.includes(n) || ['content', 'description', 'planContent', 'safetyPlan'].includes(n);
      return '<div class="field' + (wide ? ' full' : '') + '"><label>' + esc(labelOf(n)) + '</label>' + fieldControl(key, f, value) + '</div>';
    }).join('');
    const m = openModal({
      title: (record ? '编辑' : '新建') + meta.label,
      body: '<form id="entity-form" class="form-grid">' + html + '</form>',
      footer: '<button class="btn" data-close>取消</button><button class="btn btn-primary" data-save>保存</button>',
      wide: true
    });

    m.wrap.querySelector('[data-save]').addEventListener('click', async () => {
      const form = m.wrap.querySelector('#entity-form');
      const values = {};
      form.querySelectorAll('[data-name]').forEach((el) => {
        const name = el.dataset.name;
        const t = el.dataset.type;
        let v = el.value;
        if (t === 'bool') { values[name] = v === '' ? null : v === 'true'; return; }
        if (v === '') { values[name] = null; return; }
        if (['Integer', 'Long', 'BigDecimal', 'Double', 'Float'].includes(t)) values[name] = Number(v);
        else values[name] = v;
      });
      try {
        if (record) {
          const payload = { ...record, ...values };
          delete payload.id; delete payload.createdAt; delete payload.updatedAt; delete payload.createdBy;
          await api('/api/crud/' + key + '/' + record.id, { method: 'PUT', body: payload });
        } else {
          await api('/api/crud/' + key, { method: 'POST', body: values });
        }
        toast('保存成功', 'ok');
        m.close();
        if (state.current && state.current.key === key) loadTable(state.current);
      } catch (e) { toast(e.message, 'err'); }
    });
  }

  // ------------------------------------------------------------------ special workflows
  const EXTRAS = {
    applications: [{
      act: 'review', label: '审核',
      show: (r) => r.status === 'SUBMITTED' || r.status === 'INTERVIEW',
      run: (row) => {
        dialogForm('入会申请审核 · ' + row.applicantName,
          '<div class="field"><label>审核结果</label><select data-name="decision"><option value="APPROVED">通过</option><option value="REJECTED">不通过</option></select></div>' +
          '<div class="field"><label>面试评分</label><input type="number" data-name="interviewScore" min="0" max="100" value="80"></div>' +
          '<div class="field full"><label>面试记录</label><textarea data-name="interviewNote"></textarea></div>' +
          '<div class="field full"><label>结果说明</label><textarea data-name="resultNote"></textarea></div>',
          async (v) => {
            await api('/api/member-flow/applications/' + row.id + '/review', { method: 'POST', body: { decision: v.decision, interviewScore: v.interviewScore ? Number(v.interviewScore) : null, interviewNote: v.interviewNote, resultNote: v.resultNote } });
            toast('审核完成', 'ok'); loadTable(state.current);
          });
      }
    }],
    members: [{
      act: 'transfer', label: '转部',
      show: () => true,
      run: (row) => {
        loadRefs(['departments']).then(() => {
          const opts = (state.refs.departments || []).map((d) => '<option value="' + d.id + '">' + esc(d.name) + '</option>').join('');
          dialogForm('会员转部 · ' + row.name,
            '<div class="field"><label>目标部门</label><select data-name="departmentId">' + opts + '</select></div>' +
            '<div class="field"><label>调整原因</label><input data-name="reason" value="组织调整"></div>',
            async (v) => {
              await api('/api/member-flow/members/' + row.id + '/transfer', { method: 'POST', body: { departmentId: Number(v.departmentId), reason: v.reason } });
              toast('已转部', 'ok'); loadTable(state.current);
            });
        });
      }
    }],
    finances: [{
      act: 'approve', label: '审批',
      show: (r) => r.approvalStatus === 'PENDING' || r.approvalStatus === 'PARTIAL',
      run: (row) => {
        const amount = Number(row.amount || 0);
        dialogForm('财务审批 · ¥' + amount.toFixed(2),
          '<p class="muted" style="grid-column:1/-1">单笔超过 500 元需会长与指导老师双审批；当前状态：' + esc(enumLabel('finances', 'approvalStatus', row.approvalStatus)) + '</p>' +
          '<div class="field"><label>审批环节</label><select data-name="step"><option value="PRESIDENT">会长审批</option><option value="ADVISOR">指导老师审批</option><option value="FINANCE">财务复核</option><option value="REJECT">驳回</option></select></div>' +
          '<div class="field full"><label>审批意见</label><input data-name="comment" placeholder="可填写审批说明"></div>',
          async (v) => {
            await api('/api/finance/' + row.id + '/approve', { method: 'POST', body: { step: v.step, comment: v.comment } });
            toast('审批已提交', 'ok'); loadTable(state.current);
          });
      }
    }, {
      act: 'publicize', label: '公示', show: (r) => r.approvalStatus === 'APPROVED',
      run: async (row) => {
        if (!(await confirmDialog('财务公示', '确认将该笔收支公示 5 个工作日？'))) return;
        try { await api('/api/finance/' + row.id + '/publicize', { method: 'POST' }); toast('已公示', 'ok'); loadTable(state.current); }
        catch (e) { toast(e.message, 'err'); }
      }
    }],
    activities: [{
      act: 'submit', label: '提交审批', show: (r) => r.status === 'DRAFT',
      run: async (row) => { try { await api('/api/activities/' + row.id + '/submit', { method: 'POST' }); toast('已提交审批', 'ok'); loadTable(state.current); } catch (e) { toast(e.message, 'err'); } }
    }, {
      act: 'approve', label: '审批', show: (r) => r.status === 'PENDING',
      run: (row) => {
        dialogForm('活动审批 · ' + row.title,
          '<div class="field"><label>审批结果</label><select data-name="decision"><option value="APPROVED">通过</option><option value="REJECTED">驳回</option></select></div>' +
          '<div class="field full"><label>审批意见</label><textarea data-name="approvalNote"></textarea></div>',
          async (v) => { await api('/api/activities/' + row.id + '/approve', { method: 'POST', body: v }); toast('已审批', 'ok'); loadTable(state.current); });
      }
    }, {
      act: 'finish', label: '结束活动', show: (r) => r.status === 'APPROVED',
      run: (row) => {
        dialogForm('活动总结 · ' + row.title,
          '<div class="field full"><label>活动总结（必填）</label><textarea data-name="summary" required></textarea></div>' +
          '<div class="field full"><label>反馈</label><textarea data-name="feedback"></textarea></div>',
          async (v) => { await api('/api/activities/' + row.id + '/finish', { method: 'POST', body: { summary: v.summary, feedback: v.feedback } }); toast('活动已结束', 'ok'); loadTable(state.current); });
      }
    }],
    announcements: [{
      act: 'publish', label: '发布', show: (r) => r.status !== 'PUBLISHED',
      run: async (row) => { try { await api('/api/announcements/' + row.id + '/publish', { method: 'POST' }); toast('已发布', 'ok'); loadTable(state.current); } catch (e) { toast(e.message, 'err'); } }
    }, {
      act: 'pin', label: '置顶', show: () => true,
      run: async (row) => { try { await api('/api/announcements/' + row.id + '/pin', { method: 'POST' }); toast('已切换置顶', 'ok'); loadTable(state.current); } catch (e) { toast(e.message, 'err'); } }
    }],
    'contest-registrations': [{
      act: 'review', label: '审核', show: (r) => r.status === 'PENDING',
      run: (row) => {
        dialogForm('报名审核 · ' + (row.memberName || row.teamName || ''),
          '<div class="field"><label>审核结果</label><select data-name="decision"><option value="APPROVED">通过</option><option value="REJECTED">驳回</option></select></div>' +
          '<div class="field full"><label>备注</label><input data-name="note"></div>',
          async (v) => { await api('/api/contests/registrations/' + row.id + '/review', { method: 'POST', body: v }); toast('已审核', 'ok'); loadTable(state.current); });
      }
    }],
    teams: [{
      act: 'publish', label: '公示', show: (r) => !r.published,
      run: async (row) => {
        try { await api('/api/teams/' + row.id + '/publish', { method: 'POST' }); toast('队伍已公示', 'ok'); loadTable(state.current); }
        catch (e) { toast(e.message, 'err'); }
      }
    }],
    'training-tasks': [{
      act: 'checkin', label: '打卡',
      run: (row) => {
        dialogForm('训练打卡 · ' + row.title,
          '<div class="field"><label>状态</label><select data-name="status"><option value="DONE">已完成</option><option value="LEAVE">请假</option><option value="MISSED">缺勤</option></select></div>' +
          '<div class="field"><label>训练时长（分钟）</label><input type="number" data-name="durationMinutes" value="120"></div>' +
          '<div class="field"><label>完成题数</label><input type="number" data-name="problemsSolved" value="0"></div>' +
          '<div class="field full"><label>请假原因（请假时必填）</label><input data-name="leaveReason"></div>' +
          '<div class="field full"><label>备注</label><input data-name="note"></div>',
          async (v) => {
            await api('/api/training/tasks/' + row.id + '/checkin', { method: 'POST', body: { status: v.status, durationMinutes: Number(v.durationMinutes || 0), problemsSolved: Number(v.problemsSolved || 0), leaveReason: v.leaveReason, note: v.note } });
            toast('打卡成功', 'ok'); loadTable(state.current);
          });
      }
    }],
    elections: [{
      act: 'start', label: '启动', show: (r) => r.status === 'DRAFT',
      run: async (row) => { try { await api('/api/elections/' + row.id + '/start', { method: 'POST', body: { days: 7 } }); toast('选举已启动', 'ok'); loadTable(state.current); } catch (e) { toast(e.message, 'err'); } }
    }, {
      act: 'tally', label: '计票', show: (r) => r.status === 'RUNNING',
      run: async (row) => {
        if (!(await confirmDialog('计票确认', '确认结束投票并统计结果？'))) return;
        try { const d = await api('/api/elections/' + row.id + '/tally', { method: 'POST' }); toast('计票完成，当选 ' + (d.winners ? d.winners.length : 0) + ' 人', 'ok'); loadTable(state.current); }
        catch (e) { toast(e.message, 'err'); }
      }
    }]
  };

  function xcpcCompute() {
    dialogForm('计算 XCPC 赛季排名',
      '<div class="field"><label>赛季</label><input data-name="season" placeholder="如 2026-2027" value="' + new Date().getFullYear() + '-' + (new Date().getFullYear() + 1) + '"></div>' +
      '<p class="muted full" style="grid-column:1/-1">规则：两场 ICPC 网络预选赛交叉排序取均值，再与 CCPC 排名加权（2:1）得出综合排名。</p>',
      async (v) => { await api('/api/contests/xcpc-ranking/' + encodeURIComponent(v.season) + '/compute', { method: 'POST' }); toast('排名已计算', 'ok'); loadTable(state.current); });
  }

  function xcpcAssign() {
    dialogForm('分配 XCPC 赛站名额',
      '<div class="field"><label>赛季</label><input data-name="season" value="' + new Date().getFullYear() + '-' + (new Date().getFullYear() + 1) + '"></div>' +
      '<div class="field"><label>名额数量</label><input type="number" data-name="quota" value="3" min="1"></div>',
      async (v) => { await api('/api/contests/xcpc-ranking/' + encodeURIComponent(v.season) + '/assign?quota=' + Number(v.quota), { method: 'POST' }); toast('名额已分配', 'ok'); loadTable(state.current); });
  }

  async function financeSummary() {
    const y = new Date().getFullYear();
    const semester = (new Date().getMonth() + 1 >= 9 ? y : y - 1) + '-' + (new Date().getMonth() + 1 >= 9 ? y + 1 : y) + '-1';
    try {
      const d = await api('/api/finance/semester/' + semester);
      const cats = Object.keys(d.categories || {}).map((k) => '<div class="detail-row"><span class="k">' + esc(k) + '</span><span class="v">¥' + Number(d.categories[k]).toFixed(2) + '</span></div>').join('');
      openModal({
        title: '学期财务汇总 · ' + semester,
        body: '<div class="grid grid-3"><div class="card card-pad"><div class="muted">收入</div><h3>¥' + Number(d.income || 0).toFixed(2) + '</h3></div>' +
          '<div class="card card-pad"><div class="muted">支出</div><h3>¥' + Number(d.expense || 0).toFixed(2) + '</h3></div>' +
          '<div class="card card-pad"><div class="muted">结余</div><h3>¥' + Number(d.balance || 0).toFixed(2) + '</h3></div></div>' +
          '<h4 style="margin:18px 0 6px">分类统计</h4><div class="detail-grid">' + (cats || '<div class="muted">暂无数据</div>') + '</div>'
      });
    } catch (e) { toast(e.message, 'err'); }
  }

  // ------------------------------------------------------------------ my training
  async function renderMyTraining() {
    const stats = await api('/api/training/my-stats');
    const tasks = await api('/api/training/my-tasks');
    const week = stats.weeklyMinutes || {};
    const weekKeys = Object.keys(week);
    const max = Math.max(1, ...weekKeys.map((k) => week[k]));
    const rows = (tasks || []).map((t) => {
      const task = t.task || {};
      const checkin = t.checkin;
      const status = checkin ? '<span class="chip ' + chipClass(checkin.status) + '">' + esc(enumLabel('checkins', 'status', checkin.status)) + '</span>' : '<span class="chip amber">待打卡</span>';
      return '<tr><td>' + esc(task.title || '') + '</td><td>' + esc(task.type || '') + '</td><td>' + fmt(task.deadline) + '</td><td>' + status + '</td>' +
        '<td>' + (checkin ? (checkin.durationMinutes || 0) + ' 分钟 / ' + (checkin.problemsSolved || 0) + ' 题' : '—') + '</td>' +
        '<td>' + (checkin ? '' : '<button class="btn btn-sm btn-primary" data-task="' + task.id + '">打卡</button>') + '</td></tr>';
    }).join('');

    $('#content').innerHTML =
      '<div class="page-head"><div><h2>我的训练</h2><p>查看训练任务、完成打卡并跟踪个人训练数据</p></div></div>' +
      '<div class="grid grid-4">' +
      statCard('完成任务', stats.completedTasks, '累计 ' + stats.totalHours + ' 小时', '') +
      statCard('累计时长', stats.totalMinutes + ' 分钟', '本周 ' + weekKeys.reduce((a, k) => a + week[k], 0) + ' 分钟', 'teal') +
      statCard('出勤率', stats.attendanceRate + '%', '出勤 ' + stats.attendancePresent + ' / ' + stats.attendanceTotal + ' 次', 'violet') +
      statCard('训练任务', (tasks || []).length, '待打卡 ' + (tasks || []).filter((t) => !t.checkin).length + ' 项', 'amber') +
      '</div>' +
      '<div class="grid grid-2" style="margin-top:16px">' +
      '<div class="card"><div class="toolbar"><strong>我的训练任务</strong></div><div class="table-wrap"><table><thead><tr><th>任务</th><th>类型</th><th>截止</th><th>状态</th><th>记录</th><th>操作</th></tr></thead><tbody>' + (rows || '<tr><td colspan="6" class="empty">暂无任务</td></tr>') + '</tbody></table></div></div>' +
      '<div class="card card-pad"><div class="section-title"><h3>每周训练时长</h3></div><div class="bars">' +
      (weekKeys.length ? weekKeys.map((k) => barRow(k, week[k], max, week[k] + ' 分钟', 'teal')).join('') : '<div class="muted">暂无数据</div>') +
      '</div></div></div>';

    document.querySelectorAll('[data-task]').forEach((b) => {
      b.addEventListener('click', () => {
        const taskId = Number(b.dataset.task);
        dialogForm('训练打卡',
          '<div class="field"><label>状态</label><select data-name="status"><option value="DONE">已完成</option><option value="LEAVE">请假</option><option value="MISSED">缺勤</option></select></div>' +
          '<div class="field"><label>训练时长（分钟）</label><input type="number" data-name="durationMinutes" value="120"></div>' +
          '<div class="field"><label>完成题数</label><input type="number" data-name="problemsSolved" value="0"></div>' +
          '<div class="field full"><label>请假原因（请假时必填）</label><input data-name="leaveReason"></div>' +
          '<div class="field full"><label>备注</label><input data-name="note"></div>',
          async (v) => {
            await api('/api/training/tasks/' + taskId + '/checkin', { method: 'POST', body: { status: v.status, durationMinutes: Number(v.durationMinutes || 0), problemsSolved: Number(v.problemsSolved || 0), leaveReason: v.leaveReason, note: v.note } });
            toast('打卡成功', 'ok'); renderMyTraining();
          });
      });
    });
  }

  // ------------------------------------------------------------------ reports
  async function renderReports() {
    const o = await api('/api/reports/overview');
    const reports = [
      ['members', '会员档案报表', '会员基本信息、类型与考核状态', '👥'],
      ['finance', '财务收支报表', '收支明细、审批状态与学期汇总', '💰'],
      ['training', '训练统计报表', '任务完成、训练时长与打卡记录', '🏃'],
      ['contests', '竞赛成绩报表', '参赛记录、排名与获奖情况', '🏆'],
      ['teams', '队伍信息报表', '队伍构成、能力评估与公示状态', '🤝'],
      ['attendance', '考勤统计报表', '出勤、缺勤与请假记录', '✅']
    ];
    $('#content').innerHTML =
      '<div class="page-head"><div><h2>统计报表</h2><p>一键导出 Excel 报表，用于学期总结、财务公示与赛事归档</p></div></div>' +
      '<div class="grid grid-4">' +
      statCard('会员总数', o.members, '在册 ' + o.activeMembers + ' 人', '') +
      statCard('财务结余', '¥' + Number(o.balance || 0).toFixed(2), '收入 ¥' + Number(o.income || 0).toFixed(0) + ' / 支出 ¥' + Number(o.expense || 0).toFixed(0), 'teal') +
      statCard('队伍数量', o.teams, '竞赛成绩 ' + o.contests + ' 条', 'violet') +
      statCard('训练打卡', o.checkins, '累计记录', 'amber') +
      '</div>' +
      '<div class="grid grid-3" style="margin-top:16px">' +
      reports.map((r) => '<div class="card card-pad" style="display:flex;flex-direction:column;gap:8px">' +
        '<div style="font-size:26px">' + r[3] + '</div><strong>' + r[1] + '</strong>' +
        '<span class="muted" style="font-size:12.5px">' + r[2] + '</span>' +
        '<button class="btn btn-primary btn-sm" style="align-self:flex-start;margin-top:6px" data-export="' + r[0] + '">导出 Excel</button></div>').join('') +
      '</div>';
    document.querySelectorAll('[data-export]').forEach((b) => {
      b.addEventListener('click', () => {
        const url = '/api/reports/export?type=' + b.dataset.export;
        window.open(url, '_blank');
        toast('正在生成报表…', 'ok');
      });
    });
  }

  // ------------------------------------------------------------------ messages
  async function renderMessages() {
    const list = await api('/api/notifications');
    const items = list || [];
    $('#content').innerHTML =
      '<div class="page-head"><div><h2>消息中心</h2><p>公告定向推送与业务待办提醒</p></div>' +
      '<div class="page-actions"><button class="btn" id="read-all">全部标为已读</button></div></div>' +
      '<div class="card">' + (items.length ? items.map((n) => '<div class="msg ' + (n.readFlag ? '' : 'unread') + '" style="padding:14px 18px">' +
        '<div class="msg-title">' + esc(n.title) + '</div><div class="msg-content">' + esc(n.content || '') + '</div>' +
        '<div class="msg-time">' + (n.createdAt ? String(n.createdAt).slice(0, 16).replace('T', ' ') : '') + ' · ' + esc(n.recipientName || '') + '</div></div>').join('') : '<div class="empty">暂无消息</div>') + '</div>';
    $('#read-all').addEventListener('click', async () => {
      try { await api('/api/notifications/read-all', { method: 'POST' }); toast('已全部标为已读', 'ok'); refreshUnread(); renderMessages(); }
      catch (e) { toast(e.message, 'err'); }
    });
  }

  // ------------------------------------------------------------------ system users
  async function renderSystemUsers() {
    if (!canRead('SYSTEM')) throw new Error('无权访问系统管理');
    $('#content').innerHTML =
      '<div class="page-head"><div><h2>账号管理</h2><p>系统账号、角色分配与启停控制</p></div><div class="page-actions"><button class="btn btn-primary" id="new-user">＋ 新建账号</button></div></div>' +
      '<div class="card"><div class="toolbar"><div class="search"><span>🔍</span><input id="user-kw" placeholder="搜索账号 / 姓名"></div>' +
      '<select id="user-role-filter" style="padding:8px 10px;border:1px solid var(--line);border-radius:10px;background:#fbfcff"><option value="">全部角色</option></select>' +
      '<button class="btn" id="user-search">查询</button></div><div class="table-wrap" id="user-table"></div>' +
      '<div class="pager"><span id="user-info"></span><span class="pager-btns"><button class="btn btn-sm" id="user-prev">上一页</button><button class="btn btn-sm" id="user-next">下一页</button></span></div></div>';
    const roles = ['ADMIN', 'PRESIDENT', 'VICE_PRESIDENT', 'MINISTER', 'DEPUTY_MINISTER', 'STAFF', 'LAB_MEMBER', 'MEMBER', 'OBSERVER', 'ADVISOR'];
    $('#user-role-filter').innerHTML = '<option value="">全部角色</option>' + roles.map((r) => '<option value="' + r + '">' + esc(roleLabel(r)) + '</option>').join('');
    const ctx = { page: 1, keyword: '', role: '' };
    const load = async () => {
      const params = new URLSearchParams({ page: String(ctx.page), size: '15' });
      if (ctx.keyword) params.set('keyword', ctx.keyword);
      if (ctx.role) params.set('role', ctx.role);
      const d = await api('/api/system/users?' + params.toString());
      const items = d.items || [];
      ctx.total = d.total;
      $('#user-table').innerHTML = '<table><thead><tr><th>账号</th><th>姓名</th><th>角色</th><th>会员 ID</th><th>手机号</th><th>状态</th><th>最近登录</th><th>操作</th></tr></thead><tbody>' +
        items.map((u) => '<tr><td>' + esc(u.username) + '</td><td>' + esc(u.realName) + '</td><td>' + esc(u.roleLabel) + '</td><td>' + fmt(u.memberId) + '</td><td>' + fmt(u.phone) + '</td>' +
          '<td><span class="chip ' + (u.status === 'ACTIVE' ? 'green' : 'red') + '">' + (u.status === 'ACTIVE' ? '正常' : '禁用') + '</span></td>' +
          '<td>' + (u.lastLoginAt ? String(u.lastLoginAt).slice(0, 16).replace('T', ' ') : '—') + '</td>' +
          '<td><div class="row-actions"><button class="btn btn-sm" data-u="edit" data-id="' + u.id + '">编辑</button>' +
          '<button class="btn btn-sm" data-u="pwd" data-id="' + u.id + '">重置密码</button>' +
          '<button class="btn btn-sm ' + (u.status === 'ACTIVE' ? 'btn-danger' : '') + '" data-u="toggle" data-id="' + u.id + '">' + (u.status === 'ACTIVE' ? '禁用' : '启用') + '</button></div></td></tr>').join('') +
        '</tbody></table>';
      $('#user-info').textContent = '共 ' + d.total + ' 个账号';
      $('#user-table').querySelector('tbody').addEventListener('click', async (e) => {
        const b = e.target.closest('button[data-u]');
        if (!b) return;
        const u = items.find((x) => x.id === Number(b.dataset.id));
        if (!u) return;
        if (b.dataset.u === 'edit') userForm(u);
        else if (b.dataset.u === 'pwd') {
          if (await confirmDialog('重置密码', '将账号 <b>' + esc(u.username) + '</b> 的密码重置为 123456？')) {
            try { await api('/api/system/users/' + u.id + '/reset-password', { method: 'POST', body: {} }); toast('密码已重置为 123456', 'ok'); }
            catch (err) { toast(err.message, 'err'); }
          }
        } else if (b.dataset.u === 'toggle') {
          try { await api('/api/system/users/' + u.id + '/toggle', { method: 'POST' }); toast('状态已更新', 'ok'); load(); }
          catch (err) { toast(err.message, 'err'); }
        }
      });
    };
    $('#user-search').addEventListener('click', () => { ctx.page = 1; ctx.keyword = $('#user-kw').value.trim(); ctx.role = $('#user-role-filter').value; load(); });
    $('#user-kw').addEventListener('keydown', (e) => { if (e.key === 'Enter') { ctx.page = 1; ctx.keyword = $('#user-kw').value.trim(); ctx.role = $('#user-role-filter').value; load(); } });
    $('#user-prev').addEventListener('click', () => { if (ctx.page > 1) { ctx.page--; load(); } });
    $('#user-next').addEventListener('click', () => { if (ctx.page * 15 < ctx.total) { ctx.page++; load(); } });
    $('#new-user').addEventListener('click', () => userForm(null));
    await load();

    function userForm(u) {
      loadRefs(['members']).then(() => {
        const memberOpts = (state.refs.members || []).map((m) => '<option value="' + m.id + '"' + (u && u.memberId === m.id ? ' selected' : '') + '>' + esc(m.name + '（' + (m.studentNo || '') + '）') + '</option>').join('');
        dialogForm(u ? '编辑账号 · ' + u.username : '新建账号',
          '<div class="field"><label>账号</label><input data-name="username" value="' + esc(u ? u.username : '') + '" ' + (u ? 'disabled' : '') + '></div>' +
          '<div class="field"><label>姓名</label><input data-name="realName" value="' + esc(u ? u.realName : '') + '"></div>' +
          '<div class="field"><label>角色</label><select data-name="role">' + roles.map((r) => '<option value="' + r + '"' + (u && u.role === r ? ' selected' : '') + '>' + esc(roleLabel(r)) + '</option>').join('') + '</select></div>' +
          '<div class="field"><label>关联会员</label><select data-name="memberId"><option value="">不关联</option>' + memberOpts + '</select></div>' +
          '<div class="field"><label>手机号</label><input data-name="phone" value="' + esc(u ? (u.phone || '') : '') + '"></div>' +
          (u ? '' : '<div class="field"><label>初始密码</label><input data-name="password" value="123456"></div>'),
          async (v) => {
            const body = { username: v.username, realName: v.realName, role: v.role, memberId: v.memberId ? Number(v.memberId) : null, phone: v.phone };
            if (u) await api('/api/system/users/' + u.id, { method: 'PUT', body });
            else { body.password = v.password || '123456'; await api('/api/system/users', { method: 'POST', body }); }
            toast('保存成功', 'ok'); load();
          });
      });
    }
  }

  const ROLE_LABELS = {
    ADMIN: '系统管理员', PRESIDENT: '会长', VICE_PRESIDENT: '副会长', MINISTER: '部长',
    DEPUTY_MINISTER: '副部长', STAFF: '干事', LAB_MEMBER: '竞赛实验室成员', MEMBER: '正式会员',
    OBSERVER: '观察会员', ADVISOR: '指导老师'
  };
  const roleLabel = (r) => ROLE_LABELS[r] || r;

  // ------------------------------------------------------------------ drawer / bell
  async function openDrawer() {
    const drawer = $('#drawer');
    drawer.classList.remove('hidden');
    $('#drawer-body').innerHTML = '<div class="muted">加载中…</div>';
    try {
      const list = await api('/api/notifications');
      $('#drawer-body').innerHTML = (list && list.length) ? list.map((n) => '<div class="msg ' + (n.readFlag ? '' : 'unread') + '">' +
        '<div class="msg-title">' + esc(n.title) + '</div><div class="msg-content">' + esc(n.content || '') + '</div>' +
        '<div class="msg-time">' + (n.createdAt ? String(n.createdAt).slice(0, 16).replace('T', ' ') : '') + '</div></div>').join('')
        : '<div class="empty">暂无消息</div>';
    } catch (e) { $('#drawer-body').innerHTML = '<div class="form-error">' + esc(e.message) + '</div>'; }
  }

  // ------------------------------------------------------------------ boot
  document.addEventListener('DOMContentLoaded', async () => {
    bindLogin();
    $('#btn-logout').addEventListener('click', async () => {
      try { await api('/api/auth/logout', { method: 'POST' }); } catch (e) { /* ignore */ }
      showLogin();
    });
    $('#btn-bell').addEventListener('click', openDrawer);
    $('#drawer-close').addEventListener('click', () => $('#drawer').classList.add('hidden'));
    $('#btn-refresh').addEventListener('click', () => route());
    document.addEventListener('keydown', (e) => { if (e.key === 'Escape') { $('#modal-root').innerHTML = ''; $('#drawer').classList.add('hidden'); } });

    try {
      const res = await fetch('/api/auth/me', { credentials: 'same-origin' });
      if (res.ok) {
        const body = await res.json();
        if (body.code === 0 && body.data) enterShell(body.data);
        else showLogin();
      } else showLogin();
    } catch (e) { showLogin(); }
  });
})();
