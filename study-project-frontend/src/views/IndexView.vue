<template>
  <!-- 导航栏 -->
  <div class="layout-container" style="position: sticky">


    <!-- 在背景上的菜单 -->
    <div class="overlay-menu">
      <!-- 这里可以放你的菜单组件 -->

      <Navigation />
    </div>

  </div>

  <!-- 页面内容 -->
  <div style="width: 100%;">

    <p style="text-align: center">
      欢迎{{store.auth.user.username}}进入到基于区块链的花农贷款平台
    </p>
    <div style="background-color: #212e60;margin: 20px;padding: 20px;border-radius:10px " >
      <div>
        <el-row style="text-align: center;color:white">
          <el-col :span="8" >
            <el-image style="width: 100%;height: 100%" fit="cover"
                      src="https://img1.baidu.com/it/u=4097856652,4033702227&fm=253&fmt=auto&app=120&f=JPEG?w=1422&h=800"/>

          </el-col>
          <el-col :span="16" >
          <span>产品介绍</span>
            <div style="text-indent:24px;text-align:justify;width: 80%;margin-left: 50px;font-size: 14px;">“贷” 动花开是专注于花卉产业的 “AI + 区块链” 农业信贷科技平台。
              该平台借助分布式账本技术整合花卉产业链全流程数据，依托先进机器学习模型实现信贷风险动态评估，
              重点破解云南等花卉主产区 “大企业授信闲置、小花农融资无门” 的结构性融资矛盾，
              构建起 “企业额度高效流转 - 花农便捷获贷 - 银行智能风控” 的闭环生态体系，
              为花卉产业的资金融通与良性发展提供数字化解决方案。
            </div>
          </el-col>

        </el-row>

      </div>
    </div>
  </div>
  <!-- 版权所有 -->







</template>

<script setup>
import {get} from "@/net";
import {ElMessage} from "element-plus";
import router from "@/router";
import {useStore} from "@/stores";

const store = useStore()



import Navigation from '@/components/index/Navigation.vue'
</script>

<style scoped>


.layout-container {
  position: relative;
  width: 100vw;
  height: 155px;
  overflow: hidden;

  /* 背景图片设置 */
  background-image: url('https://img1.baidu.com/it/u=4097856652,4033702227&fm=253&fmt=auto&app=120&f=JPEG?w=1422&h=800');
  background-size: cover;      /* 覆盖整个容器 */
  background-position: left bottom; /*  */
  background-repeat: no-repeat; /* 不重复 */
  background-attachment: fixed; /* 固定背景（可选） */
}

</style>