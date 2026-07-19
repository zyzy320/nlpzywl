<template>
  <div class="ent-page">
    <PageHeader title="企业画像" subtitle="完善企业基础信息与行业领域，获得更精准的岗位趋势和人才推荐">
      <template #actions>
        <el-button @click="goOrganization"><i class="fa fa-sitemap"></i> 组织体系</el-button>
      </template>
    </PageHeader>

    <el-skeleton v-if="loading" :rows="8" animated />

    <div v-else class="settings-grid">
      <!-- 表单 -->
      <div class="ent-card">
        <h3 class="ent-card__title"><i class="fa fa-building" style="color: #409eff"></i> 企业基础信息</h3>
        <el-form :model="form" label-width="90px" label-position="top">
          <div class="form-row">
            <el-form-item label="企业全称" required>
              <el-input v-model="form.name" />
            </el-form-item>
            <el-form-item label="企业简称">
              <el-input v-model="form.shortName" />
            </el-form-item>
          </div>

          <div class="form-row">
            <el-form-item label="企业规模">
              <el-select v-model="form.scale" style="width: 100%">
                <el-option v-for="s in scaleOptions" :key="s" :label="s" :value="s" />
              </el-select>
            </el-form-item>
            <el-form-item label="成立年份">
              <el-input-number v-model="form.foundedYear" :min="1980" :max="2026" style="width: 100%" />
            </el-form-item>
          </div>

          <el-form-item label="所属行业领域">
            <el-select v-model="form.industry" multiple style="width: 100%" placeholder="可多选">
              <el-option v-for="ind in industryOptions" :key="ind" :label="ind" :value="ind" />
            </el-select>
          </el-form-item>

          <el-form-item label="企业介绍">
            <el-input v-model="form.intro" type="textarea" :rows="4" />
          </el-form-item>

          <el-form-item label="企业标签">
            <el-tag
              v-for="(tag, i) in form.tags"
              :key="tag"
              closable
              style="margin: 0 8px 8px 0"
              @close="form.tags.splice(i, 1)"
            >{{ tag }}</el-tag>
            <el-input
              v-if="tagInputVisible"
              ref="tagInputRef"
              v-model="tagInput"
              size="small"
              style="width: 110px"
              @keyup.enter="addTag"
              @blur="addTag"
            />
            <el-button v-else size="small" @click="showTagInput"><i class="fa fa-plus"></i> 标签</el-button>
          </el-form-item>
        </el-form>

        <div class="settings-actions">
          <el-button @click="save('draft')">保存草稿</el-button>
          <el-button type="primary" @click="save('submit')">保存并生效</el-button>
        </div>
      </div>

      <!-- 完善度侧栏 -->
      <div class="ent-card settings-side">
        <h3 class="ent-card__title"><i class="fa fa-check-circle-o" style="color: #67c23a"></i> 资料完善度</h3>
        <el-progress type="dashboard" :percentage="completeness" :color="completeness >= 80 ? '#67c23a' : '#e6a23c'" />
        <ul class="complete-list">
          <li v-for="item in completeItems" :key="item.label">
            <i class="fa" :class="item.done ? 'fa-check-circle done' : 'fa-circle-o'"></i>
            {{ item.label }}
          </li>
        </ul>
        <el-alert
          v-if="completeness < 80"
          title="完善行业领域和企业标签，可提升岗位趋势与人才推荐的精准度"
          type="warning"
          :closable="false"
          show-icon
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getEnterpriseProfile, getIndustryOptions, saveEnterpriseProfile } from "@/api/enterprise/settings";

const router = useRouter();
const loading = ref(true);
const industryOptions = ref([]);
const scaleOptions = ["100人以下", "100-500人", "500-1000人", "1000-5000人", "5000人以上"];

const form = ref({
  name: "",
  shortName: "",
  scale: "",
  foundedYear: 2020,
  industry: [],
  intro: "",
  tags: [],
});

const tagInputVisible = ref(false);
const tagInput = ref("");
const tagInputRef = ref(null);

const completeItems = computed(() => [
  { label: "企业全称", done: !!form.value.name },
  { label: "企业简称", done: !!form.value.shortName },
  { label: "企业规模", done: !!form.value.scale },
  { label: "行业领域", done: form.value.industry.length > 0 },
  { label: "企业介绍", done: form.value.intro.length > 10 },
  { label: "企业标签", done: form.value.tags.length > 0 },
]);
const completeness = computed(() =>
  Math.round((completeItems.value.filter((i) => i.done).length / completeItems.value.length) * 100)
);

const showTagInput = () => {
  tagInputVisible.value = true;
  nextTick(() => tagInputRef.value?.focus());
};
const addTag = () => {
  const val = tagInput.value.trim();
  if (val && !form.value.tags.includes(val)) form.value.tags.push(val);
  tagInput.value = "";
  tagInputVisible.value = false;
};

const save = async (mode) => {
  if (!form.value.name.trim()) {
    ElMessage.warning("请填写企业全称");
    return;
  }
  await saveEnterpriseProfile(form.value);
  ElMessage.success(mode === "draft" ? "已保存草稿" : "企业画像已生效");
};

const goOrganization = () => router.push("/enterprise/settings/organization");

onMounted(async () => {
  loading.value = true;
  try {
    const [profile, industries] = await Promise.all([getEnterpriseProfile(), getIndustryOptions()]);
    industryOptions.value = industries;
    form.value = {
      name: profile.name,
      shortName: profile.shortName,
      scale: profile.scale,
      foundedYear: profile.foundedYear,
      industry: profile.industry || [],
      intro: profile.intro,
      tags: profile.tags || [],
    };
  } finally {
    loading.value = false;
  }
});
</script>

<style scoped lang="scss">
.settings-grid {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 16px;
  align-items: start;
}
.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
.settings-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 8px;
}
.settings-side {
  text-align: center;
}
.complete-list {
  list-style: none;
  padding: 0;
  margin: 16px 0;
  text-align: left;
}
.complete-list li {
  padding: 6px 0;
  color: #475569;
}
.complete-list .fa {
  margin-right: 8px;
  color: #cbd5e1;
}
.complete-list .done {
  color: #67c23a;
}
@media (max-width: 900px) {
  .settings-grid {
    grid-template-columns: 1fr;
  }
  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
