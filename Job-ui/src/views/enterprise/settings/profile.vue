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
      <div class="profile-placeholder__plan">
        <div class="plan-item"><el-icon><Postcard /></el-icon><span>企业基础信息与资质</span></div>
        <div class="plan-item"><el-icon><CollectionTag /></el-icon><span>行业与业务标签体系</span></div>
        <div class="plan-item"><el-icon><TrendCharts /></el-icon><span>雇主品牌与吸引力画像</span></div>
      </div>
      <el-button type="primary" @click="$router.push('/enterprise/settings/organization')">
        先去维护组织体系
      </el-button>
    </div>
  </div>
</template>

<script setup>
import {
  Operation,
  OfficeBuilding,
  Postcard,
  CollectionTag,
  TrendCharts,
} from "@element-plus/icons-vue";
import PageHeader from "@/views/enterprise/components/PageHeader.vue";
</script>

<style scoped lang="scss">
.profile-placeholder {
  text-align: center;
  padding: 56px 24px;
}
.profile-placeholder__icon {
  font-size: 56px;
  color: #409eff;
  margin-bottom: 16px;
}
.profile-placeholder h2 {
  margin: 0 0 10px;
  font-size: 20px;
  color: #1f2d3d;
}
.profile-placeholder p {
  margin: 0 auto 28px;
  max-width: 480px;
  color: #64748b;
  line-height: 1.8;
}
.profile-placeholder__plan {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 28px;
}
.plan-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: #f6faff;
  border: 1px solid #e6ebf2;
  border-radius: 8px;
  color: #475569;
  font-size: 14px;
}
.plan-item .el-icon {
  color: #409eff;
  font-size: 18px;
}
</style>
