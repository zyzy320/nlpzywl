<template>
  <div class="ent-page">
    <PageHeader title="企业画像" subtitle="企业信息、行业标签与人才吸引力画像" :show-refresh="false">
      <template #actions>
        <el-button @click="$router.push('/enterprise/settings/organization')">
          <el-icon><Operation /></el-icon> 组织体系
        </el-button>
      </template>
    </PageHeader>

    <div class="ent-card profile-placeholder">
      <el-icon class="profile-placeholder__icon"><OfficeBuilding /></el-icon>
      <h2>企业画像功能规划中</h2>
      <p>我们正在打磨企业信息维护、行业标签与人才吸引力画像能力，敬请期待。</p>
      <el-button type="primary" @click="$router.push('/enterprise')">
        返回工作台
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { Operation, OfficeBuilding } from "@element-plus/icons-vue";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
</script>

<style scoped lang="scss">
.profile-placeholder {
  text-align: center;
  padding: 64px 24px;
}
.profile-placeholder__icon {
  font-size: 56px;
  color: #409eff;
  margin-bottom: 16px;
}
.profile-placeholder h2 {
  margin: 0 0 10px;
  font-size: 22px;
  color: #1f2d3d;
}
.profile-placeholder p {
  margin: 0 auto 28px;
  max-width: 480px;
  color: #64748b;
  line-height: 1.8;
  font-size: 14px;
}
</style>
