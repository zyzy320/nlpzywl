<template>
  <div class="collect-page">
    <section class="page-head">
      <p>每周一采集</p>
      <h1>新兴岗位数据采集任务</h1>
      <span>管理员负责维护新兴岗位数据，按周采集社会热点、岗位趋势和技能关键词。</span>
    </section>

    <section class="metric-grid">
      <div v-for="item in metrics" :key="item.label" class="metric-card">
        <strong>{{ item.value }}</strong>
        <p>{{ item.label }}</p>
      </div>
    </section>

    <section class="content-grid">
      <div class="panel">
        <div class="panel-head">
          <div>
            <h2>采集计划</h2>
            <p>默认每周采集一次，后续可接入定时任务或第三方数据源。</p>
          </div>
          <el-button type="primary" @click="runCollect">立即采集</el-button>
        </div>
        <div class="task-list">
          <article v-for="task in tasks" :key="task.name" class="task-card">
            <div>
              <h3>{{ task.name }}</h3>
              <p>{{ task.desc }}</p>
            </div>
            <el-tag :type="task.status === '已完成' ? 'success' : 'warning'">{{ task.status }}</el-tag>
          </article>
        </div>
      </div>

      <div class="panel">
        <h2>热点关键词</h2>
        <div class="keyword-list">
          <span v-for="keyword in keywords" :key="keyword">{{ keyword }}</span>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ElMessage } from "element-plus";

const metrics = [
  { label: "本周新增岗位", value: "128" },
  { label: "新增技能词", value: "36" },
  { label: "待审核趋势", value: "12" },
  { label: "上次采集", value: "07-15" },
];

const tasks = [
  { name: "社会热点采集", desc: "抓取新兴行业、热门岗位和政策关键词。", status: "已完成" },
  { name: "岗位趋势清洗", desc: "归并岗位名称、行业方向和技能要求。", status: "进行中" },
  { name: "技能图谱更新", desc: "把关键词同步到岗位和人才画像标签。", status: "待处理" },
];

const keywords = ["AIGC 应用", "数据治理", "智能制造", "低代码平台", "数字化运营", "机器人流程自动化", "大模型评测", "AI 产品经理"];

const runCollect = () => {
  ElMessage.success("采集任务已触发");
};
</script>

<style scoped>
.collect-page {
  color: #132238;
}

.page-head {
  margin-bottom: 22px;
}

.page-head p {
  margin: 0 0 8px;
  color: #0891b2;
  font-weight: 900;
}

.page-head h1 {
  margin: 0;
  font-size: 32px;
}

.page-head span,
.panel p,
.task-card p,
.metric-card p {
  color: #64748b;
  line-height: 1.7;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.metric-card,
.panel {
  background: #ffffff;
  border: 1px solid #e5edf5;
  border-radius: 8px;
  padding: 22px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}

.metric-card strong {
  color: #0e7490;
  font-size: 32px;
}

.content-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 18px;
}

.panel h2,
.task-card h3 {
  margin: 0;
}

.panel-head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.task-list {
  display: grid;
  gap: 14px;
}

.task-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  border-radius: 8px;
  background: #f8fafc;
  padding: 16px;
}

.keyword-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.keyword-list span {
  border-radius: 999px;
  background: #ecfeff;
  color: #0e7490;
  padding: 8px 12px;
  font-weight: 800;
}

@media (max-width: 900px) {
  .metric-grid,
  .content-grid {
    grid-template-columns: 1fr;
  }
}
</style>
