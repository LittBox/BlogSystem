<template>
    <div style="width: 100vw;height: 100vh;overflow: hidden;display: flex">
        <div style="flex: 1">
            <el-image style="width: 100%;height: 100%" fit="cover"
                      src="https://img1.baidu.com/it/u=4097856652,4033702227&fm=253&fmt=auto&app=120&f=JPEG?w=1422&h=800"/>
        </div>
        <div class="welcome-title">
            <div style="font-size: 30px;font-weight: bold">欢迎来到我们的花农工e贷SCF平台</div>
            <div style="margin-top: 10px">我们致力于为花卉农业产业链提供全方位的供应链金融服务，通过数字化手段连接花农、供应商和金融机构，打造高效、透明、便捷的金融生态体系。</div>
            <div style="margin-top: 5px">以科技创新赋能花卉产业，通过智能风控、区块链技术和大数据分析，为花农和花卉企业提供定制化金融解决方案，助力中国花卉产业高质量发展。</div>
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
    bottom: 30px;
    left: 30px;
    color: white;
    text-shadow: 0 0 10px black;
}
</style>