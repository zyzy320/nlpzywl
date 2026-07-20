<template>
  <div class="ent-page">
    <PageHeader title="组织体系" subtitle="维护部门架构、岗位映射与职级体系" @refresh="loadData">
      <template #actions>
        <el-button @click="goProfile"><i class="fa fa-building"></i> 企业画像</el-button>
      </template>
    </PageHeader>

    <el-skeleton v-if="loading" :rows="8" animated />

    <el-tabs v-else v-model="activeTab" class="ent-card" style="padding: 8px 20px 20px">
      <!-- 部门架构 -->
      <el-tab-pane label="部门架构" name="dept">
        <div class="org-toolbar">
          <el-button size="small" type="primary" plain @click="addRootDept"><i class="fa fa-plus"></i> 新增一级部门</el-button>
        </div>
        <el-tree
          :data="org.departments"
          :props="{ label: 'label', children: 'children' }"
          node-key="id"
          default-expand-all
          :expand-on-click-node="false"
        >
          <template #default="{ node, data }">
            <span class="org-node">
              <span><i class="fa fa-folder-o"></i> {{ data.label }}</span>
              <span class="org-node__owner">负责人：{{ data.owner || "未指定" }}</span>
              <span class="org-node__ops">
                <el-button link type="primary" size="small" @click.stop="addChild(data)">添加子部门</el-button>
                <el-button link type="danger" size="small" @click.stop="removeDept(node, data)">删除</el-button>
              </span>
            </span>
          </template>
        </el-tree>
      </el-tab-pane>

      <!-- 岗位映射 -->
      <el-tab-pane label="岗位映射" name="mapping">
        <div class="org-toolbar">
          <span class="org-hint">将企业内部岗位映射到平台标准岗位，未映射的岗位无法获得能力标准与趋势洞察。</span>
          <el-button size="small" type="primary" plain @click="importDialog = true"><i class="fa fa-download"></i> 从模板导入</el-button>
        </div>
        <el-table :data="org.jobMapping" style="width: 100%">
          <el-table-column prop="enterpriseJob" label="企业岗位" min-width="160" />
          <el-table-column label="平台标准岗位" min-width="180">
            <template #default="{ row }">
              <el-select v-model="row.standardJob" placeholder="选择标准岗位" size="small" style="width: 100%" @change="onMapChange(row)">
                <el-option v-for="t in templates" :key="t.id" :label="t.name" :value="t.name" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="映射状态" width="120">
            <template #default="{ row }">
              <span class="ent-tag" :class="row.mapped ? 'ent-tag--success' : 'ent-tag--warning'">
                {{ row.mapped ? "已映射" : "待映射" }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 职级体系 -->
      <el-tab-pane label="职级体系" name="level">
        <div class="org-toolbar">
          <el-button size="small" type="primary" plain @click="addLevel"><i class="fa fa-plus"></i> 新增职级</el-button>
        </div>
        <el-table :data="org.levels" style="width: 100%">
          <el-table-column prop="level" label="企业职级" width="120">
            <template #default="{ row }"><el-input v-model="row.level" size="small" /></template>
          </el-table-column>
          <el-table-column prop="requirement" label="能力要求" min-width="260">
            <template #default="{ row }"><el-input v-model="row.requirement" size="small" /></template>
          </el-table-column>
          <el-table-column label="对应标准等级" width="150">
            <template #default="{ row }">
              <el-select v-model="row.standardLevel" size="small" style="width: 100%">
                <el-option v-for="l in ['初级', '中级', '高级', '专家']" :key="l" :label="l" :value="l" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column width="70">
            <template #default="{ $index }">
              <el-button link type="danger" size="small" @click="org.levels.splice($index, 1)"><i class="fa fa-trash"></i></el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <div v-if="!loading" class="settings-actions">
      <el-button @click="save"><i class="fa fa-save"></i> 保存组织体系</el-button>
      <el-button type="primary" @click="saveAndGoJobs"><i class="fa fa-paper-plane"></i> 保存并去发布岗位</el-button>
    </div>

    <!-- 模板导入弹窗 -->
    <el-dialog v-model="importDialog" title="从平台模板导入岗位" width="480px">
      <el-checkbox-group v-model="selectedTemplates">
        <div v-for="t in templates" :key="t.id" class="tpl-item">
          <el-checkbox :value="t.id">{{ t.name }}</el-checkbox>
          <span class="ent-tag ent-tag--primary">{{ t.industry }}</span>
        </div>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="importDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmImport">导入所选（{{ selectedTemplates.length }}）</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
import { getOrganization, getPlatformJobTemplates, saveOrganization } from "@/api/enterprise/settings";

const router = useRouter();
const loading = ref(true);
const activeTab = ref("dept");
const org = ref({ departments: [], jobMapping: [], levels: [] });
const templates = ref([]);
const importDialog = ref(false);
const selectedTemplates = ref([]);
let idSeed = 1;

const loadData = async () => {
  loading.value = true;
  try {
    const [o, t] = await Promise.all([getOrganization(), getPlatformJobTemplates()]);
    org.value = o;
    templates.value = t;
  } finally {
    loading.value = false;
  }
};

const addRootDept = () => {
  org.value.departments.push({ id: `d-new-${idSeed++}`, label: "新部门", owner: "", children: [] });
};
const addChild = (parent) => {
  if (!parent.children) parent.children = [];
  parent.children.push({ id: `d-new-${idSeed++}`, label: "新子部门", owner: "" });
};
const removeDept = (node, data) => {
  const parent = node.parent;
  const arr = parent.data.children || parent.data;
  const idx = arr.findIndex((d) => d.id === data.id);
  if (idx > -1) arr.splice(idx, 1);
};

const onMapChange = (row) => {
  row.mapped = !!row.standardJob;
};

const addLevel = () => {
  org.value.levels.push({ level: `P${org.value.levels.length + 1}`, requirement: "", standardLevel: "中级" });
};

const confirmImport = () => {
  const added = templates.value.filter((t) => selectedTemplates.value.includes(t.id));
  added.forEach((t) => {
    if (!org.value.jobMapping.find((m) => m.enterpriseJob === t.name)) {
      org.value.jobMapping.push({ enterpriseJob: t.name, standardJob: t.name, mapped: true });
    }
  });
  ElMessage.success(`已导入 ${added.length} 个岗位`);
  selectedTemplates.value = [];
  importDialog.value = false;
  activeTab.value = "mapping";
};

const save = async () => {
  await saveOrganization(org.value);
  ElMessage.success("组织体系已保存");
};

const saveAndGoJobs = async () => {
  await saveOrganization(org.value);
  ElMessage.success("组织体系已保存，去发布岗位");
  router.push("/enterprise/jobs");
};

const goProfile = () => router.push("/enterprise/settings/profile");

onMounted(loadData);
</script>

<style scoped lang="scss">
.org-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}
.org-hint {
  color: #64748b;
  font-size: 13px;
}
.org-node {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
  font-size: 14px;
}
.org-node__owner {
  color: #94a3b8;
  font-size: 12px;
}
.org-node__ops {
  margin-left: auto;
}
.settings-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
.tpl-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 0;
}
</style>
