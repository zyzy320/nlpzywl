<template>
  <div>系统管理员页面</div>
</template>

<script setup>
import { onBeforeRouteLeave } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import useUserStore from '@/store/modules/user'

const userStore = useUserStore()

onBeforeRouteLeave((to, from, next) => {
  ElMessageBox.confirm('确定要退出当前账号吗？', '系统提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logOut().then(() => {
      next('/login')
    }).catch(() => {
      next('/login')
    })
  }).catch(() => {
    next(false)
  })
})
</script>