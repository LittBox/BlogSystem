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
      欢迎{{store.auth.user.username}}进入到数据血缘溯源 × 区块链存证的信贷路由平台

    </p>
    <div style="background-color: #212e60;margin: 20px auto;padding: 20px;border-radius:10px ;width: 800px" >
      <div>
        <el-row style="text-align: center;color:white">
          <el-col :span="8" >
            <el-image style="width: 100%;height: auto" fit="cover"
                      src="https://copyright.bdstatic.com/vcg/creative/c1002626eef2b4171a3728613a4451c8.jpg@wm_1,k_cGljX2JqaHdhdGVyLmpwZw=="/>
          </el-col>
          <el-col :span="16" >
            <div style="margin-bottom: 25px;margin-top: 20px">
              <span>产品介绍</span>
            </div>
            <div style="line-height:2.0;text-align:justify;margin-left: 30px;font-size: 14px;">“贷” 动花开是专注于花卉产业的 “AI + 区块链” 农业信贷科技平台。

              该平台借助分布式账本技术整合花卉产业链全流程数据，依托先进机器学习模型实现信贷风险动态评估，
              重点破解云南等花卉主产区 “大企业授信闲置、小花农融资无门” 的结构性融资矛盾，
              构建起 “企业额度高效流转 - 花农便捷获贷 - 银行智能风控” 的闭环生态体系，
              为花卉产业的资金融通与良性发展提供数字化解决方案。
              <br>一、 项目愿景<br>

              本项目旨在构建一个下一代普惠金融基础设施。我们通过创新地融合数据血缘治理与区块链技术，打造一个公平、透明、高效的智能信贷匹配引擎，致力于为传统金融服务体系之外的广大花农提供可持续的信贷支持，精准滴灌实体经济。

              <br>二、 核心问题<br>

              传统花农信贷面临两大核心痛点：

              <br>信用评估难：花农缺乏抵押物和标准化财务数据，其核心资产（如种植经验、产销记录、土地权益）分散在不同系统中，形成“数据孤岛”，无法有效转化为信用资产。

              信贷资源配置效率低：银行与花农之间存在严重的信息不对称，导致风控成本高、审批流程长、利率定价不精准，最终使得信贷资源无法高效触达最有需求的群体。

              <br>三、 技术解决方案<br>

              本平台是技术驱动的系统性创新：<br>

              数据血缘构建可信信用画像：我们并不满足于简单汇集数据，而是通过构建完整的数据血缘图谱，对花农的种植、交易、物流等多维数据进行全链路溯源与关系映射。这确保了每一份用于信用评估的数据都来源清晰、演化可溯、关系可信，从根本上解决了数据质量和可信度问题。

              区块链实现信用价值固化与传递：经数据血缘验证的信用信息，其哈希值将被锚定在区块链上，形成不可篡改的 “数字信用存证” 。这份存证在花农授权下，可在不同金融机构间安全、可信地传递与验证，成为花农唯一的、权威的“数字信用护照”。

              智能合约驱动自动化信贷匹配：基于链上信用存证，我们部署智能合约来构建信贷匹配引擎。引擎将根据花农的信用评级、需求与金融机构的策略进行自动化、市场化的匹配，实现信贷资源的精准配置与利率的合理发现。

              <br>四、 平台价值<br>

              对花农：将沉睡的“数据资产”激活为可融资的“信用资本”，获得更公平、更便捷、更低成本的信贷服务。

              <br>对金融机构：获得了经技术背书的、高质量的可信客源，极大降低了获客与风控成本，能更安心地服务农业群体。

              <br>对产业：构建了花卉农业的数字信用基石，推动整个产业链的数字化转型与高质量发展。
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
  background-position:  center 60%; /*  */
  background-repeat: no-repeat; /* 不重复 */
  background-attachment:scroll; /* 固定背景（可选） */
}

</style>