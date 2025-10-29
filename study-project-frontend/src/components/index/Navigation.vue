<script setup>
import router from "@/router";
// import { get } from '@/network/request';  // 缺少网络请求方法
// import { ElMessage } from 'element-plus';  // 缺少ElMessage导入
// import { useAuthStore } from '@/stores/auth';  // 缺少store
// const store = useAuthStore();  // 获取store实例

const logout = () => {
  get('/api/auth/logout', (message) => {
    ElMessage.success(message)
    store.auth.user = null
    router.push('/')
  })
}
</script>

<template>


  <div class="main-menu">
    <el-menu
        :default-active="activeMenu"
        class="menu-bar"
        mode="horizontal"
        background-color="transparent"
        text-color="#fff"
        active-text-color="#ffd04b"
        router
        @select="handleMenuSelect"
    >
      <el-menu-item index="/index">首页</el-menu-item>
      <el-menu-item index="/userinfo">用户信息</el-menu-item>
      <el-sub-menu index="2" >
        <template #title >产品服务</template>
        <div style="background-color: #212e60">
          <el-menu-item index="/transaction" >交易看板</el-menu-item>
          <el-menu-item index="/service/2">额度拍卖</el-menu-item>
        </div>

      </el-sub-menu>
      <el-menu-item index="/contactUs">联系我们</el-menu-item>
      <el-menu-item index="/" @click="logout()">退出登录</el-menu-item>

    </el-menu>
  </div>
</template>

<style scoped>
.main-menu {
  width: 100%;
}

.menu-bar {
  background: rgba(0, 0, 0, 0.3) !important;
  border-bottom: none !important;
  backdrop-filter: blur(10px); /* 毛玻璃效果 */
}

.menu-bar .el-menu-item {
  font-size: 16px;
  font-weight: 500;
}

.menu-bar .el-menu-item:hover {
  background: rgba(255, 255, 255, 0.1) !important;
}



</style>