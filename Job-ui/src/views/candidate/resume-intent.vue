<template>
  <div class="candidate-tool-page">
    <CandidateNavbar />
    <main class="tool-shell">
      <section class="page-head">
        <p>求职者数据入口</p>
        <h1>上传简历与岗位意向</h1>
        <span>先沉淀简历、意向岗位、城市偏好和技能标签，再生成匹配画像与学习计划。</span>
      </section>

      <section class="content-grid">
        <div class="panel upload-panel">
          <h2>简历上传</h2>
          <el-upload
            drag
            action="/dev-api/common/upload"
            :limit="1"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
          >
            <i class="fa fa-cloud-upload upload-icon"></i>
            <div class="el-upload__text">拖拽简历到这里，或点击上传</div>
            <template #tip>
              <div class="upload-tip">支持 PDF、Word、图片等常用简历格式；当前使用本地上传接口，后续可替换新的对象存储。</div>
            </template>
          </el-upload>

          <div v-if="resumeFile" class="file-card">
            <i class="fa fa-file-text-o"></i>
            <div>
              <strong>{{ resumeFile.name }}</strong>
              <p>{{ resumeFile.url }}</p>
            </div>
          </div>
        </div>

        <div class="panel">
          <h2>岗位意向</h2>
          <el-form label-position="top" class="intent-form">
            <el-form-item label="目标岗位">
              <el-input v-model="intent.job" placeholder="例如：数据分析师、AI产品经理、前端开发" />
            </el-form-item>
            <el-form-item label="期望城市">
              <el-select v-model="intent.city" multiple placeholder="请选择城市" style="width: 100%">
                <el-option v-for="city in cities" :key="city" :label="city" :value="city" />
              </el-select>
            </el-form-item>
            <el-form-item label="优势技能">
              <el-select v-model="intent.skills" multiple filterable allow-create placeholder="输入或选择技能" style="width: 100%">
                <el-option v-for="skill in skills" :key="skill" :label="skill" :value="skill" />
              </el-select>
            </el-form-item>
            <el-form-item label="求职阶段">
              <el-radio-group v-model="intent.stage">
                <el-radio-button label="准备简历" />
                <el-radio-button label="集中投递" />
                <el-radio-button label="面试中" />
              </el-radio-group>
            </el-form-item>
            <el-form-item label="补充说明">
              <el-input v-model="intent.note" type="textarea" :rows="4" placeholder="写下你希望系统重点关注的方向" />
            </el-form-item>
          </el-form>
          <el-button type="primary" class="submit-btn" @click="saveIntent">生成匹配画像</el-button>
        </div>
      </section>

      <section class="panel result-panel">
        <div>
          <h2>将生成的结果</h2>
          <p>简历解析、岗位意向、性格测试和题库表现会汇总到求职画像中。</p>
        </div>
        <div class="result-grid">
          <span>人岗匹配画像</span>
          <span>岗位学习计划</span>
          <span>知识图谱标签</span>
          <span>岗位推荐清单</span>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { ElMessage } from "element-plus";
import CandidateNavbar from "@/components/CandidateNavbar.vue";

const resumeFile = ref(null);
const cities = ["北京", "上海", "杭州", "深圳", "广州", "成都", "南京", "武汉"];
const skills = ["Java", "Vue", "Python", "SQL", "数据分析", "产品设计", "机器学习", "项目管理"];

const intent = reactive({
  job: "",
  city: [],
  skills: [],
  stage: "准备简历",
  note: "",
});

const handleUploadSuccess = (response, file) => {
  resumeFile.value = {
    name: response?.originalFilename || file.name,
    url: response?.url || "",
  };
  ElMessage.success("简历上传成功");
};

const handleUploadError = () => {
  ElMessage.error("上传失败，请检查后端服务是否已启动");
};

const saveIntent = () => {
  if (!intent.job) {
    ElMessage.warning("请先填写目标岗位");
    return;
  }
  ElMessage.success("岗位意向已保存，画像正在生成");
};
</script>

<style scoped>
.candidate-tool-page {
  min-height: 100vh;
  background: #f4f7fb;
}

.tool-shell {
  width: min(1160px, calc(100% - 40px));
  margin: 0 auto;
  padding: 34px 0 48px;
}

.page-head {
  margin-bottom: 22px;
}

.page-head p {
  margin: 0 0 8px;
  color: #0891b2;
  font-weight: 800;
}

.page-head h1 {
  margin: 0;
  color: #132238;
  font-size: 32px;
}

.page-head span,
.panel p,
.upload-tip,
.file-card p {
  color: #64748b;
  line-height: 1.7;
}

.content-grid {
  display: grid;
  grid-template-columns: 0.9fr 1.1fr;
  gap: 18px;
}

.panel {
  background: #ffffff;
  border: 1px solid #e5edf5;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}

.panel h2 {
  margin: 0 0 18px;
  color: #132238;
}

.upload-panel :deep(.el-upload) {
  width: 100%;
}

.upload-panel :deep(.el-upload-dragger) {
  width: 100%;
  min-height: 230px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.upload-icon {
  color: #0891b2;
  font-size: 46px;
  margin-bottom: 14px;
}

.file-card {
  margin-top: 18px;
  display: flex;
  gap: 14px;
  align-items: flex-start;
  border-radius: 8px;
  background: #ecfeff;
  padding: 14px;
}

.file-card i {
  color: #0891b2;
  font-size: 24px;
}

.file-card p {
  margin: 6px 0 0;
  word-break: break-all;
}

.submit-btn {
  width: 100%;
}

.result-panel {
  margin-top: 18px;
  display: grid;
  grid-template-columns: 0.8fr 1.2fr;
  gap: 18px;
  align-items: center;
}

.result-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.result-grid span {
  border-radius: 8px;
  background: #f8fafc;
  padding: 16px;
  color: #0f766e;
  font-weight: 800;
  text-align: center;
}

@media (max-width: 900px) {
  .content-grid,
  .result-panel,
  .result-grid {
    grid-template-columns: 1fr;
  }
}
</style>
