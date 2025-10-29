<template>
    <div style="width: 100vw;height: 100vh;overflow: hidden;display: flex">
        <div style="flex: 1">
            <el-image style="width: 100%;height: 100%" fit="cover"
                      src="https://cdnquote.futunn.com/plate-background/20230526000004738b0f8d079d3.png"/>
        </div>
        <div class="welcome-title">
            <div style="font-size: 30px;font-weight: bold">欢迎来到“贷”动花开——工e信贷路由平台</div>
            <div style="margin-top: 10px">我们致力于为花卉农业产业链提供全方位的供应链金融服务</div>
            <div style="margin-top: 5px">通过数字化手段连接花农、供应商和金融机构，打造高效、透明、便捷的金融生态体系</div>
        </div>
        <div style="width: 400px;background-color: white;z-index: 1">
            <router-view v-slot="{ Component }">
                <transition name="el-fade-in-linear" mode="out-in">
                    <component :is="Component" style="height: 100%"/>
                </transition>
            </router-view>
        </div>
    </div>
</template>

<script setup>

</script>

<style scoped>
.welcome-title {
    position: absolute;
    bottom: 50px;
    left: 30px;
    color: white;
    text-shadow: 0 0 10px black;
}
</style>