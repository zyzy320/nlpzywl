<template>
  <div class="review-page">
    <header class="review-header">
      <router-link to="/enterprise?menu=screening" class="back-link">
        <i class="fa fa-angle-left"></i>
        返回企业端
      </router-link>
      <div>
        <p>简历筛选</p>
        <h1>候选人简历评估</h1>
      </div>
    </header>

    <main class="review-shell">
      <section class="panel candidate-panel">
        <div class="candidate-summary">
          <div class="avatar">候</div>
          <div>
            <h2>{{ candidate.name }}</h2>
            <p>{{ candidate.intent }} · {{ candidate.school }}</p>
          </div>
          <strong>{{ candidate.score }}%</strong>
        </div>
        <div class="tag-list">
          <span v-for="tag in candidate.tags" :key="tag">{{ tag }}</span>
        </div>
        <div class="resume-box">
          <i class="fa fa-file-text-o"></i>
          <div>
            <h3>{{ candidate.resumeName }}</h3>
            <p>旧在线文档预览已移除；后续接入新的对象存储后，可在这里恢复下载或预览按钮。</p>
          </div>
        </div>
      </section>

      <section class="panel">
        <h2>筛选评分</h2>
        <el-form label-position="top">
          <el-form-item label="岗位匹配度">
            <el-rate v-model="review.match" :max="5" />
          </el-form-item>
          <el-form-item label="项目经历质量">
            <el-rate v-model="review.project" :max="5" />
          </el-form-item>
          <el-form-item label="沟通与成长潜力">
            <el-rate v-model="review.potential" :max="5" />
          </el-form-item>
          <el-form-item label="筛选结论">
            <el-select v-model="review.result" placeholder="请选择" style="width: 100%">
              <el-option label="推荐面试" value="推荐面试" />
              <el-option label="进入备选" value="进入备选" />
              <el-option label="暂不匹配" value="暂不匹配" />
            </el-select>
          </el-form-item>
          <el-form-item label="评语">
            <el-input v-model="review.comment" type="textarea" :rows="5" placeholder="填写评估意见" />
          </el-form-item>
        </el-form>
        <el-button type="primary" @click="submitReview">提交筛选结果</el-button>
      </section>
    </main>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import { ElMessage } from "element-plus";

const candidate = {
  name: "李明",
  intent: "数据分析师",
  school: "软件工程",
  score: 94,
  resumeName: "李明-数据分析师-简历.pdf",
  tags: ["SQL", "Python", "指标体系", "业务分析"],
};

const review = reactive({
  match: 4,
  project: 4,
  potential: 5,
  result: "推荐面试",
  comment: "",
});

const submitReview = () => {
  ElMessage.success("筛选结果已保存");
};
</script>

<style scoped>
.review-page {
  min-height: 100vh;
  background: #f4f7fb;
  color: #132238;
}

.review-header {
  background: #0f172a;
  color: #ffffff;
  padding: 24px max(24px, calc((100vw - 1160px) / 2));
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #a5f3fc;
  text-decoration: none;
  font-weight: 800;
  margin-bottom: 18px;
}

.review-header p {
  margin: 0 0 8px;
  color: #67e8f9;
  font-weight: 900;
}

.review-header h1 {
  margin: 0;
  font-size: 32px;
}

.review-shell {
  width: min(1160px, calc(100% - 40px));
  margin: 24px auto 0;
  display: grid;
  grid-template-columns: 0.9fr 1.1fr;
  gap: 18px;
  padding-bottom: 48px;
}

.panel {
  background: #ffffff;
  border: 1px solid #e5edf5;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}

.candidate-summary {
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #0e7490;
  color: #ffffff;
  font-size: 24px;
  font-weight: 900;
}

.candidate-summary h2,
.panel h2,
.resume-box h3 {
  margin: 0;
}

.candidate-summary p,
.resume-box p {
  color: #64748b;
  line-height: 1.7;
}

.candidate-summary strong {
  margin-left: auto;
  color: #0f766e;
  font-size: 30px;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 18px 0;
}

.tag-list span {
  border-radius: 999px;
  background: #ecfeff;
  color: #0e7490;
  padding: 8px 12px;
  font-weight: 800;
}

.resume-box {
  display: flex;
  gap: 14px;
  border-radius: 8px;
  background: #f8fafc;
  padding: 18px;
}

.resume-box i {
  color: #0891b2;
  font-size: 28px;
}

@media (max-width: 860px) {
  .review-shell {
    grid-template-columns: 1fr;
  }
}
</style>
