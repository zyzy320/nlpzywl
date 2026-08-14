<template>
  <div class="evolution-page">
    <CandidateNavbar />
    <main>
      <header class="hero">
        <div>
          <span>JOB CAPABILITY EVOLUTION</span>
          <h1>既有岗位能力变化</h1>
          <p>比较同一岗位不同时间的职责与技能要求，看见职业能力正在发生的变化。</p>
        </div>
        <div class="demo-badge"><i class="fas fa-flask"></i> 能力变化演示数据</div>
      </header>

      <section class="control-panel">
        <label>分析当前岗位<el-select v-model="jobId" filterable @change="resetVersions"><el-option v-for="job in jobs" :key="job.id" :label="job.name" :value="job.id" /></el-select></label>
        <div class="auto-compare"><i class="fas fa-wand-magic-sparkles"></i><span>系统自动比较</span><b>{{ fromLabel }} → {{ targetVersion?.label || '当前' }}</b></div>
        <div class="job-meta"><b>{{ currentJob.industry }}</b><small>{{ targetVersion?.evidenceCount || 0 }} 条证据支撑当前版本</small></div>
      </section>

      <section class="overview-layout">
        <article class="graph-card">
          <header><div><span>CAPABILITY EVOLUTION TRACK</span><h2>{{ currentJob.name }} 的能力板块演化</h2><p>K-Means将相近技能归入能力板块，再比较各板块在不同阶段的需求变化。</p></div><div class="board-hint"><i class="fas fa-arrow-right-long"></i> 从历史走向未来</div></header>
          <div class="state-track">
            <div class="stage-card past">
              <div class="stage-icon"><i class="fas fa-clock-rotate-left"></i></div>
              <div class="stage-copy"><small>PAST · 过去</small><b>{{ fromLabel }}</b><em>历史招聘能力画像</em></div>
              <span class="stage-tag">真实数据</span>
            </div>
            <div class="stage-arrow"><i class="fas fa-arrow-right"></i><small>能力变化</small></div>
            <div class="stage-card current">
              <div class="stage-icon"><i class="fas fa-briefcase"></i></div>
              <div class="stage-copy"><small>PRESENT · 现在</small><b>{{ targetVersion?.label || '最新证据' }}</b><em>{{ targetVersion?.evidenceCount || 0 }} 条岗位证据</em></div>
              <span class="stage-tag">当前画像</span>
            </div>
            <div class="stage-arrow future-arrow"><i class="fas fa-arrow-right"></i><small>趋势推演</small></div>
            <button class="stage-card forecast forecast-entry" @click="openPrediction">
              <div class="stage-icon"><i class="fas fa-arrow-trend-up"></i></div>
              <div class="stage-copy"><small>FORECAST · 未来</small><b>能力趋势预测</b><em>根据真实证据推演</em></div>
              <span class="stage-tag">非采集事实</span>
              <i class="entry-arrow fas fa-arrow-down"></i>
            </button>
          </div>
          <div class="summary-strip">
            <button class="all" :class="{ active: activeFilter === 'all' }" @click="activeFilter = 'all'"><i class="fas fa-layer-group"></i><span>全部变化</span><strong>{{ changes.length }}</strong></button>
            <button v-for="card in summaryCards" :key="card.type" :class="[card.type, { active: activeFilter === card.type }]" @click="activeFilter = activeFilter === card.type ? 'all' : card.type"><i :class="card.icon"></i><span>{{ card.label }}</span><strong>{{ card.count }}</strong></button>
          </div>
          <div v-if="evolutionRows.length" class="hybrid-board">
            <header class="hybrid-heading"><div><span>CAPABILITY EVOLUTION</span><h3>岗位能力演化总览</h3><small>曲线展示板块演化，阶段球用于查看当期具体技能</small></div><div class="orbit-key"><span><i></i>真实变化</span><span><i class="forecast"></i>未来预测</span></div></header>
            <div class="hybrid-canvas" @click="clearBlockSelection">
              <nav class="fixed-stages"><button v-for="stage in fixedTimelineStages" :key="stage.key" :class="[stage.key, { active: selectedForestPeriod === stage.key }]" @click.stop="selectForestPeriod(stage.key)"><small>{{ stage.kicker }}</small><b>{{ stage.label }}</b><em>{{ stage.note }}</em></button></nav>
              <svg class="evolution-curves" viewBox="0 0 1200 500" preserveAspectRatio="none" aria-label="能力板块时间演化曲线">
                <g v-for="line in hybridEvolutionLines" :key="line.id" class="curve-row" :class="[line.changeType, { selected: selectedBlock?.id === line.block.id, dimmed: selectedBlock && selectedBlock.id !== line.block.id }]" @click.stop="openBlock(line.block)">
                  <text class="curve-name" x="22" :y="line.labelY">{{ line.block.name }}</text>
                  <path v-if="line.factPath" class="fact-line" :d="line.factPath" />
                  <path v-if="line.forecastPath" class="forecast-line" :d="line.forecastPath" />
                  <g v-for="point in line.points" :key="point.period" v-show="point.visible" class="curve-point" :class="point.period"><circle :cx="point.x" :cy="point.y" r="7"/><text :x="point.x" :y="point.y - 13" text-anchor="middle">{{ point.score }}</text></g>
                </g>
                <line class="stage-guide" :x1="selectedStageX" y1="64" :x2="selectedStageX" y2="475" />
              </svg>
              <button v-for="stage in fixedTimelineStages" :key="`anchor-${stage.key}`" class="stage-anchor-ball" :class="[stage.key, { active: selectedForestPeriod === stage.key }]" :style="{ left: `${stage.key === 'history' ? 16 : stage.key === 'current' ? 50 : 84}%` }" @click.stop="selectForestPeriod(stage.key)"><i :class="stage.icon"></i><small>{{ stage.label }}</small></button>
              <button class="stage-lens" :class="selectedForestPeriod" :style="{ left: `${selectedStagePercent}%` }" @click.stop><span><i :class="selectedOrbitStage.icon"></i></span><b>{{ currentJob.name }}</b><strong>{{ selectedOrbitStage.profile }}</strong><small>{{ selectedOrbitStage.note }}</small></button>
              <div class="lens-skills"><button v-for="skill in lensSkillNodes" :key="`${selectedForestPeriod}-${skill.skill}`" :class="skill.state" :style="skill.lensStyle" @click.stop="openEvidence(skill)"><i>{{ skill.trendText }}</i><b>{{ skill.skill }}</b></button></div>
            </div>
            <div class="skill-change-strip hybrid-skill-strip"><div v-for="group in visibleSkillChangeGroups" :key="group.type" :class="group.type"><header><i>{{ group.symbol }}</i><span><b>{{ group.label }}</b><small>{{ group.skills.length }} 项</small></span></header><div><button v-for="skill in group.skills.slice(0, 6)" :key="skill.skill" @click="openEvidence(skill)">{{ group.symbol }} {{ skill.skill }}</button><em v-if="group.skills.length > 6">+{{ group.skills.length - 6 }}</em></div></div></div>
          </div><el-empty v-else :description="availabilityMessage" />
          <div class="board-legend orbit-legend"><span><i class="appeared"></i>新增或增强</span><span><i class="stable"></i>持续维持</span><span><i class="disappeared"></i>减少或消失</span><span><i class="forecast"></i>虚线表示未来预测</span><em>时间位置固定，点击阶段移动能力放大球</em></div>
          <Transition name="block-detail">
            <section v-if="selectedBlock" class="capability-detail">
              <header><div><span>K-MEANS CAPABILITY BLOCK</span><h3>{{ selectedBlock.skill }}</h3><p>该板块将语义接近、使用场景相似的技能归为一组，具体技能仍完整保留。</p></div><div class="block-score"><small>板块趋势</small><b>{{ typeLabel(selectedBlock.type) }}</b></div><button @click="selectedBlock = null"><i class="fas fa-xmark"></i></button></header>
              <div class="block-skills">
                <button v-for="skill in selectedBlock.skills" :key="skill.skill" @click="openEvidence(skill)">
                  <span><b>{{ skill.skill }}</b><small>{{ skill.note }}</small></span>
                  <em>{{ scoreText(skill.from) }} <i class="fas fa-arrow-right"></i> {{ scoreText(skill.to) }}</em>
                  <strong :class="skill.type">{{ typeLabel(skill.type) }}</strong>
                  <i class="fas fa-chevron-right"></i>
                </button>
              </div>
            </section>
          </Transition>
        </article>
      </section>

      <section class="insight-grid">
        <article class="impact-card">
          <div class="impact-copy"><span>PERSONAL IMPACT</span><h2>岗位升级后，我还差什么</h2><p>云原生要求提高，当前画像与最新版本的匹配度下降了 <b>8%</b>。</p></div>
          <div class="impact-scores"><div><small>历史版本</small><b>86%</b></div><span class="score-change"><i class="fas fa-arrow-down"></i> 8%</span><div class="current"><small>最新版本</small><b>78%</b></div></div>
          <div class="gap"><small>优先补齐 2 项能力</small><span>Kubernetes</span><span>云原生监控</span><button><i class="fas fa-arrow-right"></i> 查看学习建议</button></div>
        </article>
        <article class="story-card">
          <header><div><span>CHANGE STORY</span><h2>这几个月发生了什么</h2></div><p>Java 岗位正从传统业务开发向云原生、分布式治理和智能研发协作演进。</p></header>
          <ul><li><i class="fas fa-cloud"></i><div><b>云原生成为基础能力</b><span>Kubernetes 与 Docker 从环境经验逐步进入核心要求。</span></div></li><li><i class="fas fa-layer-group"></i><div><b>架构能力权重提升</b><span>微服务与 Spring Cloud 的重要性持续上升。</span></div></li><li><i class="fas fa-wand-magic-sparkles"></i><div><b>AI 工具进入研发流程</b><span>越来越多岗位开始关注 AI 辅助编码与智能调试。</span></div></li></ul>
        </article>
      </section>

      <section ref="predictionSection" class="prediction-card" :class="{ focused: predictionFocused }">
        <header class="prediction-header">
          <div><span>PREDICTION ANALYSIS</span><h2>新兴岗位发现与未来趋势</h2><p>区分已经由真实招聘数据发现的新兴岗位，与基于证据变化推演的未来趋势。</p></div>
          <div class="prediction-note"><i class="fas fa-circle-info"></i> 新兴岗位是市场事实，未来趋势是算法预测</div>
        </header>
        <div class="prediction-grid">
          <article class="forecast-panel">
            <div class="forecast-top"><span>FUTURE SIGNAL · 算法推演</span><em>基于真实招聘证据</em></div>
            <div class="forecast-hero"><div><small>{{ currentJob.name }} · 未来能力方向</small><h3>云原生 × 智能研发</h3><p>岗位能力正在从单一业务开发，向云原生交付、智能协作与稳定性治理融合。</p></div><strong><b>82</b><span>%</span><em>综合置信度</em></strong></div>
            <div class="trend-path">
              <div v-for="(item, index) in futureTrends" :key="item.name" class="trend-step"><span>{{ String(index + 1).padStart(2, '0') }}</span><i :class="item.icon"></i><div><b>{{ item.name }}</b><small>{{ item.reason }}</small></div><em>{{ item.confidence }}%</em></div>
            </div>
            <div class="forecast-footer"><span><i class="fas fa-shield-halved"></i> 预测不代表未来已经发生，所有结论均可追溯依据。</span><button>查看预测依据 <i class="fas fa-arrow-right"></i></button></div>
          </article>
          <article class="discovered-panel">
            <div class="discovery-heading"><div><small>MARKET DISCOVERY</small><h3>市场正在长出什么新岗位</h3><p>这些岗位已出现在真实招聘市场中，并完成聚类与合并。</p></div><span>{{ emergingJobs.length }}<small>个信号</small></span></div>
            <div class="emerging-list">
              <button v-for="(job, index) in emergingJobs" :key="job.name" class="emerging-item">
                <span class="discovery-index">0{{ index + 1 }}</span>
                <span class="job-content"><small>新兴度 {{ job.score }}</small><b>{{ job.name }}</b><em>{{ job.definition }}</em><i>{{ job.companies }} 家企业 · {{ job.evidence }} 条证据</i></span>
                <span class="item-arrow"><i class="fas fa-arrow-up-right"></i></span>
              </button>
            </div>
            <button class="text-action">探索全部新兴岗位 <i class="fas fa-arrow-right"></i></button>
          </article>
        </div>
      </section>

      <section class="table-card">
        <header><div><span>SKILL CHANGES</span><h2>技能变化明细</h2></div><div class="filters"><button v-for="type in filterTypes" :key="type.value" :class="{ active: activeFilter === type.value }" @click="activeFilter = type.value">{{ type.label }}</button></div></header>
        <div class="skill-table"><div class="table-head"><span>技能</span><span>旧版本</span><span>新版本</span><span>变化</span><span>证据</span></div><div v-for="item in filteredChanges" :key="item.skill" class="table-row"><b>{{ item.skill }}</b><span>{{ scoreText(item.from) }}</span><span>{{ scoreText(item.to) }}</span><em :class="item.type">{{ typeLabel(item.type) }}</em><button @click="openEvidence(item)">查看 {{ item.evidenceCount }} 条 <i class="fas fa-chevron-right"></i></button></div></div>
      </section>

    </main>

    <el-drawer v-model="drawerVisible" size="440px" :title="`${selectedSkill?.skill || ''} · 变化证据`">
      <div v-if="selectedSkill" class="drawer-content"><div class="drawer-summary"><em :class="selectedSkill.type">{{ typeLabel(selectedSkill.type) }}</em><p>{{ selectedSkill.note }}</p></div><article v-for="(evidence, index) in selectedEvidence" :key="index"><header><b>{{ evidence.company }}</b><span>{{ evidence.date }}</span></header><h3>{{ evidence.title }}</h3><p>{{ evidence.excerpt }}</p><small><i class="fas fa-link"></i> {{ evidence.source }}</small></article><el-empty v-if="!selectedEvidence.length" description="演示数据暂未配置证据详情" /></div>
    </el-drawer>
  </div>
</template>

<script setup>
import { computed, nextTick, ref, watch } from 'vue';
import CandidateNavbar from '@/components/CandidateNavbar.vue';
import { capabilityEvolutionJobs, evidenceSamples } from '@/mock/jobCapabilityEvolution';

const jobs = capabilityEvolutionJobs;
const jobId = ref(jobs[0].id);
const fromVersion = ref(jobs[0].versions[0].id);
const toVersion = ref(jobs[0].versions.at(-1).id);
const availabilityMessage = ref('正在积累足够的历史证据');
const activeFilter = ref('all');
const drawerVisible = ref(false);
const selectedSkill = ref(null);
const selectedBlock = ref(null);
const animationRun = ref(0);
const selectedForestPeriod = ref('current');
const graphMode = ref('change');
const predictionSection = ref(null);
const predictionFocused = ref(false);
const emergingJobs = [
  { name: 'AI Agent应用工程师', definition: '面向企业智能体、工具调用与工作流编排', companies: 19, evidence: 31, score: 88, icon: 'fas fa-robot' },
  { name: '大模型安全工程师', definition: '负责模型安全评测、内容治理与风险防护', companies: 12, evidence: 22, score: 81, icon: 'fas fa-shield-halved' },
  { name: '合成数据工程师', definition: '构建高质量训练数据与自动化数据生成流程', companies: 9, evidence: 16, score: 76, icon: 'fas fa-database' },
];
const futureTrends = [
  { name: 'Kubernetes继续必备化', reason: '企业覆盖和必备项比例持续增加', confidence: 86, icon: 'fas fa-cloud' },
  { name: 'AI辅助开发成为基础能力', reason: '研发提效相关要求连续出现', confidence: 79, icon: 'fas fa-wand-magic-sparkles' },
  { name: '可观测性要求上升', reason: '云原生岗位开始强调监控与故障治理', confidence: 73, icon: 'fas fa-chart-line' },
];
const filterTypes = [{ value: 'all', label: '全部变化' }, { value: 'added', label: '新增' }, { value: 'removed', label: '未再观察到' }, { value: 'promoted', label: '转为必备' }, { value: 'up', label: '重要性上升' }, { value: 'down', label: '重要性下降' }];
const currentJob = computed(() => jobs.find((job) => job.id === jobId.value) || jobs[0]);
const targetVersion = computed(() => currentJob.value.versions.find((version) => version.id === toVersion.value));
const fromLabel = computed(() => currentJob.value.versions.find((version) => version.id === fromVersion.value)?.label || '历史版本');
const changes = computed(() => currentJob.value.comparisons[`${fromVersion.value}:${toVersion.value}`] || []);
const filteredChanges = computed(() => activeFilter.value === 'all' ? changes.value : changes.value.filter((item) => item.type === activeFilter.value));
const capabilityBlocks = computed(() => {
  const definitions = [
    { id: 'cloud', name: '云原生交付', icon: 'fas fa-cloud', pattern: /kubernetes|docker|jenkins|ci\/cd|prometheus|云原生/i },
    { id: 'distributed', name: '分布式架构', icon: 'fas fa-diagram-project', pattern: /spring cloud|微服务|kafka|dubbo|rabbitmq/i },
    { id: 'data', name: '数据库与缓存', icon: 'fas fa-database', pattern: /mysql|sql|redis|mybatis|postgres|elasticsearch/i },
    { id: 'intelligent', name: '智能研发', icon: 'fas fa-wand-magic-sparkles', pattern: /ai|agent|rag|llm|智能|大模型/i },
    { id: 'traditional', name: '传统开发技术', icon: 'fas fa-code', pattern: /jsp|servlet|jquery/i },
  ];
  const grouped = new Map();
  for (const skill of filteredChanges.value) {
    const definition = definitions.find(item => item.pattern.test(skill.skill)) || { id: 'core', name: '核心开发能力', icon: 'fas fa-cubes' };
    if (!grouped.has(definition.id)) grouped.set(definition.id, { id: definition.id, skill: definition.name, icon: definition.icon, skills: [] });
    grouped.get(definition.id).skills.push(skill);
  }
  const priority = ['added', 'promoted', 'up', 'down', 'removed'];
  return [...grouped.values()].map(block => ({ ...block, type: priority.find(type => block.skills.some(skill => skill.type === type)) || 'up' })).slice(0, 7);
});
const graphItems = computed(() => capabilityBlocks.value);
const evolutionPeriods = computed(() => [
  { key: 'history', kicker: 'PAST', label: '历史阶段', note: fromLabel.value },
  { key: 'transition', kicker: 'TRANSITION', label: '能力过渡', note: '需求结构变化' },
  { key: 'current', kicker: 'PRESENT', label: '当前阶段', note: targetVersion.value?.label || '最新证据' },
  { key: 'future', kicker: 'FORECAST', label: '未来预测', note: '算法推演' },
]);
const evolutionRows = computed(() => capabilityBlocks.value.map(block => {
  const values = block.skills;
  const average = key => { const nums = values.map(item => item[key]).filter(value => value != null); return nums.length ? Math.round(nums.reduce((sum, value) => sum + value, 0) / nums.length) : 0; };
  const history = average('from');
  const current = average('to');
  const transition = history && current ? Math.round((history + current) / 2) : Math.max(history, Math.round(current * .55));
  const futureDelta = block.type === 'added' || block.type === 'promoted' || block.type === 'up' ? 10 : block.type === 'down' || block.type === 'removed' ? -10 : 0;
  const future = Math.max(0, Math.min(100, current + futureDelta));
  const status = block.type === 'added' || block.type === 'promoted' || block.type === 'up' ? 'appeared' : block.type === 'down' || block.type === 'removed' ? 'disappeared' : 'stable';
  return { ...block, name: block.skill, stages: [
    { period: 'history', score: history, label: history ? '历史强度' : '未观察到', status: history ? 'stable' : 'ghost' },
    { period: 'transition', score: transition, label: transition ? '过渡变化' : '数据不足', status },
    { period: 'current', score: current, label: typeLabel(block.type), status },
    { period: 'future', score: future, label: future ? '趋势推演' : '可能弱化', status },
  ] };
}));
const freeEvolutionNodes = computed(() => {
  const xs = [12.5, 37.5, 62.5, 87.5];
  const ys = [13, 31, 50, 69, 87];
  return evolutionRows.value.flatMap((block, rowIndex) => block.stages.map((stage, stageIndex) => {
    if (!stage.score) return null;
    const drift = (((rowIndex * 2 + stageIndex) % 3) - 1) * 3.5;
    return {
      id: `${block.id}-${stage.period}`,
      block,
      period: stage.period,
      status: stage.status,
      score: stage.score,
      label: stage.label,
      x: xs[stageIndex],
      y: Math.max(8, Math.min(91, ys[rowIndex % ys.length] + drift)),
      style: { left: `${xs[stageIndex]}%`, top: `${Math.max(8, Math.min(91, ys[rowIndex % ys.length] + drift))}%`, width: `${Math.min(148, 98 + stage.score * .45)}px`, animationDelay: `${stageIndex * 240 + rowIndex * 55 + 140}ms` },
    };
  }).filter(Boolean));
});
const freeEvolutionLinks = computed(() => evolutionRows.value.flatMap(block => {
  const nodes = freeEvolutionNodes.value.filter(node => node.block.id === block.id).sort((a, b) => a.x - b.x);
  const lineType = ['added', 'promoted', 'up'].includes(block.type)
    ? 'skill-increase'
    : ['removed', 'down'].includes(block.type) ? 'skill-decrease' : 'skill-stable';
  return nodes.slice(1).map((target, index) => {
    const source = nodes[index];
    const x1 = source.x * 10, y1 = source.y * 5, x2 = target.x * 10, y2 = target.y * 5, middle = (x1 + x2) / 2;
    return {
      id: `${source.id}-${target.id}`,
      blockId: block.id,
      lineType,
      forecast: target.period === 'future',
      animationDelay: `${index * 240 + 100}ms`,
      path: `M ${x1} ${y1} C ${middle} ${y1}, ${middle} ${y2}, ${x2} ${y2}`,
    };
  });
}));
const forestPlants = computed(() => {
  const blocks = evolutionRows.value;
  const count = Math.max(blocks.length, 1);
  const leafLayout = [
    { dx: -64, dy: 1, rotate: -24 }, { dx: 61, dy: 5, rotate: 24 },
    { dx: -35, dy: -51, rotate: -12 }, { dx: 38, dy: -48, rotate: 14 },
    { dx: 0, dy: -73, rotate: 0 },
  ];
  return blocks.map((block, blockIndex) => {
    const stage = block.stages.find(item => item.period === selectedForestPeriod.value) || block.stages[2];
    const rawScore = stage.score || 0;
    const score = Math.max(rawScore, block.type === 'removed' ? 28 : 18);
    const x = count === 1 ? 600 : 110 + blockIndex * (980 / (count - 1));
    const groundY = 365;
    const height = 105 + score * 1.45;
    const topY = groundY - height;
    const canopyY = topY + 58;
    const visibleSkills = block.skills.filter(skill => selectedForestPeriod.value !== 'history' || skill.from != null).slice(0, 5);
    const leaves = visibleSkills.map((skill, skillIndex) => {
      const layout = leafLayout[skillIndex % leafLayout.length];
      let state = 'stable';
      if (selectedForestPeriod.value !== 'history') {
        if (skill.to == null || ['removed', 'down'].includes(skill.type)) state = 'fallen';
        else if (['added', 'promoted', 'up'].includes(skill.type)) state = 'bud';
      }
      const leafX = x + layout.dx;
      const leafY = canopyY + layout.dy;
      const fallenX = x + (skillIndex - 2) * 23;
      const fallenY = 374 + (skillIndex % 2) * 7;
      return {
        id: `${block.id}-${skill.skill}`,
        skill,
        state,
        label: state === 'bud' ? '新增或增强' : state === 'fallen' ? '减少或消失' : '持续维持',
        x: leafX,
        y: leafY,
        rx: state === 'bud' ? 12 : 19,
        ry: state === 'bud' ? 8 : 11,
        rotate: layout.rotate,
        fallenPath: `M ${fallenX - 15} ${fallenY} Q ${fallenX} ${fallenY - 12} ${fallenX + 16} ${fallenY} Q ${fallenX} ${fallenY + 8} ${fallenX - 15} ${fallenY}`,
      };
    });
    const branches = leaves.filter(leaf => leaf.state !== 'fallen').map((leaf, index) => ({
      id: `${leaf.id}-branch`,
      path: `M ${x} ${groundY - height * (.3 + index * .1)} Q ${(x + leaf.x) / 2} ${leaf.y + 18} ${leaf.x} ${leaf.y}`,
    }));
    return {
      id: `${selectedForestPeriod.value}-${block.id}`,
      block,
      kind: blockIndex % 3 === 1 ? 'flower' : 'tree',
      palette: `palette-${blockIndex % 3}`,
      changeType: ['added', 'promoted', 'up'].includes(block.type) ? 'growing' : ['removed', 'down'].includes(block.type) ? 'fading' : 'holding',
      x,
      score: rawScore,
      label: stage.label,
      crownWidth: 105,
      canopyY,
      stemPath: `M ${x} ${groundY} C ${x - 6} ${groundY - height * .35}, ${x + 5} ${canopyY + 46}, ${x} ${canopyY + 28}`,
      branches,
      leaves,
      animationDelay: `${blockIndex * 110}ms`,
    };
  });
});
const orbitStages = computed(() => {
  const keys = ['history', 'current', 'future'];
  const selectedIndex = keys.indexOf(selectedForestPeriod.value);
  return keys.map((key, index) => {
    const period = evolutionPeriods.value.find(item => item.key === key);
    const offset = (index - selectedIndex + keys.length) % keys.length;
    const position = offset === 0 ? 'center' : offset === 1 ? 'right' : 'left';
    return {
      ...period,
      key,
      position,
      title: currentJob.value.name,
      profile: key === 'history' ? '传统业务开发型' : key === 'future' ? '智能应用融合型' : '云原生架构型',
      icon: key === 'history' ? 'fas fa-clock-rotate-left' : key === 'future' ? 'fas fa-wand-magic-sparkles' : 'fas fa-chart-line',
      meta: key === 'history'
        ? `${currentJob.value.versions?.[0]?.evidenceCount || 0} 条历史证据`
        : key === 'future' ? '综合置信度 82%' : `${targetVersion.value?.evidenceCount || 0} 条当前证据`,
    };
  });
});
const selectedOrbitStage = computed(() => orbitStages.value.find(item => item.key === selectedForestPeriod.value) || orbitStages.value[1]);
const orbitChangeSummary = computed(() => {
  const increased = changes.value.filter(item => ['added', 'promoted', 'up'].includes(item.type)).slice(0, 2).map(item => item.skill);
  const decreased = changes.value.filter(item => ['removed', 'down'].includes(item.type)).slice(0, 1).map(item => item.skill);
  return {
    current: [...increased, ...decreased].join(' · ') || '能力结构保持稳定',
    future: futureTrends.slice(0, 2).map(item => item.name).join(' · ') || '暂无可靠预测',
  };
});
const orbitCapabilityBlocks = computed(() => evolutionRows.value.map((block, blockIndex, blocks) => {
  const stage = block.stages.find(item => item.period === selectedForestPeriod.value) || block.stages[2];
  const previousStage = selectedForestPeriod.value === 'future'
    ? block.stages.find(item => item.period === 'current')
    : block.stages.find(item => item.period === 'history');
  const previousScore = selectedForestPeriod.value === 'history' ? stage.score || 0 : previousStage?.score || 0;
  const delta = (stage.score || 0) - previousScore;
  const angle = Math.PI + (Math.PI * blockIndex) / Math.max(blocks.length - 1, 1);
  const skills = block.skills
    .filter(skill => selectedForestPeriod.value !== 'history' || skill.from != null)
    .map(skill => ({
      ...skill,
      state: selectedForestPeriod.value === 'history' ? 'stable' : skill.to == null || ['removed', 'down'].includes(skill.type) ? 'disappeared' : ['added', 'promoted', 'up'].includes(skill.type) ? 'appeared' : 'stable',
    }));
  return {
    ...block,
    score: stage.score || 0,
    previousScore,
    deltaText: selectedForestPeriod.value === 'history' ? '基线' : delta > 0 ? `+${delta}` : `${delta}`,
    deltaClass: selectedForestPeriod.value === 'history' || Math.abs(delta) < 5 ? 'flat' : delta > 0 ? 'rise' : 'fall',
    stageLabel: stage.label,
    changeType: selectedForestPeriod.value === 'history'
      ? 'stable'
      : ['added', 'promoted', 'up'].includes(block.type) ? 'appeared' : ['removed', 'down'].includes(block.type) ? 'disappeared' : 'stable',
    skills,
    radarStyle: { left: `${50 + Math.cos(angle) * 41}%`, top: `${70 + Math.sin(angle) * 48}%` },
  };
}));
const visibleSkillChangeGroups = computed(() => {
  const unique = new Map();
  orbitCapabilityBlocks.value.flatMap(block => block.skills).forEach(skill => {
    if (!unique.has(skill.skill)) unique.set(skill.skill, skill);
  });
  const skills = [...unique.values()];
  return [
    { type: 'appeared', label: '新增 / 增强', symbol: '+', skills: skills.filter(skill => skill.state === 'appeared') },
    { type: 'stable', label: '持续维持', symbol: '●', skills: skills.filter(skill => skill.state === 'stable') },
    { type: 'disappeared', label: '减少 / 消失', symbol: '−', skills: skills.filter(skill => skill.state === 'disappeared') },
  ].filter(group => group.skills.length);
});
const orbitSkillNodes = computed(() => {
  const unique = new Map();
  orbitCapabilityBlocks.value.forEach(block => block.skills.forEach(skill => {
    if (!unique.has(skill.skill)) unique.set(skill.skill, { ...skill, blockName: block.name });
  }));
  const skills = [...unique.values()].slice(0, 12);
  return skills.map((skill, index) => {
    const angle = -Math.PI / 2 + (Math.PI * 2 * index) / Math.max(skills.length, 1);
    const radiusX = index % 2 ? 27 : 32;
    const radiusY = index % 2 ? 31 : 39;
    return {
      ...skill,
      symbol: skill.state === 'appeared' ? '+' : skill.state === 'disappeared' ? '−' : '●',
      trendText: skill.state === 'appeared' ? '↑ UP' : skill.state === 'disappeared' ? '↓ DOWN' : '— HOLD',
      orbitStyle: {
        left: `${50 + Math.cos(angle) * radiusX}%`,
        top: `${50 + Math.sin(angle) * radiusY}%`,
        animationDelay: `${index * 55}ms`,
      },
    };
  });
});
const fixedTimelineStages = computed(() => ['history', 'current', 'future'].map(key => orbitStages.value.find(stage => stage.key === key)));
const selectedStagePercent = computed(() => ({ history: 16, current: 50, future: 84 }[selectedForestPeriod.value] || 50));
const selectedStageX = computed(() => ({ history: 190, current: 600, future: 1010 }[selectedForestPeriod.value] || 600));
const hybridEvolutionLines = computed(() => evolutionRows.value.map((block, rowIndex) => {
  const stageMap = Object.fromEntries(block.stages.map(stage => [stage.period, stage]));
  const xs = { history: 190, current: 600, future: 1010 };
  const baseY = 125 + rowIndex * 70;
  const pointY = score => baseY + (65 - (score || 0)) * .42;
  const history = stageMap.history?.score || 0;
  const current = stageMap.current?.score || 0;
  const future = stageMap.future?.score || 0;
  const points = [
    { period: 'history', x: xs.history, y: pointY(history), score: history, visible: history > 0 },
    { period: 'current', x: xs.current, y: pointY(current), score: current, visible: current > 0 || history > 0 },
    { period: 'future', x: xs.future, y: pointY(future), score: future, visible: future > 0 || current > 0 },
  ];
  const curve = (a, b) => `M ${a.x} ${a.y} C ${(a.x + b.x) / 2} ${a.y}, ${(a.x + b.x) / 2} ${b.y}, ${b.x} ${b.y}`;
  return {
    id: block.id,
    block,
    labelY: baseY + 4,
    changeType: ['added', 'promoted', 'up'].includes(block.type) ? 'appeared' : ['removed', 'down'].includes(block.type) ? 'disappeared' : 'stable',
    factPath: history > 0 ? curve(points[0], points[1]) : '',
    forecastPath: current > 0 ? curve(points[1], points[2]) : '',
    points,
  };
}));
const lensSkillNodes = computed(() => orbitSkillNodes.value.slice(0, 8).map((skill, index, skills) => {
  const angle = -Math.PI / 2 + (Math.PI * 2 * index) / Math.max(skills.length, 1);
  const centerX = selectedStagePercent.value;
  return {
    ...skill,
    lensStyle: {
      left: `${Math.max(5, Math.min(95, centerX + Math.cos(angle) * 12))}%`,
      top: `${67 + Math.sin(angle) * 22}%`,
    },
  };
}));
const forecastGraphItems = computed(() => futureTrends.map(item => ({ skill: item.name, type: 'forecast', confidence: item.confidence, direction: '持续增强' })));
const visualGraphItems = computed(() => graphMode.value === 'forecast' ? forecastGraphItems.value : graphItems.value);
const selectedEvidence = computed(() => evidenceSamples[selectedSkill.value?.skill] || []);
const summaryCards = computed(() => [
  { type: 'added', label: '新增技能', icon: 'fas fa-plus', count: changes.value.filter((item) => item.type === 'added').length },
  { type: 'removed', label: '未再观察到', icon: 'fas fa-minus', count: changes.value.filter((item) => item.type === 'removed').length },
  { type: 'promoted', label: '转为必备', icon: 'fas fa-arrow-up-right-dots', count: changes.value.filter((item) => item.type === 'promoted').length },
  { type: 'up', label: '重要性上升', icon: 'fas fa-chart-line', count: changes.value.filter((item) => item.type === 'up').length },
  { type: 'down', label: '重要性下降', icon: 'fas fa-arrow-trend-down', count: changes.value.filter((item) => item.type === 'down').length },
]);

function replayEvolution() { animationRun.value += 1; }
function selectForestPeriod(period) { selectedForestPeriod.value = period; selectedBlock.value = null; replayEvolution(); }
function resetVersions() { const versions = currentJob.value.versions || []; fromVersion.value = versions[0]?.id; toVersion.value = versions.at(-1)?.id; activeFilter.value = 'all'; selectedBlock.value = null; replayEvolution(); }
function typeLabel(type) { return filterTypes.find((item) => item.value === type)?.label || type; }
function scoreText(value) { return value == null ? '—' : `${value} 分`; }
function openEvidence(item) { selectedSkill.value = item; drawerVisible.value = true; }
function openBlock(item) { selectedBlock.value = selectedBlock.value?.id === item.id ? null : item; replayEvolution(); }
function clearBlockSelection() { if (selectedBlock.value) { selectedBlock.value = null; replayEvolution(); } }
watch(activeFilter, () => { selectedBlock.value = null; replayEvolution(); });
async function openPrediction() {
  graphMode.value = 'forecast';
  predictionFocused.value = true;
  await nextTick();
  predictionSection.value?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  window.setTimeout(() => { predictionFocused.value = false; }, 1400);
}
function nodeStyle(index, total) { const angle = (Math.PI * 2 * index) / Math.max(total, 1) - Math.PI / 2; const radius = total > 5 ? 39 : 34; return { left: `${50 + Math.cos(angle) * radius}%`, top: `${50 + Math.sin(angle) * radius}%` }; }
</script>

<style scoped>
.evolution-page{min-height:100vh;background:#f3f6f6;color:#173b45}.evolution-page main{max-width:1380px;margin:auto;padding:24px 28px 72px}.hero{display:flex;align-items:flex-end;justify-content:space-between;min-height:180px;padding:38px 42px;color:#fff;background:linear-gradient(120deg,#153f4d 0%,#12677a 58%,#1593a0 100%);border-radius:24px}.hero span,.graph-card header span,.story-card>span,.table-card header span,.impact-card>div>span,.rail-heading>span{color:#37b9c5;font-size:10px;font-weight:900;letter-spacing:1.8px}.hero span{color:#8ce9ed}.hero h1{margin:10px 0 8px;font-size:36px;letter-spacing:1px}.hero p{max-width:670px;margin:0;color:#cce7e9;font-size:15px}.demo-badge{padding:9px 13px;color:#d9f5f6;background:rgba(255,255,255,.09);border:1px solid rgba(255,255,255,.18);border-radius:999px;font-size:12px}.control-panel{display:grid;grid-template-columns:1.15fr .9fr 32px .9fr auto;gap:14px;align-items:end;margin:14px 0 0;padding:17px 22px;background:#fff;border:0;border-radius:16px;box-shadow:0 8px 26px rgba(29,63,72,.06)}.control-panel label{display:grid;gap:6px;color:#6d8288;font-size:11px;font-weight:800}.compare-arrow{padding-bottom:10px;text-align:center;color:#1893a0}.job-meta{display:grid;gap:4px;padding:4px 0 5px 20px;border-left:1px solid #e2e9ea}.job-meta b{color:#126f7d}.job-meta small{color:#84969b}.overview-layout{display:grid;grid-template-columns:280px minmax(0,1fr);gap:16px;margin-top:16px}.overview-rail,.graph-card,.story-card,.table-card,.impact-card{background:#fff;border:0;border-radius:18px;box-shadow:0 8px 28px rgba(30,67,76,.055)}.overview-rail{padding:26px 22px}.rail-heading h2,.graph-card h2,.story-card h2,.table-card h2,.impact-card h2{margin:6px 0}.rail-heading p{margin:8px 0 0;color:#73878d;font-size:12px;line-height:1.6}.rail-heading.compact h2{font-size:18px}.rail-divider{height:1px;margin:26px 0;background:#e7eded}.timeline{display:grid;margin:24px 0 0;padding-left:4px}.timeline button{position:relative;display:flex;align-items:center;gap:12px;min-height:68px;padding:10px 6px 10px 27px;color:#71858b;text-align:left;background:none;border:0;border-left:2px solid #dce7e8;cursor:pointer}.timeline button i{position:absolute;top:27px;left:-7px;width:10px;height:10px;background:#fff;border:2px solid #afc6ca;border-radius:50%}.timeline button div{min-width:0}.timeline button b,.timeline button span{display:block}.timeline button b{color:#405d64;font-size:13px}.timeline button span{margin-top:5px;font-size:10px}.timeline button em{margin-left:auto;padding:4px 6px;color:#118391;font-size:9px;font-style:normal;background:#e0f5f6;border-radius:5px}.timeline button.active{background:linear-gradient(90deg,#edf9fa,transparent);border-left-color:#13a1ad}.timeline button.active i{left:-8px;width:12px;height:12px;border-color:#13a1ad;box-shadow:0 0 0 4px #d9f3f4}.timeline button.active b{color:#08798a}.summary-list{display:grid;gap:5px;margin-top:13px}.summary-list button{display:grid;grid-template-columns:30px 1fr auto;gap:9px;align-items:center;padding:9px;color:#61767c;text-align:left;background:transparent;border:1px solid transparent;border-radius:9px;cursor:pointer}.summary-list button:hover,.summary-list button.active{background:#f3f8f8;border-color:#e1ebec}.summary-list button>i{display:grid;place-items:center;width:28px;height:28px;border-radius:8px}.summary-list button span{font-size:12px}.summary-list button strong{font-size:16px}.added>i,.skill-node.added{color:#13835f;background:#e2f7ed}.removed>i,.skill-node.removed{color:#c35e59;background:#feebea}.promoted>i,.skill-node.promoted{color:#b46c13;background:#fff2dc}.up>i,.skill-node.up{color:#177dac;background:#e3f3fb}.down>i,.skill-node.down{color:#6d7184;background:#eceef3}.graph-card{margin:0;padding:26px}.graph-card header,.table-card header{display:flex;align-items:flex-start;justify-content:space-between}.graph-card header p{margin:5px 0 0;color:#83969b;font-size:12px}.graph-card header button{padding:7px 10px;color:#167c89;background:#edf7f8;border:0;border-radius:7px;cursor:pointer}.graph-stage{position:relative;height:490px;margin-top:18px;overflow:hidden;background:radial-gradient(circle at center,#fff 0,#f4faf9 46%,#edf5f5 100%);border-radius:15px}.graph-stage:before,.graph-stage:after{position:absolute;top:50%;left:50%;content:'';border:1px solid #deebec;border-radius:50%;transform:translate(-50%,-50%)}.graph-stage:before{width:48%;height:48%}.graph-stage:after{width:78%;height:78%;border-style:dashed}.center-node,.skill-node{position:absolute;z-index:2;display:grid;place-items:center;text-align:center;transform:translate(-50%,-50%);box-shadow:0 7px 18px rgba(24,79,91,.1)}.center-node{top:50%;left:50%;width:142px;height:142px;color:#fff;background:linear-gradient(145deg,#15576a,#0c8996);border:7px solid rgba(255,255,255,.9);border-radius:50%}.center-node i{font-size:21px}.center-node small{color:#c8eff1}.skill-node{min-width:108px;padding:11px 13px;border:2px solid #fff;border-radius:12px;cursor:pointer}.skill-node b,.skill-node small{display:block}.skill-node small{margin-top:3px;font-size:9px}.legend{display:flex;flex-wrap:wrap;gap:14px;margin-top:15px;color:#6e8288;font-size:10px}.legend i{display:inline-block;width:8px;height:8px;margin-right:5px;border-radius:50%}.legend i.added{background:#25b783}.legend i.removed{background:#d86a65}.legend i.promoted{background:#e89b37}.legend i.up{background:#3b9dcc}.legend i.down{background:#8b8fa0}.insight-grid{display:grid;grid-template-columns:.85fr 1.5fr;gap:16px}.story-card,.table-card,.impact-card{margin-top:16px;padding:25px}.story-card>p{color:#637b82;line-height:1.7}.story-card ul{padding:0;list-style:none}.story-card li{display:flex;gap:12px;padding:14px 0;border-top:1px solid #e8eeee}.story-card li>i{display:grid;place-items:center;width:38px;height:38px;color:#087f91;background:#eaf6f7;border-radius:10px}.story-card li div{flex:1}.story-card li b,.story-card li span{display:block}.story-card li span{margin-top:4px;color:#71868c;font-size:11px;line-height:1.5}.impact-card{display:grid;grid-template-columns:1.1fr .8fr .9fr;gap:24px;align-items:center;color:#fff;background:linear-gradient(120deg,#173f4d,#116d79)}.impact-card p{color:#c9e2e4;line-height:1.6}.impact-scores{display:flex;align-items:center;justify-content:center;gap:12px}.impact-scores div{padding:12px 15px;text-align:center;background:rgba(255,255,255,.09);border-radius:11px}.impact-scores small,.impact-scores b{display:block}.impact-scores b{margin-top:4px;font-size:25px}.impact-scores .current{color:#a2f0db;border:1px solid rgba(162,240,219,.25)}.gap{display:flex;flex-wrap:wrap;gap:6px}.gap small{width:100%;color:#bedadd}.gap span{padding:5px 7px;color:#ffe3a5;background:rgba(255,193,82,.14);border-radius:5px;font-size:11px}.gap button{width:100%;margin-top:7px;padding:8px;color:#116776;font-weight:800;background:#fff;border:0;border-radius:7px}.filters{display:flex;flex-wrap:wrap;gap:5px}.filters button{padding:7px 10px;color:#667e85;background:#f1f6f7;border:0;border-radius:7px;cursor:pointer}.filters button.active{color:#fff;background:#0c8898}.skill-table{margin-top:18px}.table-head,.table-row{display:grid;grid-template-columns:1.3fr .7fr .7fr .9fr .8fr;align-items:center;padding:13px 16px}.table-head{color:#789096;font-size:10px;font-weight:800;background:#f2f6f6;border-radius:8px}.table-row{border-bottom:1px solid #e8eeee}.table-row em{justify-self:start;padding:5px 8px;font-size:10px;font-style:normal;border-radius:6px}.table-row em.added{color:#13835f;background:#e2f7ed}.table-row em.removed{color:#c35e59;background:#feebea}.table-row em.promoted{color:#b46c13;background:#fff2dc}.table-row em.up{color:#177dac;background:#e3f3fb}.table-row em.down{color:#6d7184;background:#eceef3}.table-row button{justify-self:start;color:#0b8292;background:none;border:0;cursor:pointer}.drawer-content .drawer-summary{padding:15px;background:#f2f7f8;border-radius:10px}.drawer-summary em{padding:5px 8px;font-style:normal;border-radius:6px}.drawer-summary p{color:#5e777e;line-height:1.7}.drawer-content article{margin-top:13px;padding:16px;border:1px solid #deeaec;border-radius:11px}.drawer-content article header{display:flex;justify-content:space-between}.drawer-content article h3{font-size:15px}.drawer-content article p{color:#5f777e;line-height:1.6}.drawer-content article small{color:#0b8392}@media(max-width:1050px){.control-panel{grid-template-columns:1fr 1fr}.compare-arrow,.job-meta{display:none}.overview-layout{grid-template-columns:240px 1fr}.insight-grid,.impact-card{grid-template-columns:1fr}.graph-stage{height:420px}}@media(max-width:760px){.evolution-page main{padding:14px}.hero{align-items:flex-start;min-height:auto;padding:26px;flex-direction:column;gap:16px}.hero h1{font-size:29px}.control-panel,.overview-layout{grid-template-columns:1fr}.overview-rail{padding:22px}.summary-list{grid-template-columns:1fr 1fr}.graph-stage{height:390px}.table-head{display:none}.table-row{grid-template-columns:1fr 1fr;gap:8px}.filters{margin-top:12px}}
/* Keep the capability map compact; the left rail must not stretch this card. */
.overview-layout{display:block;margin-top:16px}
.graph-card{padding:0 24px 20px;overflow:hidden}
.graph-card>header{padding-top:26px}.graph-card>header h2{margin:7px 0 5px;line-height:1.3}.graph-card>header p{margin-top:5px}
.map-mode{display:flex;padding:3px;background:#eef4f4;border-radius:9px}.graph-card header .map-mode button{padding:7px 11px;color:#70858a;background:transparent}.graph-card header .map-mode button.active{color:#fff;background:#0d8794;box-shadow:0 3px 8px rgba(13,135,148,.2)}
.summary-strip{display:flex;flex-wrap:wrap;gap:7px;margin:4px 0 10px}.summary-strip button{display:flex;align-items:center;gap:7px;padding:7px 10px;color:#5d747a;background:#f4f7f7;border:1px solid transparent;border-radius:9px;cursor:pointer}.summary-strip button:hover,.summary-strip button.active{background:#fff;border-color:#bedadd;box-shadow:0 4px 12px rgba(25,83,94,.08)}.summary-strip button i{display:grid;place-items:center;width:23px;height:23px;border-radius:6px}.summary-strip button span{font-size:11px}.summary-strip button strong{font-size:13px}
.graph-stage{height:390px;margin-top:14px}
.graph-stage:before{width:44%;height:56%}
.graph-stage:after{width:76%;height:82%}
.center-node{width:122px;height:122px;border-width:6px}
.skill-node{min-width:96px;padding:9px 11px}
.skill-node.selected{border-color:#0c8996;box-shadow:0 0 0 4px rgba(12,137,150,.13),0 9px 22px rgba(24,79,91,.13)}
.legend{margin-top:11px}
.board-hint{padding:8px 11px;color:#678086;background:#eff5f5;border-radius:8px;font-size:10px}.board-hint i{margin-right:6px;color:#118d99}.evolution-board{margin-top:12px;overflow:hidden;background:#f9fbfb;border:1px solid #dfe9e9;border-radius:15px}.board-periods{display:grid;grid-template-columns:200px repeat(4,minmax(130px,1fr));background:#eef4f4;border-bottom:1px solid #dce7e8}.board-periods>span{border-right:1px solid #dce7e8}.board-periods>div{display:grid;gap:2px;padding:14px 16px;border-right:1px solid #dce7e8}.board-periods>div:last-child{border-right:0}.board-periods small{color:#809397;font-size:8px;font-weight:900;letter-spacing:1.2px}.board-periods b{font-size:12px}.board-periods em{color:#8b9b9f;font-size:8px;font-style:normal}.board-periods .current{color:#087d89;background:#e2f4f3}.board-periods .future{color:#9e690f;background:#fff6e5}.board-body{padding:8px 0}.evolution-lane{position:relative;display:grid;grid-template-columns:200px repeat(4,minmax(130px,1fr));align-items:center;min-height:88px;border-bottom:1px solid #e5eded}.evolution-lane:last-child{border-bottom:0}.lane-label{display:flex;align-items:center;gap:10px;height:100%;padding:0 16px;background:#fff;border-right:1px solid #e1eaea}.lane-label>i{display:grid;place-items:center;width:34px;height:34px;color:#0c8692;background:#e5f4f4;border-radius:9px}.lane-label span b,.lane-label span small{display:block}.lane-label span b{font-size:11px}.lane-label span small{margin-top:3px;color:#87979b;font-size:8px}.lane-track{z-index:0;grid-column:2/6;grid-row:1;height:3px;margin:0 44px;background:linear-gradient(90deg,#96cbd0,#34aab3 65%,#d6a34d);border-radius:99px}.evolution-node{position:relative;z-index:1;grid-row:1;justify-self:center;display:grid;place-items:center;min-width:78px;padding:9px 11px;color:#39707a;background:#e7f5f5;border:2px solid #50abb3;border-radius:10px;box-shadow:0 5px 12px rgba(33,100,111,.08);cursor:pointer}.evolution-node:nth-of-type(1){grid-column:2}.evolution-node:nth-of-type(2){grid-column:3}.evolution-node:nth-of-type(3){grid-column:4}.evolution-node:nth-of-type(4){grid-column:5}.evolution-node b{font-size:15px}.evolution-node small{margin-top:2px;font-size:7px}.evolution-node.added{color:#117956;background:#e3f6ed;border-color:#35af7f}.evolution-node.down{color:#b14f4d;background:#fcebea;border-color:#d66a66}.evolution-node.stable{color:#28748f;background:#e4f3f8;border-color:#4c9fbd}.evolution-node.forecast{color:#9b650d;background:#fff7e7;border:2px dashed #d39a38}.evolution-node.ghost{color:#9aa8aa;background:#f7f9f9;border:1px dashed #bdcaca;box-shadow:none}.evolution-node.selected{box-shadow:0 0 0 4px rgba(12,137,150,.15),0 8px 18px rgba(24,79,91,.14)}.board-legend{display:flex;align-items:center;gap:14px;margin-top:12px;color:#72868b;font-size:9px}.board-legend span i{display:inline-block;width:9px;height:9px;margin-right:5px;border-radius:3px}.board-legend i.added{background:#35af7f}.board-legend i.stable{background:#4c9fbd}.board-legend i.down{background:#d66a66}.board-legend i.forecast{background:#fff4d9;border:1px dashed #d39a38}.board-legend em{margin-left:auto;font-style:normal}
.free-periods{display:grid;grid-template-columns:repeat(4,1fr);background:#eef4f4;border-bottom:1px solid #dce7e8}.free-periods>div{display:grid;gap:2px;padding:14px 18px;border-right:1px solid #d8e4e5}.free-periods>div:last-child{border-right:0}.free-periods small{color:#809397;font-size:8px;font-weight:900;letter-spacing:1.2px}.free-periods b{font-size:12px}.free-periods em{color:#8b9b9f;font-size:8px;font-style:normal}.free-periods .current{color:#087d89;background:#e1f4f3}.free-periods .future{color:#9e690f;background:#fff5e2}.free-canvas{position:relative;height:500px;overflow:hidden;background:#fff}.free-stage-columns{position:absolute;inset:0;display:grid;grid-template-columns:repeat(4,1fr)}.free-stage-columns span{border-right:1px solid #e0e9e9}.free-stage-columns span:nth-child(2){background:linear-gradient(180deg,rgba(241,247,247,.5),transparent)}.free-stage-columns span:nth-child(3){background:linear-gradient(180deg,rgba(222,244,242,.5),transparent)}.free-stage-columns span:last-child{background:linear-gradient(180deg,rgba(255,246,226,.55),transparent);border-right:0}.evolution-links{position:absolute;z-index:1;inset:0;width:100%;height:100%;overflow:visible}.evolution-links path{fill:none;stroke:#4c9fbd;stroke-width:4;stroke-linecap:round;opacity:.7}.evolution-links path.added,.evolution-links path.promoted,.evolution-links path.up{stroke:#2eae7b}.evolution-links path.down,.evolution-links path.removed{stroke:#d25f5b}.evolution-links path.forecast{stroke:#d49a37;stroke-width:3;stroke-dasharray:10 7}.free-node{position:absolute;z-index:2;display:flex;align-items:center;gap:8px;min-height:48px;padding:9px 11px;color:#28748f;text-align:left;background:#edf7fa;border:2px solid #4c9fbd;border-radius:10px;box-shadow:0 7px 16px rgba(28,91,103,.1);transform:translate(-50%,-50%);transition:transform .18s ease,box-shadow .18s ease;cursor:pointer}.free-node:hover{z-index:4;transform:translate(-50%,-54%);box-shadow:0 11px 24px rgba(28,91,103,.16)}.free-node>i{display:grid;place-items:center;flex:0 0 28px;width:28px;height:28px;background:rgba(255,255,255,.72);border-radius:8px}.free-node span{min-width:0}.free-node span b,.free-node span small{display:block;overflow:hidden;white-space:nowrap;text-overflow:ellipsis}.free-node span b{font-size:10px}.free-node span small{margin-top:3px;font-size:7px}.free-node.added,.free-node.promoted,.free-node.up{color:#117956;background:#e7f7ef;border-color:#35af7f}.free-node.down,.free-node.removed{color:#ad4c49;background:#fcecea;border-color:#d66a66}.free-node.forecast{color:#96610c;background:#fff8e9;border:2px dashed #d39a38}.free-node.selected{box-shadow:0 0 0 5px rgba(12,137,150,.16),0 10px 22px rgba(24,79,91,.16)}
.capability-detail{margin-top:16px;padding:20px;background:linear-gradient(135deg,#f5faf9,#fff);border:1px solid #dce9e9;border-radius:14px}.capability-detail>header{display:grid;grid-template-columns:1fr auto 30px;gap:18px;align-items:center}.capability-detail>header span{color:#1599a5;font-size:8px;font-weight:900;letter-spacing:1.5px}.capability-detail>header h3{margin:4px 0 3px;font-size:19px}.capability-detail>header p{margin:0;color:#768a90;font-size:10px}.block-score{padding:8px 13px;text-align:right;background:#e5f4f3;border-radius:9px}.block-score small,.block-score b{display:block}.block-score small{color:#819397;font-size:8px}.block-score b{margin-top:3px;color:#087e8a;font-size:12px}.capability-detail>header>button{display:grid;place-items:center;width:28px;height:28px;color:#71858a;background:#edf3f3;border:0;border-radius:50%;cursor:pointer}.block-skills{display:grid;grid-template-columns:repeat(2,1fr);gap:8px;margin-top:16px}.block-skills>button{display:grid;grid-template-columns:minmax(0,1fr) auto auto 12px;gap:12px;align-items:center;padding:12px 13px;color:#294d55;text-align:left;background:#fff;border:1px solid #e1eaea;border-radius:10px;cursor:pointer}.block-skills>button:hover{border-color:#9fced1;transform:translateY(-1px)}.block-skills span b,.block-skills span small{display:block}.block-skills span small{max-width:300px;margin-top:3px;overflow:hidden;color:#87979b;font-size:8px;white-space:nowrap;text-overflow:ellipsis}.block-skills em{color:#6f858a;font-size:9px;font-style:normal}.block-skills em i{margin:0 4px;color:#1b9aa5}.block-skills strong{padding:5px 7px;font-size:8px;border-radius:6px}.block-skills strong.added{color:#13835f;background:#e2f7ed}.block-skills strong.removed{color:#c35e59;background:#feebea}.block-skills strong.promoted{color:#b46c13;background:#fff2dc}.block-skills strong.up{color:#177dac;background:#e3f3fb}.block-skills strong.down{color:#6d7184;background:#eceef3}.block-skills>button>i{color:#9aacb0;font-size:9px}.block-detail-enter-active,.block-detail-leave-active{transition:opacity .22s ease,transform .22s ease}.block-detail-enter-from,.block-detail-leave-to{opacity:0;transform:translateY(-8px)}
.graph-stage.forecast-mode{background:radial-gradient(circle at center,#fffdf8 0,#fbf8ee 48%,#f5f8f6 100%)}.graph-stage.forecast-mode:before{border-color:#ead5aa}.graph-stage.forecast-mode:after{border-color:#e0be7a}.graph-stage.forecast-mode .center-node{background:linear-gradient(145deg,#8b5d16,#d69a36)}.skill-node.forecast-node{color:#93610e;background:#fff8e9;border:1px dashed #d9a84e;box-shadow:0 8px 22px rgba(172,115,24,.12);cursor:default}.skill-node.forecast-node:after{position:absolute;inset:-7px;content:'';border:1px dashed rgba(211,154,60,.25);border-radius:16px}.forecast-legend{display:flex;align-items:center;justify-content:space-between;margin-top:11px;color:#7d898c;font-size:10px}.forecast-legend span i{display:inline-block;width:9px;height:9px;margin-right:6px;background:#fff3d7;border:1px dashed #c98b27;border-radius:50%}.forecast-legend em{font-style:normal}
/* Evolution semantics: red = appear/increase, green = disappear/decrease, blue = persist. */
.evolution-links path{stroke-width:3;opacity:.72}.evolution-links path.skill-increase{stroke:#e55252}.evolution-links path.skill-decrease{stroke:#2fa56f}.evolution-links path.skill-stable{stroke:#3d8fc4}.evolution-links path.forecast{stroke-width:3;stroke-dasharray:10 7;opacity:.58}
.free-node.appeared{color:#a83d3d;background:#fff0ef;border-color:#e55252}.free-node.disappeared{color:#19764f;background:#eaf8f1;border-color:#2fa56f}.free-node.stable{color:#246f9e;background:#edf7fc;border-color:#3d8fc4}.free-node.forecast{color:inherit;background:inherit;border-color:currentColor;border-style:dashed}
.board-legend i.appeared{background:#e55252}.board-legend i.disappeared{background:#2fa56f}.board-legend i.stable{background:#3d8fc4}.board-legend i.forecast{background:transparent;border:1px dashed #71858a}
.block-skills strong.added,.block-skills strong.promoted,.block-skills strong.up{color:#b83f3f;background:#ffeded}.block-skills strong.removed,.block-skills strong.down{color:#19764f;background:#e7f7ef}.block-skills strong.stable{color:#246f9e;background:#e8f4fb}
/* Refined capability evolution board. */
.summary-strip{gap:9px;margin:14px 0 12px}.summary-strip button{min-height:42px;padding:7px 13px;background:#fff;border-color:#e2ebec;border-radius:12px}.summary-strip button:hover,.summary-strip button.active{border-color:#9fcbd0;box-shadow:0 6px 18px rgba(31,81,91,.08)}.summary-strip button i{width:28px;height:28px;border-radius:9px}
.evolution-board{margin-top:0;background:#fff;border-color:#dce7e8;border-radius:18px;box-shadow:0 12px 32px rgba(31,72,80,.05)}
.free-periods{position:relative;background:#fff}.free-periods>div{position:relative;gap:3px;min-height:74px;padding:16px 18px 14px 52px;border-right:1px solid #e5eded}.free-periods>div:before{position:absolute;top:18px;left:18px;display:grid;place-items:center;width:24px;height:24px;color:#71868b;background:#f0f5f5;border:1px solid #dce7e8;border-radius:50%;font-size:9px;font-weight:900}.free-periods>div:nth-child(1):before{content:'01'}.free-periods>div:nth-child(2):before{content:'02'}.free-periods>div:nth-child(3):before{content:'03'}.free-periods>div:nth-child(4):before{content:'04'}.free-periods small{font-size:9px;letter-spacing:1.5px}.free-periods b{font-size:14px}.free-periods em{font-size:9px}.free-periods .current{background:linear-gradient(180deg,#eaf8f7,#f7fcfb)}.free-periods .current:before{color:#fff;background:#12939d;border-color:#12939d}.free-periods .future{background:linear-gradient(180deg,#fff9ed,#fffdf8)}.free-periods .future:before{color:#9c6815;background:#fff0ce;border-color:#efd49b}
.free-canvas{height:430px;background:#fff}.free-stage-columns span{position:relative;border-right:1px dashed #dce7e8}.free-stage-columns span:nth-child(2){background:linear-gradient(180deg,rgba(244,248,248,.7),rgba(255,255,255,.15))}.free-stage-columns span:nth-child(3){background:linear-gradient(180deg,rgba(229,247,245,.55),rgba(255,255,255,.2))}.free-stage-columns span:last-child{background:linear-gradient(180deg,rgba(255,248,232,.65),rgba(255,255,255,.25))}
.evolution-links path{stroke-width:2.5;opacity:.58;filter:drop-shadow(0 2px 2px rgba(31,76,84,.06))}.evolution-links path.forecast{stroke-width:2.5;stroke-dasharray:8 8;opacity:.5}
.free-node{min-height:52px;padding:8px 13px;background:#fff;border-width:1.5px;border-radius:13px;box-shadow:0 8px 22px rgba(28,70,78,.09)}.free-node:hover{transform:translate(-50%,-53%);box-shadow:0 13px 28px rgba(28,70,78,.14)}.free-node>i{flex-basis:32px;width:32px;height:32px;background:rgba(255,255,255,.82);border:1px solid rgba(255,255,255,.9);border-radius:10px}.free-node span b{font-size:11px}.free-node span small{margin-top:4px;font-size:8px;opacity:.78}.free-node.appeared{color:#a93e42;background:#fff7f6;border-color:#ef7778}.free-node.disappeared{color:#197653;background:#f4fbf7;border-color:#55b88d}.free-node.stable{color:#246f9e;background:#f4faff;border-color:#62a8d1}.free-node.appeared.forecast{color:#a93e42;background:#fffaf9;border-color:#ef7778}.free-node.disappeared.forecast{color:#197653;background:#f8fcfa;border-color:#55b88d}.free-node.stable.forecast{color:#246f9e;background:#f8fcff;border-color:#62a8d1}.free-node.forecast{border-style:dashed}.free-node.selected{box-shadow:0 0 0 4px rgba(18,147,157,.12),0 13px 28px rgba(28,70,78,.14)}
.board-legend{gap:18px;margin:13px 4px 0;font-size:10px}.board-legend span{display:flex;align-items:center}.board-legend span i{width:10px;height:10px;margin-right:7px;border-radius:50%}.board-legend em{color:#91a0a4}
/* Lightweight botanical metaphor for capability evolution. */
.forest-board{overflow:hidden;background:linear-gradient(180deg,#fbfefd 0%,#f5faf7 100%);border:1px solid #dce9e4;border-radius:20px;box-shadow:0 14px 38px rgba(28,72,61,.06)}
.forest-toolbar{display:flex!important;align-items:center!important;gap:24px;padding:16px 18px!important;background:rgba(255,255,255,.86);border-bottom:1px solid #e2ede8}.forest-toolbar>div{display:grid;gap:2px;min-width:230px}.forest-toolbar>div span{color:#278c78;font-size:8px;letter-spacing:1.6px}.forest-toolbar>div b{font-size:15px}.forest-toolbar>div small{color:#81928e;font-size:9px}.forest-toolbar nav{display:grid;grid-template-columns:repeat(4,minmax(112px,1fr));flex:1;gap:6px;padding:4px;background:#f1f6f4;border-radius:13px}.graph-card .forest-toolbar nav button{display:grid;gap:2px;padding:8px 11px;color:#71827e;text-align:left;background:transparent;border:1px solid transparent;border-radius:9px}.forest-toolbar nav button small{font-size:7px;font-weight:900;letter-spacing:1px}.forest-toolbar nav button b{overflow:hidden;font-size:10px;white-space:nowrap;text-overflow:ellipsis}.forest-toolbar nav button.active{color:#176f60;background:#fff;border-color:#d5e6df;box-shadow:0 4px 12px rgba(29,76,65,.07)}.forest-toolbar nav button.future.active{color:#986716;background:#fffaf0;border-color:#ead6ad}
.forest-scene{position:relative;height:460px;overflow:hidden;background:radial-gradient(circle at 50% 100%,rgba(178,217,199,.25),transparent 52%),linear-gradient(180deg,#fcfefd,#f4faf7)}.forest-scene svg{width:100%;height:100%}.forest-horizon{fill:url(#forestGround)}
.forest-plant{opacity:0;cursor:pointer;animation:forestPlantIn .55s ease-out forwards;transition:opacity .25s ease,filter .25s ease}.forest-plant.dimmed{opacity:.16!important;filter:grayscale(.45)}.forest-plant.selected{filter:drop-shadow(0 8px 8px rgba(29,106,88,.17))}.plant-shadow{fill:#598876;opacity:.11}.plant-stem,.plant-branch{fill:none;stroke:#668d79;stroke-linecap:round}.plant-stem{stroke-width:7}.plant-branch{stroke-width:3}.forest-plant.flower .plant-stem{stroke-width:4}.forest-plant.flower .plant-branch{stroke-width:2}.forest-plant.fading .plant-stem,.forest-plant.fading .plant-branch{stroke:#8a9b87}
.skill-leaf{cursor:pointer;transform-box:fill-box;transform-origin:center;transition:filter .2s ease}.skill-leaf:hover{filter:brightness(1.08) drop-shadow(0 4px 4px rgba(28,77,62,.18))}.skill-leaf ellipse,.skill-leaf path{stroke-width:2}.skill-leaf.stable ellipse{fill:#4d9fc2;stroke:#3286aa}.forest-plant.flower .skill-leaf.stable ellipse{fill:#79b9d2}.skill-leaf.bud ellipse{fill:#ef7778;stroke:#d95256;animation:budGrow .6s cubic-bezier(.2,.8,.3,1) both}.skill-leaf.fallen path{fill:#55ad81;stroke:#378b65;animation:leafFall .9s ease-out both}.skill-leaf.forecast ellipse{fill:#fff;fill-opacity:.45;stroke-dasharray:5 4;opacity:.7;animation:forecastBud 1.8s ease-in-out infinite alternate}.skill-leaf.forecast.fallen path{opacity:.45;stroke-dasharray:5 4}
.plant-label rect{fill:rgba(255,255,255,.92);stroke:#d9e8e1}.plant-label text{fill:#254f46;font-size:11px;font-weight:800;pointer-events:none}.plant-label .plant-score{fill:#7b918b;font-size:8px;font-weight:500}.forest-plant.selected .plant-label rect{stroke:#399b84;stroke-width:2}.forest-legend{margin-bottom:2px}.forest-legend i.appeared{background:#ef7778}.forest-legend i.stable{background:#4d9fc2}.forest-legend i.disappeared{background:#55ad81}
/* Softer landscape: clustered crowns instead of literal diagram trees. */
.forest-toolbar{padding:13px 16px!important}.forest-toolbar>div small{display:none}.forest-toolbar nav{max-width:620px;margin-left:auto}.forest-scene{height:420px;background:linear-gradient(180deg,#fbfdfc 0%,#f7fbf8 64%,#eef7f2 100%)}.forest-depth{fill:#dfeee7;opacity:.34}.forest-horizon{opacity:.72}.plant-shadow{opacity:.07}.plant-stem{stroke:#759381;stroke-width:5}.plant-canopy{fill:#b8dccc;stroke:#fff;stroke-width:2;opacity:.96;filter:drop-shadow(0 12px 13px rgba(53,99,81,.1))}.forest-plant.palette-1 .plant-canopy{fill:#c1ddd8}.forest-plant.palette-2 .plant-canopy{fill:#b8d2dd}.forest-plant.fading .plant-canopy{fill:#d4dfd7}.forest-plant.selected .plant-canopy{stroke:#fff;stroke-width:4;filter:drop-shadow(0 15px 15px rgba(35,112,89,.2))}.forest-plant.flower .plant-canopy circle:nth-child(1),.forest-plant.flower .plant-canopy circle:nth-child(3){fill:#cce6dc}.forest-plant.flower .plant-canopy ellipse{fill:#b7d8cf}
.skill-leaf.stable ellipse{fill:#438daf;stroke:#fff;stroke-width:3}.skill-leaf.bud ellipse{fill:#ee6f72;stroke:#fff;stroke-width:3}.skill-leaf.fallen path{fill:#57a77e;stroke:#fff;stroke-width:2}.skill-leaf.forecast ellipse{fill:#fff;stroke:#d96b6e;stroke-width:2}.plant-label rect{fill:rgba(255,255,255,.82);stroke:rgba(255,255,255,.9);filter:drop-shadow(0 5px 8px rgba(42,82,68,.08))}.plant-label text{fill:#234f45;font-size:10px}.plant-label .plant-score{fill:#6d8880;font-size:7.5px}.forest-plant.selected .plant-label rect{stroke:#4ca58f;stroke-width:1.5}
/* Premium exhibition treatment. */
.forest-board{border-color:#244c55;background:#092934;box-shadow:0 22px 55px rgba(9,38,47,.2)}.forest-toolbar{color:#eaf8f5;background:linear-gradient(110deg,#0b3440,#104b54 58%,#0d3a47)!important;border-bottom-color:rgba(255,255,255,.1)}.forest-toolbar>div span{color:#72e0d1}.forest-toolbar>div b{color:#fff}.forest-toolbar nav{background:rgba(4,25,32,.35);border:1px solid rgba(255,255,255,.08);backdrop-filter:blur(12px)}.graph-card .forest-toolbar nav button{color:#91b4b6}.forest-toolbar nav button.active{color:#d9fff8;background:linear-gradient(135deg,rgba(66,190,165,.28),rgba(255,255,255,.08));border-color:rgba(111,225,204,.38);box-shadow:0 7px 18px rgba(0,15,20,.2),inset 0 1px rgba(255,255,255,.12)}.forest-toolbar nav button.future.active{color:#ffe7ac;background:linear-gradient(135deg,rgba(213,163,68,.28),rgba(255,255,255,.07));border-color:rgba(239,196,112,.38)}
.forest-scene{height:480px;background:radial-gradient(circle at 84% 14%,rgba(96,206,195,.2),transparent 24%),radial-gradient(circle at 50% 100%,rgba(37,143,112,.28),transparent 48%),linear-gradient(180deg,#0b3542 0%,#0a2b36 52%,#071e28 100%)}.forest-stars{fill:#bdfcf1;opacity:.75;filter:drop-shadow(0 0 5px #8cebdd)}.forest-orb{fill:#9ae0d3;opacity:.12;filter:drop-shadow(0 0 32px rgba(128,235,216,.6))}.forest-ridge.far{fill:#123f48;opacity:.8}.forest-depth{fill:#18534f;opacity:.62}.forest-horizon{opacity:1}.plant-shadow{fill:#000;opacity:.25;filter:blur(3px)}
.plant-stem{stroke:url(#trunkGold);stroke-width:7;filter:drop-shadow(0 4px 3px rgba(0,0,0,.2))}.forest-plant.flower .plant-stem{stroke:url(#trunkGold)}.plant-canopy{fill:url(#canopyEmerald);stroke:rgba(181,255,235,.24);stroke-width:2;opacity:.98;filter:url(#canopyGlow)}.forest-plant.palette-1 .plant-canopy{fill:url(#canopyTeal)}.forest-plant.palette-2 .plant-canopy{fill:url(#canopyBlue)}.forest-plant.fading .plant-canopy{fill:url(#canopyEmerald);opacity:.58}.forest-plant.flower .plant-canopy circle:nth-child(1),.forest-plant.flower .plant-canopy circle:nth-child(3),.forest-plant.flower .plant-canopy ellipse{fill:inherit}.forest-plant.selected .plant-canopy{stroke:#d8fff6;stroke-width:3;filter:url(#canopyGlow) drop-shadow(0 18px 18px rgba(0,0,0,.22))}
.skill-leaf.stable ellipse{fill:#66c8ff;stroke:#dff7ff;stroke-width:2.5;filter:drop-shadow(0 0 7px rgba(95,199,255,.65))}.skill-leaf.bud ellipse{fill:#ff737d;stroke:#ffe1e3;stroke-width:2.5;filter:drop-shadow(0 0 8px rgba(255,105,116,.7))}.skill-leaf.fallen path{fill:#72d3a2;stroke:#d9ffeb;filter:drop-shadow(0 0 5px rgba(79,194,135,.4))}.skill-leaf.forecast ellipse{fill:rgba(255,255,255,.08);stroke:#ffd27d;filter:drop-shadow(0 0 7px rgba(255,199,91,.5))}
.plant-label rect{fill:rgba(5,31,38,.7);stroke:rgba(202,255,241,.28);filter:drop-shadow(0 8px 12px rgba(0,0,0,.28));backdrop-filter:blur(10px)}.plant-label text{fill:#f3fffc;font-size:10px;letter-spacing:.2px}.plant-label .plant-score{fill:#9dd3cc;font-size:7.5px}.forest-plant.selected .plant-label rect{stroke:#9af3df;stroke-width:2}.forest-plant.selected .plant-label text{fill:#fff}.forest-legend{padding:11px 14px;margin:0 -4px -2px;color:#597178;background:#f8fbfa;border-radius:0 0 14px 14px}.forest-legend em{color:#879b9f}
/* Rotating past-present-forecast orbit. */
.orbit-board{overflow:hidden;background:linear-gradient(145deg,#fbfdff,#f6f9ff 52%,#fbf9ff);border:1px solid #dfe7f4;border-radius:20px;box-shadow:0 18px 48px rgba(50,76,135,.1)}.orbit-heading{display:flex!important;align-items:center!important;justify-content:space-between;padding:17px 20px!important;border-bottom:1px solid #e7edf7}.orbit-heading>div:first-child>span{color:#597fe0;font-size:8px;letter-spacing:1.6px}.orbit-heading h3{margin:4px 0 0;font-size:17px}.orbit-key{display:flex;gap:20px;color:#71809a;font-size:9px}.orbit-key span{display:flex;align-items:center;color:#71809a!important;font-size:9px!important;letter-spacing:0!important}.orbit-key i{display:inline-block;width:30px;height:2px;margin-right:7px;background:#6683c4}.orbit-key i.forecast{height:0;background:none;border-top:2px dashed #8c6bea}
.orbit-stage{position:relative;height:340px;overflow:hidden;background:radial-gradient(circle at 50% 38%,rgba(108,145,255,.17),transparent 25%),radial-gradient(circle at 50% 100%,rgba(148,111,238,.08),transparent 45%)}.orbit-stage:before{position:absolute;inset:0;content:'';opacity:.5;background-image:radial-gradient(circle,#9ab2f1 1px,transparent 1.5px);background-size:83px 73px;mask-image:linear-gradient(to bottom,#000,transparent 80%)}.orbit-rings{position:absolute;top:49%;left:50%;width:330px;height:230px;transform:translate(-50%,-50%)}.orbit-rings i{position:absolute;inset:0;border:1px solid rgba(100,132,221,.13);border-radius:50%;animation:orbitRingPulse 4s ease-in-out infinite}.orbit-rings i:nth-child(2){inset:20px;animation-delay:.5s}.orbit-rings i:nth-child(3){inset:42px;animation-delay:1s}.orbit-paths{position:absolute;inset:0;width:100%;height:100%}.orbit-paths path{fill:none;stroke:#7195ee;stroke-width:2.5}.orbit-paths path.forecast{stroke:#9a72eb;stroke-dasharray:9 8}.orbit-paths ellipse{fill:none;stroke:rgba(114,139,220,.2);stroke-width:1.5;stroke-dasharray:4 7}
.orbit-job{position:absolute;z-index:3;display:grid;justify-items:center;width:190px;padding:0;color:#33435f;text-align:center;background:none!important;border:0!important;transform:translate(-50%,-50%);transition:left .72s cubic-bezier(.22,.8,.24,1),top .72s cubic-bezier(.22,.8,.24,1),transform .72s cubic-bezier(.22,.8,.24,1),opacity .4s ease;cursor:pointer}.orbit-job.left{top:53%;left:14%;transform:translate(-50%,-50%) scale(.78)}.orbit-job.center{top:46%;left:50%;transform:translate(-50%,-50%) scale(1)}.orbit-job.right{top:53%;left:86%;transform:translate(-50%,-50%) scale(.78)}.job-sphere{position:relative;display:grid;place-items:center;width:92px;height:92px;margin-bottom:9px;color:#fff;background:radial-gradient(circle at 32% 25%,#b8d5ff 0,#6b93f4 32%,#405ed2 70%,#283b9d 100%);border:6px solid rgba(255,255,255,.84);border-radius:50%;box-shadow:0 0 0 8px rgba(91,124,224,.1),0 15px 30px rgba(54,77,163,.22),inset -10px -12px 20px rgba(29,40,120,.28),inset 8px 8px 16px rgba(255,255,255,.32);transition:width .72s ease,height .72s ease}.job-sphere:before{position:absolute;top:12px;left:18px;width:28px;height:13px;content:'';background:rgba(255,255,255,.26);border-radius:50%;transform:rotate(-25deg)}.job-sphere>i{font-size:27px}.orbit-job.center .job-sphere{width:142px;height:142px;box-shadow:0 0 0 12px rgba(91,124,224,.09),0 22px 48px rgba(54,77,163,.3),inset -15px -18px 28px rgba(29,40,120,.3),inset 10px 10px 22px rgba(255,255,255,.34)}.orbit-job.center .job-sphere>i{font-size:39px}.orbit-job.future .job-sphere{background:radial-gradient(circle at 32% 25%,#e5d5ff 0,#a87af2 35%,#7144dc 72%,#4b279e 100%)}.orbit-job b{font-size:13px}.orbit-job.center b{font-size:18px}.orbit-job small{margin-top:4px;color:#6d7a91;font-size:10px}.orbit-job em{margin-top:3px;color:#8b96a8;font-size:8px;font-style:normal}.orbit-job.future em{color:#8562d1}
.orbit-capabilities{position:relative;margin:0 18px 18px;padding:17px 18px 19px;background:rgba(255,255,255,.88);border:1px solid #e1e8f4;border-radius:16px;box-shadow:0 10px 26px rgba(49,75,128,.07)}.orbit-capabilities>header{display:flex;align-items:flex-end;justify-content:space-between}.orbit-capabilities>header span{color:#6d87d8;font-size:8px;letter-spacing:1.4px}.orbit-capabilities>header h3{margin:4px 0 0;font-size:15px}.orbit-capabilities>header>small{color:#8b97aa;font-size:9px}.capability-clusters{display:grid;grid-template-columns:repeat(auto-fit,minmax(190px,1fr));gap:10px;margin-top:14px}.graph-card .capability-clusters>button{display:grid;grid-template-columns:38px minmax(0,1fr) 25px;gap:9px;align-items:center;padding:11px;color:#354761;text-align:left;background:#f8faff;border:1px solid #e0e7f3;border-radius:13px;transition:transform .2s ease,box-shadow .2s ease,border-color .2s ease}.graph-card .capability-clusters>button:hover,.graph-card .capability-clusters>button.selected{transform:translateY(-3px);border-color:#9db4ee;box-shadow:0 10px 22px rgba(63,91,155,.12)}.capability-clusters>button>i{display:grid;place-items:center;width:38px;height:38px;color:#5378d6;background:#eaf0ff;border-radius:11px}.capability-clusters>button>span b,.capability-clusters>button>span small{display:block;overflow:hidden;white-space:nowrap;text-overflow:ellipsis}.capability-clusters>button>span b{font-size:11px}.capability-clusters>button>span small{margin-top:3px;color:#8190a5;font-size:8px}.capability-clusters>button>em{display:grid;place-items:center;width:25px;height:25px;color:#5675be;background:#edf2ff;border-radius:50%;font-size:9px;font-style:normal}.cluster-skills{display:flex!important;grid-column:1/-1;gap:5px;padding-top:8px;border-top:1px solid #e8edf6}.cluster-skills i{padding:4px 6px;color:#60718d;background:#fff;border:1px solid #e1e7f1;border-radius:6px;font-size:8px;font-style:normal}.cluster-skills i.appeared{color:#c84d57;background:#fff1f2;border-color:#f5c9cc}.cluster-skills i.disappeared{color:#32805d;background:#eef9f3;border-color:#c8e9d8}.cluster-skills i.stable{color:#3e72aa;background:#eff7ff;border-color:#cee3f4}.orbit-legend{margin-bottom:2px}
.orbit-job strong{margin-top:5px;padding:4px 8px;color:#5574bd;background:rgba(233,239,255,.9);border:1px solid #d7e1fa;border-radius:999px;font-size:8px}.orbit-job.center strong{color:#fff;background:linear-gradient(90deg,#6689e8,#7a67dc);border-color:transparent;box-shadow:0 5px 13px rgba(83,103,199,.22)}.orbit-job.left,.orbit-job.right{opacity:.68}.orbit-job.left:hover,.orbit-job.right:hover{opacity:1}.orbit-job.future .job-sphere{color:#7953d5;background:rgba(255,255,255,.9);border:2px dashed #9b75e5;box-shadow:0 0 0 9px rgba(151,111,230,.08),0 13px 30px rgba(94,64,158,.15)}.orbit-job.future.center .job-sphere{border-width:3px;box-shadow:0 0 0 13px rgba(151,111,230,.08),0 21px 42px rgba(94,64,158,.2)}
.orbit-change{position:absolute;z-index:4;display:flex;align-items:center;gap:8px;max-width:210px;padding:0;color:#49617e;pointer-events:none}.orbit-change>i{position:relative;flex:0 0 9px;width:9px;height:9px;background:#5e86e8;border:2px solid #fff;border-radius:50%;box-shadow:0 0 0 4px rgba(94,134,232,.14),0 0 12px rgba(94,134,232,.35)}.orbit-change>span{display:grid;gap:2px;min-width:0;padding-bottom:4px;border-bottom:1px solid rgba(91,127,213,.22)}.orbit-change small{color:#8391a8;font-size:7px}.orbit-change b{overflow:hidden;color:#435c82;font-size:9px;white-space:nowrap;text-overflow:ellipsis}.change-left{top:18%;left:29%}.change-right{top:18%;right:26%}.change-right>i{background:#946be4;box-shadow:0 0 0 4px rgba(148,107,228,.13),0 0 12px rgba(148,107,228,.32)}.change-right>span{border-bottom-style:dashed;border-bottom-color:rgba(143,103,220,.3)}.change-right small,.change-right b{color:#7657bd}
.orbit-capabilities{min-height:345px;padding-bottom:14px}.capability-radar{position:relative;height:275px;margin-top:5px;overflow:hidden}.radar-orbits{position:absolute;left:50%;bottom:-75px;width:80%;height:270px;transform:translateX(-50%)}.radar-orbits i{position:absolute;inset:0;border:1px solid rgba(102,132,205,.18);border-radius:50%}.radar-orbits i:nth-child(2){inset:35px 90px;border-style:dashed}.radar-center{position:absolute;bottom:7px;left:50%;z-index:2;display:grid;place-items:center;width:150px;height:92px;color:#fff;text-align:center;background:linear-gradient(145deg,#426cc6,#5e57c7);border:6px solid #fff;border-radius:75px 75px 18px 18px;box-shadow:0 13px 30px rgba(66,84,166,.22);transform:translateX(-50%)}.radar-center>i{font-size:19px}.radar-center b{font-size:11px}.radar-center small{color:#dce5ff;font-size:8px}
.graph-card .capability-radar>button{position:absolute;z-index:3;display:grid;grid-template-columns:34px minmax(70px,1fr) auto;gap:8px;align-items:center;width:178px;padding:9px 10px;color:#354761;text-align:left;background:rgba(255,255,255,.96);border:1px solid #dce5f3;border-radius:13px;box-shadow:0 9px 22px rgba(55,78,130,.1);transform:translate(-50%,-50%);transition:transform .22s ease,box-shadow .22s ease,border-color .22s ease}.graph-card .capability-radar>button:hover,.graph-card .capability-radar>button.selected{z-index:5;transform:translate(-50%,-56%);border-color:#8fa9e8;box-shadow:0 14px 30px rgba(55,78,130,.16)}.cluster-icon{display:grid;place-items:center;width:34px;height:34px;color:#5579d1;background:#edf2ff;border-radius:10px}.cluster-main b,.cluster-main small{display:block;overflow:hidden;white-space:nowrap;text-overflow:ellipsis}.cluster-main b{font-size:10px}.cluster-main small{margin-top:3px;color:#8492a6;font-size:8px}.capability-radar>button>strong{font-size:10px}.capability-radar>button>strong.rise{color:#d24e58}.capability-radar>button>strong.fall{color:#2f8a62}.capability-radar>button>strong.flat{color:#4a83b3}.capability-radar .cluster-skills{display:none!important;position:absolute;top:54px;left:0;min-width:178px;padding:8px;background:#fff;border:1px solid #e1e7f2;border-radius:9px;box-shadow:0 10px 20px rgba(55,78,130,.1)}.capability-radar>button:hover .cluster-skills,.capability-radar>button.selected .cluster-skills{display:flex!important}.capability-radar .cluster-skills i{white-space:nowrap}
.graph-card .capability-radar>button.appeared{color:#7d3239;background:linear-gradient(135deg,#fff,#fff3f3);border-color:#efb4b8;box-shadow:0 9px 22px rgba(205,76,84,.1)}.capability-radar>button.appeared .cluster-icon{color:#c94750;background:#ffe6e7}.graph-card .capability-radar>button.appeared:hover,.graph-card .capability-radar>button.appeared.selected{border-color:#df6269;box-shadow:0 14px 30px rgba(205,76,84,.2)}
.graph-card .capability-radar>button.disappeared{color:#285e48;background:linear-gradient(135deg,#fff,#f0faf5);border-color:#abdcc5;box-shadow:0 9px 22px rgba(50,139,97,.09)}.capability-radar>button.disappeared .cluster-icon{color:#27845b;background:#dcf5e8}.graph-card .capability-radar>button.disappeared:hover,.graph-card .capability-radar>button.disappeared.selected{border-color:#56ad82;box-shadow:0 14px 30px rgba(50,139,97,.18)}
.graph-card .capability-radar>button.stable{color:#315e82;background:linear-gradient(135deg,#fff,#f1f8fd);border-color:#b4d4e8;box-shadow:0 9px 22px rgba(61,128,174,.09)}.capability-radar>button.stable .cluster-icon{color:#347eac;background:#dff1fb}.graph-card .capability-radar>button.stable:hover,.graph-card .capability-radar>button.stable.selected{border-color:#5d9fc6;box-shadow:0 14px 30px rgba(61,128,174,.18)}
.skill-change-strip{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:9px;margin-top:13px}.skill-change-strip>div{min-width:0;padding:10px 11px;background:#fff;border:1px solid #e2e8f2;border-radius:12px}.skill-change-strip>div>header{display:flex;align-items:center;gap:8px}.skill-change-strip>div>header>i{display:grid;place-items:center;width:25px;height:25px;border-radius:8px;font-size:15px;font-style:normal;font-weight:900}.skill-change-strip>div>header span b,.skill-change-strip>div>header span small{display:block}.skill-change-strip>div>header span b{font-size:9px}.skill-change-strip>div>header span small{margin-top:2px;color:#8794a7;font-size:7px}.skill-change-strip>div>div{display:flex;flex-wrap:wrap;gap:5px;margin-top:8px}.graph-card .skill-change-strip button{padding:4px 7px;background:#f7f9fc;border:1px solid transparent;border-radius:6px;font-size:8px}.skill-change-strip em{padding:4px 6px;color:#7c899b;font-size:8px;font-style:normal}.skill-change-strip .appeared{background:linear-gradient(135deg,#fff,#fff4f4);border-color:#f1c2c5}.skill-change-strip .appeared>header>i,.skill-change-strip .appeared button{color:#c8414a;background:#ffe4e6;border-color:#f2b9bd}.skill-change-strip .stable{background:linear-gradient(135deg,#fff,#f2f8fd);border-color:#c8dfed}.skill-change-strip .stable>header>i,.skill-change-strip .stable button{color:#397ca7;background:#e1f1fb;border-color:#bbdcec}.skill-change-strip .disappeared{background:linear-gradient(135deg,#fff,#f1faf5);border-color:#bce2cf}.skill-change-strip .disappeared>header>i,.skill-change-strip .disappeared button{color:#287d56;background:#dcf4e7;border-color:#afe0c6}
/* Large central stage with the selected period's skills orbiting around it. */
.orbit-stage{height:570px}.orbit-rings{top:48%;width:500px;height:390px}.orbit-job{z-index:5;width:240px}.orbit-job.center{top:48%;left:50%}.orbit-job.left{top:48%;left:8%;transform:translate(-50%,-50%) scale(.62)}.orbit-job.right{top:48%;left:92%;transform:translate(-50%,-50%) scale(.62)}.orbit-job.left,.orbit-job.right{opacity:.58}.orbit-job.center .job-sphere{width:210px;height:210px;border-width:9px;box-shadow:0 0 0 17px rgba(91,124,224,.08),0 30px 68px rgba(54,77,163,.34),inset -20px -24px 36px rgba(29,40,120,.3),inset 14px 14px 28px rgba(255,255,255,.36)}.orbit-job.center .job-sphere>i{font-size:55px}.orbit-job.center b{font-size:23px}.orbit-job.center strong{padding:5px 11px;font-size:9px}.orbit-job.center small{font-size:11px}.orbit-job.center em{font-size:9px}.orbit-job:not(.center) .job-sphere{width:82px;height:82px}.orbit-paths{height:66%;top:18%}.change-left{top:7%;left:24%}.change-right{top:7%;right:23%}
.selected-skill-orbit{position:absolute;z-index:2;inset:20px 11% 25px}.skill-ring{position:absolute;top:50%;left:50%;border:1px solid rgba(100,130,215,.16);border-radius:50%;transform:translate(-50%,-50%)}.skill-ring.ring-one{width:58%;height:49%}.skill-ring.ring-two{width:76%;height:68%;border-style:dashed}.skill-ring.ring-three{width:94%;height:88%;opacity:.55}.selected-skill-orbit>button{position:absolute;z-index:3;display:grid;grid-template-columns:25px auto;gap:1px 7px;align-items:center;min-width:108px;padding:7px 10px;color:#3d5875;text-align:left;background:rgba(255,255,255,.94);border:1px solid #dce5f3;border-radius:999px;box-shadow:0 8px 20px rgba(54,77,126,.1);transform:translate(-50%,-50%);animation:orbitSkillIn .4s ease-out both;cursor:pointer}.selected-skill-orbit>button:hover{z-index:7;transform:translate(-50%,-56%) scale(1.05);box-shadow:0 13px 26px rgba(54,77,126,.18)}.selected-skill-orbit>button>span{grid-row:1/3;display:grid;place-items:center;width:25px;height:25px;border-radius:50%;font-size:13px;font-weight:900}.selected-skill-orbit>button>b{max-width:105px;overflow:hidden;font-size:9px;white-space:nowrap;text-overflow:ellipsis}.selected-skill-orbit>button>small{max-width:105px;overflow:hidden;color:#8a97aa;font-size:7px;white-space:nowrap;text-overflow:ellipsis}.selected-skill-orbit>button.appeared{color:#b43d46;border-color:#efb4b8}.selected-skill-orbit>button.appeared>span{color:#c83f49;background:#ffe3e5}.selected-skill-orbit>button.stable{color:#356f99;border-color:#b8d8ea}.selected-skill-orbit>button.stable>span{color:#3a82af;background:#e0f1fb}.selected-skill-orbit>button.disappeared{color:#287451;border-color:#b5dfca}.selected-skill-orbit>button.disappeared>span{color:#2d865d;background:#def5e9}.orbit-capabilities{min-height:0}.capability-radar{display:none}
.selected-skill-orbit>button{position:absolute;animation:none;transition:left .55s cubic-bezier(.22,.8,.24,1),top .55s cubic-bezier(.22,.8,.24,1),transform .2s ease,box-shadow .2s ease,border-color .2s ease}.selected-skill-orbit>button>em{position:absolute;top:-8px;right:9px;padding:3px 6px;background:#fff;border:1px solid currentColor;border-radius:999px;font-size:7px;font-style:normal;font-weight:900;letter-spacing:.3px;box-shadow:0 3px 8px rgba(50,73,112,.08)}.selected-skill-orbit>button.appeared>em{color:#c83f49;background:#fff0f1}.selected-skill-orbit>button.disappeared>em{color:#2d865d;background:#eefaf4}.selected-skill-orbit>button.stable>em{color:#3a82af;background:#eef8fd}
.selected-skill-orbit>button.appeared{animation:skillRiseUp .62s cubic-bezier(.2,.82,.25,1) both}.selected-skill-orbit>button.appeared>em{animation:trendBadgeRise .62s cubic-bezier(.2,.82,.25,1) both}
@keyframes skillRiseUp{0%{opacity:.2;transform:translate(-50%,calc(-50% + 24px)) scale(.94);box-shadow:0 2px 8px rgba(200,63,73,.05)}65%{opacity:1;transform:translate(-50%,calc(-50% - 5px)) scale(1.02);box-shadow:0 16px 30px rgba(200,63,73,.2)}100%{opacity:1;transform:translate(-50%,-50%) scale(1);box-shadow:0 8px 20px rgba(200,63,73,.12)}}
@keyframes trendBadgeRise{0%{opacity:0;transform:translateY(7px)}55%{opacity:0}100%{opacity:1;transform:translateY(0)}}
@keyframes orbitSkillIn{from{opacity:0}to{opacity:1}}
/* Fixed timeline + movable capability lens. */
.hybrid-board{overflow:hidden;background:linear-gradient(145deg,#fbfdff,#f7f9ff 58%,#fcfaff);border:1px solid #dfe7f4;border-radius:20px;box-shadow:0 18px 48px rgba(50,76,135,.1)}.hybrid-heading{display:flex!important;align-items:center!important;justify-content:space-between;padding:17px 20px!important;border-bottom:1px solid #e6ecf6}.hybrid-heading>div:first-child span{color:#5b80dd;font-size:8px;letter-spacing:1.6px}.hybrid-heading h3{margin:4px 0 2px;font-size:17px}.hybrid-heading>div:first-child small{color:#8995a8;font-size:9px}
.hybrid-canvas{position:relative;height:610px;overflow:hidden;background:radial-gradient(circle at 50% 70%,rgba(103,136,230,.12),transparent 25%),linear-gradient(180deg,#fbfdff,#f6f9ff)}.fixed-stages{position:absolute;z-index:7;top:10px;left:10%;display:grid;grid-template-columns:repeat(3,1fr);width:80%}.fixed-stages button{display:grid;justify-items:center;padding:7px;color:#7a879b;background:none;border:0;cursor:pointer}.fixed-stages button small{font-size:7px;font-weight:900;letter-spacing:1.2px}.fixed-stages button b{margin-top:2px;font-size:11px}.fixed-stages button em{margin-top:2px;font-size:8px;font-style:normal}.fixed-stages button.active{color:#466bd0}.fixed-stages button.future.active{color:#8056d1}
.evolution-curves{position:absolute;z-index:1;inset:48px 0 0;width:100%;height:500px}.curve-row{cursor:pointer;transition:opacity .2s ease}.curve-row.dimmed{opacity:.12}.curve-row path{fill:none;stroke-width:4;stroke-linecap:round;vector-effect:non-scaling-stroke;transition:stroke-width .2s ease,filter .2s ease}.curve-row.stable .fact-line{stroke:#4b91bd}.curve-row.appeared .fact-line{stroke:#df6269}.curve-row.disappeared .fact-line{stroke:#43a276}.curve-row .forecast-line{stroke:#8d68dc;stroke-width:3;stroke-dasharray:10 8}.curve-row.selected path{stroke-width:7;filter:drop-shadow(0 4px 5px rgba(65,87,150,.2))}.curve-name{fill:#5c6e86;font-size:12px;font-weight:800}.curve-point circle{fill:#fff;stroke-width:4;vector-effect:non-scaling-stroke}.curve-row.stable .curve-point circle{stroke:#4b91bd}.curve-row.appeared .curve-point circle{stroke:#df6269}.curve-row.disappeared .curve-point circle{stroke:#43a276}.curve-point.future circle{stroke:#8d68dc}.curve-point text{fill:#53657d;font-size:10px;font-weight:900}.stage-guide{stroke:#6684db;stroke-width:1.5;stroke-dasharray:4 7;opacity:.26;transition:x1 .65s cubic-bezier(.22,.8,.24,1),x2 .65s cubic-bezier(.22,.8,.24,1)}
.stage-anchor-ball{position:absolute;z-index:3;top:67%;display:grid;place-items:center;width:68px;height:68px;color:#5a77be;background:rgba(255,255,255,.82);border:2px solid #b8c9ef;border-radius:50%;box-shadow:0 8px 22px rgba(64,84,145,.12);transform:translate(-50%,-50%);transition:opacity .3s ease,transform .3s ease;cursor:pointer}.stage-anchor-ball i{font-size:19px}.stage-anchor-ball small{position:absolute;top:73px;width:100px;color:#77859a;font-size:8px}.stage-anchor-ball.future{color:#815bd2;border-style:dashed;border-color:#aa8ae8}.stage-anchor-ball.active{opacity:0;transform:translate(-50%,-50%) scale(.65);pointer-events:none}
.stage-lens{position:absolute;z-index:6;top:67%;display:grid;justify-items:center;width:190px;padding:0;color:#334661;text-align:center;background:none;border:0;transform:translate(-50%,-50%);transition:left .68s cubic-bezier(.22,.8,.24,1)}.stage-lens>span{display:grid;place-items:center;width:148px;height:148px;color:#fff;background:radial-gradient(circle at 32% 25%,rgba(211,229,255,.95),#6d93ec 34%,#4565d0 72%,#2e419f);border:8px solid rgba(255,255,255,.9);border-radius:50%;box-shadow:0 0 0 13px rgba(91,124,224,.08),0 24px 48px rgba(54,77,163,.28),inset -14px -17px 25px rgba(29,40,120,.28)}.stage-lens>span i{font-size:39px}.stage-lens b{margin-top:7px;font-size:15px}.stage-lens strong{margin-top:4px;padding:4px 8px;color:#fff;background:linear-gradient(90deg,#6689e8,#7a67dc);border-radius:999px;font-size:8px}.stage-lens small{margin-top:4px;color:#78869b;font-size:8px}.stage-lens.future>span{color:#7d58d1;background:rgba(255,255,255,.92);border:3px dashed #a482e8;box-shadow:0 0 0 12px rgba(151,111,230,.08),0 20px 42px rgba(94,64,158,.18)}
.lens-skills{position:absolute;z-index:5;inset:0}.lens-skills>button{position:absolute;display:flex;align-items:center;gap:6px;padding:6px 9px;color:#3d5875;background:rgba(255,255,255,.96);border:1px solid #dce5f3;border-radius:999px;box-shadow:0 7px 16px rgba(54,77,126,.1);transform:translate(-50%,-50%);transition:left .65s cubic-bezier(.22,.8,.24,1),top .45s ease,transform .2s ease;cursor:pointer}.lens-skills>button:hover{transform:translate(-50%,-56%) scale(1.04)}.lens-skills button i{font-size:7px;font-style:normal;font-weight:900}.lens-skills button b{max-width:105px;overflow:hidden;font-size:9px;white-space:nowrap;text-overflow:ellipsis}.lens-skills button.appeared{color:#bd424b;border-color:#efb6ba}.lens-skills button.stable{color:#3979a3;border-color:#bdd9e9}.lens-skills button.disappeared{color:#2d7d58;border-color:#b9dfcc}.lens-skills button.appeared{animation:skillRiseUp .62s cubic-bezier(.2,.82,.25,1) both}.hybrid-skill-strip{margin:12px 16px 16px}
@keyframes orbitRingPulse{0%,100%{opacity:.35;transform:scale(.96)}50%{opacity:.8;transform:scale(1.04)}}
@keyframes forestPlantIn{from{opacity:0;transform:translateY(14px)}to{opacity:1;transform:translateY(0)}}
@keyframes budGrow{from{opacity:0;transform:scale(.2)}to{opacity:1;transform:scale(1)}}
@keyframes leafFall{0%{opacity:0;transform:translate(-12px,-70px) rotate(-25deg)}70%{opacity:1;transform:translate(6px,4px) rotate(12deg)}100%{opacity:1;transform:translate(0,0) rotate(0)}}
@keyframes forecastBud{from{opacity:.4;transform:scale(.9)}to{opacity:.8;transform:scale(1.04)}}
@keyframes forestStars{0%,100%{opacity:.42}50%{opacity:.9}}
.forest-stars{animation:forestStars 4s ease-in-out infinite}.forest-orb{animation:forestStars 6s ease-in-out infinite reverse}
@keyframes routeDraw{from{stroke-dashoffset:1200;opacity:0}to{stroke-dashoffset:0;opacity:.62}}
@keyframes routeDrawActive{from{stroke-dashoffset:1200;opacity:0}to{stroke-dashoffset:0;opacity:1}}
@keyframes forecastRouteDraw{0%{stroke-dashoffset:120;opacity:0}35%{opacity:.2}100%{stroke-dashoffset:0;opacity:.52}}
@keyframes capabilityNodeIn{from{opacity:0;transform:translate(-50%,-42%) scale(.94)}to{opacity:1;transform:translate(-50%,-50%) scale(1)}}
.evolution-links path:not(.forecast){stroke-dasharray:1200;stroke-dashoffset:1200;animation:routeDraw .82s cubic-bezier(.3,.7,.25,1) forwards}.evolution-links path.forecast{animation:forecastRouteDraw 1.05s ease-out forwards}.evolution-links path.active{stroke-width:4;opacity:1;filter:drop-shadow(0 3px 4px rgba(31,76,84,.18))}.evolution-links path.active:not(.forecast){animation-name:routeDrawActive}.evolution-links path.dimmed{opacity:.1!important;filter:none}
.free-node{opacity:0;animation:capabilityNodeIn .42s ease-out forwards}.free-node.dimmed{opacity:.22!important;filter:grayscale(.25);box-shadow:none}.free-node.selected{z-index:5;animation:none;opacity:1;transform:translate(-50%,-50%) scale(1.04)}
@media(prefers-reduced-motion:reduce){.evolution-links path,.free-node{animation:none!important;stroke-dashoffset:0;opacity:1}}
@media(max-width:1050px){.graph-stage{height:360px}}
@media(max-width:760px){.graph-stage{height:330px}.summary-strip button{flex:1 1 42%}}
@media(max-width:760px){.block-skills{grid-template-columns:1fr}.capability-detail>header{grid-template-columns:1fr 30px}.block-score{display:none}.block-skills>button{grid-template-columns:1fr auto auto 10px}}
@media(max-width:900px){.evolution-board{overflow-x:auto}.board-periods,.evolution-lane,.free-periods,.free-canvas{min-width:860px}.board-legend{align-items:flex-start;flex-wrap:wrap}.board-legend em{width:100%;margin-left:0}}
@media(max-width:900px){.orbit-board{overflow-x:auto}.orbit-heading,.orbit-stage,.orbit-capabilities{min-width:900px}}
/* Personal impact is a compact decision card, not a full-width banner. */
.insight-grid{align-items:start;grid-template-columns:.9fr 1.35fr}
.impact-card{align-self:start;display:grid;grid-template-columns:minmax(220px,1.15fr) auto;gap:18px 24px;padding:24px;color:#173f49;background:linear-gradient(135deg,#ffffff 0%,#f2faf9 100%);border-left:4px solid #18a7a9;box-shadow:0 8px 28px rgba(30,67,76,.055)}
.impact-copy span{color:#1aa6ad}.impact-copy h2{font-size:22px}.impact-copy p{margin:8px 0 0;color:#627b81;font-size:13px;line-height:1.65}.impact-copy p b{color:#cf645e}
.impact-scores{gap:10px;justify-content:flex-end}.impact-scores div{min-width:76px;padding:10px 12px;color:#48666d;background:#edf5f5;border:0;border-radius:10px}.impact-scores div small{font-size:10px}.impact-scores div b{color:#224f59;font-size:22px}.impact-scores .current{color:#0c8377;background:#dff5ef;border:0}.impact-scores .current b{color:#0b8879}.score-change{display:grid;place-items:center;gap:2px;color:#c65c56;font-size:11px;font-weight:800}.score-change i{font-size:13px}
.impact-card .gap{grid-column:1/-1;align-items:center;padding-top:15px;border-top:1px solid #dfebeb}.impact-card .gap small{width:auto;margin-right:4px;color:#607a80;font-weight:800}.impact-card .gap span{color:#946514;background:#fff2d9}.impact-card .gap button{width:auto;margin:0 0 0 auto;padding:8px 13px;color:#087985;background:#e1f3f4;border-radius:8px;cursor:pointer}.impact-card .gap button i{margin-right:5px}
@media(max-width:1050px){.insight-grid{grid-template-columns:1fr}.impact-card{grid-template-columns:1fr auto}}
@media(max-width:620px){.impact-card{grid-template-columns:1fr}.impact-scores{justify-content:flex-start}.impact-card .gap{grid-column:1}.impact-card .gap button{width:100%;margin-top:6px}}
/* A linear reading flow: impact first, then three market insights. */
.insight-grid{display:grid;grid-template-columns:1fr;gap:14px;margin-top:16px}
.insight-grid .impact-card,.insight-grid .story-card{margin-top:0}
.impact-card{grid-template-columns:minmax(260px,1.25fr) auto minmax(320px,1fr);gap:22px;align-items:center;padding:20px 24px}
.impact-card .gap{grid-column:auto;padding:0 0 0 22px;border-top:0;border-left:1px solid #dbe9e9}
.story-card{padding:22px 24px}
.story-card header{display:flex;align-items:flex-end;justify-content:space-between;gap:30px}.story-card header p{max-width:560px;margin:0;color:#647c82;font-size:12px;line-height:1.65;text-align:right}
.story-card ul{display:grid;grid-template-columns:repeat(3,1fr);gap:12px;margin:18px 0 0}
.story-card li{align-items:flex-start;padding:16px;background:#f6f9f9;border:0;border-radius:12px}
.story-card li>i{flex:0 0 38px}
.table-card{margin-top:14px}
@media(max-width:1100px){.impact-card{grid-template-columns:1fr auto}.impact-card .gap{grid-column:1/-1;padding:14px 0 0;border-top:1px solid #dbe9e9;border-left:0}}
@media(max-width:760px){.story-card header{align-items:flex-start;flex-direction:column;gap:8px}.story-card header p{text-align:left}.story-card ul{grid-template-columns:1fr}.impact-card{grid-template-columns:1fr}.impact-card .gap{grid-column:1}.impact-scores{justify-content:flex-start}}
/* Match the candidate profile hero palette. */
.hero{color:#173d49;background:linear-gradient(120deg,#e2f7f9,#fff);border:1px solid #cee7ea;box-shadow:none}
.hero span{color:#0e8297}.hero p{color:#58727a}.demo-badge{color:#0b7888;background:#fff;border:1px solid #c8e4e7}
.control-panel{grid-template-columns:minmax(280px,1fr) 1.15fr auto}.auto-compare{display:grid;grid-template-columns:32px 1fr;column-gap:10px;align-items:center;padding:4px 18px;border-left:1px solid #e2e9ea}.auto-compare i{grid-row:1/3;display:grid;place-items:center;width:32px;height:32px;color:#0b8793;background:#e3f5f6;border-radius:9px}.auto-compare span{color:#789096;font-size:10px}.auto-compare b{font-size:12px}
.state-track{display:grid;grid-template-columns:minmax(0,1fr) 68px minmax(0,1.08fr) 68px minmax(0,1fr);gap:12px;align-items:stretch;margin:22px 0 20px;padding:0;background:transparent;border:0}
.stage-card{position:relative;display:grid!important;grid-template-columns:46px minmax(0,1fr)!important;gap:12px!important;align-items:center!important;min-height:78px;padding:15px 16px;background:#fff;border:1px solid #e2eaea;border-radius:13px;box-shadow:0 5px 16px rgba(29,72,82,.055)}
.stage-icon{display:grid;place-items:center;width:46px;height:46px;color:#70878d;background:#edf2f2;border-radius:12px}.stage-icon i{grid-row:auto!important;color:inherit!important;font-size:17px}.stage-copy{display:grid;gap:3px;min-width:0}.stage-copy small{color:#84969b;font-size:9px;font-weight:900;letter-spacing:1px}.stage-copy b{overflow:hidden;color:#284b54;font-size:15px;white-space:nowrap;text-overflow:ellipsis}.stage-copy em{color:#839398;font-size:10px;font-style:normal}.stage-tag{position:absolute;top:10px;right:10px;padding:3px 6px;color:#72868b;background:#f1f5f5;border-radius:5px;font-size:8px;font-weight:800}
.stage-card.current{background:linear-gradient(135deg,#e6f8f7,#f8fdfd);border-color:#a9ddda;box-shadow:0 8px 20px rgba(17,137,145,.11)}.stage-card.current .stage-icon{color:#fff;background:linear-gradient(145deg,#1195a0,#087887)}.stage-card.current .stage-copy small,.stage-card.current .stage-copy b{color:#087683}.stage-card.current .stage-tag{color:#087c86;background:#d3f0ee}
.stage-card.forecast{background:linear-gradient(135deg,#fffaf0,#fff);border-color:#efdfbd}.stage-card.forecast .stage-icon{color:#a86b0d;background:#fff0d3}.stage-card.forecast .stage-copy small,.stage-card.forecast .stage-copy b{color:#9b620b}.stage-card.forecast .stage-tag{color:#9c670f;background:#fff0d1}
.forecast-entry{width:100%;color:inherit;text-align:left;cursor:pointer}.forecast-entry:hover{border-color:#dfbd78;box-shadow:0 10px 24px rgba(181,120,25,.13);transform:translateY(-2px)}.forecast-entry:focus-visible{outline:2px solid #d69a36;outline-offset:3px}.entry-arrow{position:absolute;right:14px;bottom:11px;color:#bd7d19;font-size:10px;animation:entry-bounce 1.8s ease-in-out infinite}@keyframes entry-bounce{0%,100%{transform:translateY(0)}50%{transform:translateY(3px)}}
.stage-arrow{display:flex!important;align-items:center!important;justify-content:center;flex-direction:column;gap:5px!important;color:#5fa5ac}.stage-arrow i{grid-row:auto!important;color:inherit!important;font-size:16px}.stage-arrow small{color:#7e969b;font-size:9px;white-space:nowrap}.future-arrow{color:#d39a3c}
@media(max-width:900px){.state-track{grid-template-columns:1fr}.stage-arrow{min-height:28px;transform:rotate(90deg)}.stage-arrow small{display:none}}
@media(max-width:760px){.auto-compare{border-left:0}.stage-card{padding:14px}.stage-tag{position:static;grid-column:2;justify-self:start}}
.prediction-card{margin-top:16px;padding:26px;background:#fff;border-radius:18px;box-shadow:0 8px 28px rgba(30,67,76,.055)}.prediction-header{display:flex;align-items:flex-end;justify-content:space-between;gap:24px}.prediction-header span,.panel-title small{color:#21a8b4;font-size:9px;font-weight:900;letter-spacing:1.5px}.prediction-header h2{margin:6px 0 4px}.prediction-header p{margin:0;color:#71868c;font-size:12px}.prediction-note{padding:8px 11px;color:#6d8085;background:#f4f7f7;border-radius:8px;font-size:10px}.prediction-note i{margin-right:5px;color:#1593a0}.prediction-grid{display:grid;grid-template-columns:.92fr 1.2fr;gap:16px;margin-top:20px}.discovered-panel,.forecast-panel{padding:20px;border:1px solid #e2ebec;border-radius:15px}.discovered-panel{background:#fbfdfd}.forecast-panel{background:linear-gradient(135deg,#fffaf0,#fff)}.panel-title{display:flex;align-items:flex-start;justify-content:space-between;gap:16px}.panel-title h3{margin:5px 0 0;font-size:17px}.fact-label,.forecast-label{padding:5px 8px;border-radius:6px;font-size:9px;font-weight:800}.fact-label{color:#087b86;background:#def3f2}.forecast-label{color:#9d650b;background:#ffedcb}.emerging-list{display:grid;gap:8px;margin-top:15px}.emerging-item{display:grid;grid-template-columns:38px 1fr auto;gap:11px;align-items:center;width:100%;padding:12px;color:#244b55;text-align:left;background:#fff;border:1px solid #e4ecec;border-radius:11px;cursor:pointer}.emerging-item:hover{border-color:#91cfd2;box-shadow:0 5px 14px rgba(24,100,111,.07)}.job-symbol{display:grid;place-items:center;width:38px;height:38px;color:#0b8795;background:#e5f5f5;border-radius:10px}.job-content,.job-content b,.job-content small,.job-content em{display:block}.job-content small{margin-top:3px;color:#71868b;font-size:10px}.job-content em{margin-top:6px;color:#8b9b9f;font-size:9px;font-style:normal}.emerging-score{text-align:right}.emerging-score small,.emerging-score b{display:block}.emerging-score small{color:#8a9a9e;font-size:8px}.emerging-score b{margin-top:2px;color:#0a8390;font-size:18px}.text-action{margin-top:13px;color:#0b8290;background:none;border:0;cursor:pointer}.text-action i{margin-left:5px}.forecast-lead{display:grid;grid-template-columns:42px 1fr auto;gap:13px;align-items:center;margin-top:15px;padding:15px;background:#fff;border:1px solid #f0dfbd;border-radius:12px}.forecast-lead>span{display:grid;place-items:center;width:42px;height:42px;color:#a76d12;background:#fff0d4;border-radius:11px}.forecast-lead b{font-size:14px}.forecast-lead p{margin:4px 0 0;color:#7b898c;font-size:10px;line-height:1.5}.forecast-lead>strong{color:#a86c0c;font-size:24px}.forecast-lead>strong small{font-size:12px}.forecast-lead>strong em{display:block;color:#9a8d76;font-size:8px;font-style:normal;text-align:center}.forecast-items{display:grid;grid-template-columns:repeat(3,1fr);gap:8px;margin-top:10px}.forecast-items>div{position:relative;display:grid;grid-template-columns:30px 1fr;gap:9px;padding:12px;background:rgba(255,255,255,.72);border:1px solid #f1e6cf;border-radius:10px}.forecast-items>div>i{display:grid;place-items:center;width:30px;height:30px;color:#aa7017;background:#fff2dc;border-radius:8px}.forecast-items span b,.forecast-items span small{display:block}.forecast-items span b{font-size:11px}.forecast-items span small{margin-top:4px;color:#829094;font-size:9px;line-height:1.45}.forecast-items em{position:absolute;top:8px;right:8px;color:#ad741e;font-size:9px;font-style:normal;font-weight:800}.forecast-footer{display:flex;align-items:center;gap:8px;margin-top:12px;padding-top:12px;color:#7f898b;border-top:1px solid #eee2cb;font-size:9px}.forecast-footer>i{color:#b1781d}.forecast-footer button{margin-left:auto;color:#96600d;background:none;border:0;font-weight:800;cursor:pointer}
@media(max-width:1050px){.prediction-grid{grid-template-columns:1fr}.forecast-items{grid-template-columns:1fr 1fr 1fr}}
@media(max-width:760px){.prediction-card{padding:20px}.prediction-header{align-items:flex-start;flex-direction:column}.forecast-items{grid-template-columns:1fr}.forecast-lead{grid-template-columns:42px 1fr}.forecast-lead>strong{grid-column:2}.forecast-footer{align-items:flex-start;flex-wrap:wrap}.forecast-footer button{margin-left:0}}
/* Prediction workspace: one dominant forecast and one market-signal stream. */
.prediction-card{scroll-margin-top:86px;padding:30px;background:#fff;transition:box-shadow .35s ease,transform .35s ease}.prediction-card.focused{box-shadow:0 0 0 3px rgba(27,169,176,.22),0 18px 42px rgba(22,100,111,.14);transform:translateY(-2px)}.prediction-header{align-items:flex-start}.prediction-header h2{font-size:24px}.prediction-note{color:#6f8287;background:transparent;border:1px solid #dfe9ea}.prediction-grid{grid-template-columns:minmax(0,1.55fr) minmax(330px,.75fr);gap:18px;margin-top:22px}
.forecast-panel{position:relative;order:1;min-height:430px;padding:27px;color:#fff;overflow:hidden;background:linear-gradient(135deg,#123d4a 0%,#0d6874 58%,#168d92 100%);border:0;border-radius:18px;box-shadow:0 16px 34px rgba(15,83,94,.18)}.forecast-panel:before{position:absolute;right:-110px;bottom:-165px;width:430px;height:430px;content:'';border:1px solid rgba(255,255,255,.12);border-radius:50%}.forecast-panel:after{position:absolute;right:-15px;bottom:-78px;width:260px;height:260px;content:'';border:1px dashed rgba(255,255,255,.15);border-radius:50%}.forecast-top,.forecast-hero,.trend-path,.forecast-footer{position:relative;z-index:1}.forecast-top{display:flex;align-items:center;justify-content:space-between}.forecast-top span{color:#82e1e3;font-size:9px;font-weight:900;letter-spacing:1.7px}.forecast-top em{padding:5px 8px;color:#d2eff0;background:rgba(255,255,255,.09);border:1px solid rgba(255,255,255,.14);border-radius:999px;font-size:9px;font-style:normal}.forecast-hero{display:grid;grid-template-columns:1fr auto;gap:28px;align-items:end;margin-top:32px}.forecast-hero small{color:#b8dde0;font-size:11px}.forecast-hero h3{margin:7px 0 8px;color:#fff;font-size:30px;letter-spacing:1px}.forecast-hero p{max-width:540px;margin:0;color:#c8e2e4;font-size:12px;line-height:1.7}.forecast-hero>strong{display:grid;grid-template-columns:auto auto;align-items:end;line-height:1}.forecast-hero>strong b{font-size:52px}.forecast-hero>strong span{padding-bottom:6px;font-size:18px}.forecast-hero>strong em{grid-column:1/-1;margin-top:5px;color:#b9dadd;font-size:9px;font-style:normal;text-align:right}
.trend-path{display:grid;grid-template-columns:repeat(3,1fr);gap:0;margin-top:38px;border-top:1px solid rgba(255,255,255,.2)}.trend-step{position:relative;display:grid;grid-template-columns:30px 1fr;gap:9px;padding:25px 18px 16px 0}.trend-step:not(:last-child){border-right:1px solid rgba(255,255,255,.13)}.trend-step>span{position:absolute;top:-8px;left:0;padding-right:8px;color:#75dadd;background:#12616d;font-size:9px}.trend-step>i{display:grid;place-items:center;width:30px;height:30px;color:#103f49;background:#89e0d4;border-radius:9px}.trend-step div b,.trend-step div small{display:block}.trend-step div b{color:#fff;font-size:11px}.trend-step div small{margin-top:5px;color:#b9d8da;font-size:9px;line-height:1.45}.trend-step>em{position:absolute;top:25px;right:12px;color:#9ce8dc;font-size:9px;font-style:normal;font-weight:900}.forecast-footer{display:flex;align-items:center;justify-content:space-between;gap:15px;margin-top:21px;padding-top:16px;color:#b9d7da;border-top:1px solid rgba(255,255,255,.13);font-size:9px}.forecast-footer span i{margin-right:5px;color:#94e0d6}.forecast-footer button{color:#fff;background:transparent;border:0;font-size:10px;font-weight:800;cursor:pointer}
.discovered-panel{order:2;padding:25px;background:#f7f9f8;border:0;border-radius:18px}.discovery-heading{display:flex;align-items:flex-start;justify-content:space-between;gap:15px}.discovery-heading>div small{color:#17a1ad;font-size:9px;font-weight:900;letter-spacing:1.5px}.discovery-heading h3{margin:6px 0 6px;font-size:18px}.discovery-heading p{margin:0;color:#788b90;font-size:10px;line-height:1.55}.discovery-heading>span{color:#0c8290;font-size:28px;font-weight:900;line-height:1}.discovery-heading>span small{display:block;margin-top:4px;color:#8a999d;font-size:8px;text-align:right}.emerging-list{gap:0;margin-top:18px;border-top:1px solid #dce6e6}.emerging-item{grid-template-columns:28px 1fr 28px;gap:10px;padding:17px 0;background:transparent;border:0;border-bottom:1px solid #dce6e6;border-radius:0}.emerging-item:hover{padding-left:8px;background:transparent;border-color:#b5d5d7;box-shadow:none}.discovery-index{align-self:start;color:#a1b0b3;font-size:10px;font-weight:900}.job-content small{margin:0;color:#15919d;font-size:8px;font-weight:900}.job-content b{margin-top:4px;color:#234952;font-size:13px}.job-content em{margin-top:5px;color:#72868b;font-size:9px;font-style:normal;line-height:1.45}.job-content i{display:block;margin-top:7px;color:#9aa7aa;font-size:8px;font-style:normal}.item-arrow{display:grid;place-items:center;width:27px;height:27px;color:#178c97;background:#e2f1f1;border-radius:50%}.text-action{display:flex;align-items:center;justify-content:space-between;width:100%;margin-top:17px;padding:10px 0 0;color:#0c8290;font-weight:800;border-top:0}
@media(max-width:1050px){.prediction-grid{grid-template-columns:1fr}.discovered-panel{order:2}.forecast-panel{min-height:auto}.trend-path{grid-template-columns:repeat(3,1fr)}}
@media(max-width:760px){.prediction-card{padding:20px}.prediction-note{display:none}.forecast-panel{padding:22px}.forecast-hero{grid-template-columns:1fr;margin-top:24px}.forecast-hero h3{font-size:25px}.forecast-hero>strong{justify-self:start}.trend-path{grid-template-columns:1fr;margin-top:28px}.trend-step:not(:last-child){border-right:0;border-bottom:1px solid rgba(255,255,255,.12)}.forecast-footer{align-items:flex-start;flex-direction:column}}
@media(max-width:760px){.graph-card>header{gap:14px;flex-direction:column}.map-mode{align-self:stretch}.map-mode button{flex:1}.forecast-legend{align-items:flex-start;flex-direction:column;gap:5px}}
</style>
