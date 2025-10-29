<template>
  <div class="blockchain-ledger-container">

    <!-- 导航栏 -->
    <div class="layout-container" style="position: sticky">


      <!-- 在背景上的菜单 -->
      <div class="overlay-menu">
        <!-- 这里可以放你的菜单组件 -->

        <Navigation />
      </div>

    </div>
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="blog-title">区块链账本系统</h1>
        <div class="main-nav">
          <el-menu
              mode="horizontal"
              background-color="transparent"
              text-color="#e0e0ff"
              active-text-color="#40e0d0"
              :default-active="activeMenu"
          >
            <el-menu-item index="home">首页</el-menu-item>
            <el-menu-item index="ledger">实时流水</el-menu-item>
            <el-menu-item index="blocks">区块浏览</el-menu-item>
            <el-menu-item index="transactions">交易查询</el-menu-item>
          </el-menu>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <main class="main-content">
      <!-- 统计卡片 -->
      <div class="stats-cards">
        <el-row :gutter="20">
          <el-col :xs="24" :sm="12" :md="6">
            <div class="stat-card">
              <div class="stat-icon blockchain">
                <i class="fas fa-cube"></i>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ stats.totalBlocks }}</div>
                <div class="stat-label">总区块数</div>
              </div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="6">
            <div class="stat-card">
              <div class="stat-icon transaction">
                <i class="fas fa-exchange-alt"></i>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ stats.totalTransactions }}</div>
                <div class="stat-label">总交易数</div>
              </div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="6">
            <div class="stat-card">
              <div class="stat-icon wallet">
                <i class="fas fa-wallet"></i>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ stats.activeWallets }}</div>
                <div class="stat-label">活跃钱包</div>
              </div>
            </div>
          </el-col>
          <el-col :xs="24" :sm="12" :md="6">
            <div class="stat-card">
              <div class="stat-icon gas">
                <i class="fas fa-fire"></i>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ stats.avgGasPrice }} Gwei</div>
                <div class="stat-label">平均Gas价格</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 实时交易流 -->
      <div class="realtime-section">
        <el-card class="realtime-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <i class="fas fa-chart-line"></i>
                <span>实时交易流</span>
                <el-tag v-if="isConnected" type="success" size="small">
                  <i class="fas fa-circle"></i>
                  已连接
                </el-tag>
                <el-tag v-else type="danger" size="small">
                  <i class="fas fa-circle"></i>
                  连接中...
                </el-tag>
              </div>
              <div class="header-right">
                <el-button @click="toggleAutoRefresh" :type="autoRefresh ? 'primary' : ''" size="small">
                  <i class="fas fa-sync-alt"></i>
                  {{ autoRefresh ? '停止' : '开始' }}自动刷新
                </el-button>
              </div>
            </div>
          </template>

          <div class="transactions-list">
            <div
                v-for="transaction in realtimeTransactions"
                :key="transaction.hash"
                class="transaction-item"
            >
              <div class="transaction-icon">
                <i v-if="transaction.type === 'transfer'" class="fas fa-arrow-right"></i>
                <i v-else-if="transaction.type === 'contract'" class="fas fa-file-contract"></i>
                <i v-else class="fas fa-cube"></i>
              </div>
              <div class="transaction-content">
                <div class="transaction-header">
                  <span class="transaction-hash" @click="viewTransaction(transaction.hash)">
                    {{ formatHash(transaction.hash) }}
                  </span>
                  <span class="transaction-time">{{ transaction.timestamp }}</span>
                </div>
                <div class="transaction-details">
                  <span class="from-address">From: {{ formatAddress(transaction.from) }}</span>
                  <i class="fas fa-arrow-right"></i>
                  <span class="to-address">To: {{ formatAddress(transaction.to) }}</span>
                </div>
                <div class="transaction-footer">
                  <span class="amount">{{ transaction.amount }} ETH</span>
                  <span class="gas">Gas: {{ transaction.gasUsed }}</span>
                  <span class="block">Block #{{ transaction.blockNumber }}</span>
                  <el-tag :type="getStatusType(transaction.status)" size="small">
                    {{ transaction.status }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 区块信息卡片 -->
      <div class="blocks-section">
        <h2 class="section-title">最新区块</h2>
        <el-row :gutter="20">
          <el-col
              v-for="block in latestBlocks"
              :key="block.number"
              :xs="24" :sm="12" :md="8"
          >
            <el-card class="block-card" shadow="hover">
              <template #header>
                <div class="block-header">
                  <span class="block-number">区块 #{{ block.number }}</span>
                  <el-tag :type="block.confirmations > 6 ? 'success' : 'warning'" size="small">
                    {{ block.confirmations }} 确认
                  </el-tag>
                </div>
              </template>

              <div class="block-content">
                <div class="block-info">
                  <div class="info-item">
                    <span class="label">哈希值:</span>
                    <span class="value hash" @click="viewBlock(block.hash)">
                      {{ formatHash(block.hash) }}
                    </span>
                  </div>
                  <div class="info-item">
                    <span class="label">时间戳:</span>
                    <span class="value">{{ block.timestamp }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">交易数:</span>
                    <span class="value">{{ block.transactionCount }} 笔</span>
                  </div>
                  <div class="info-item">
                    <span class="label">矿工:</span>
                    <span class="value miner">{{ formatAddress(block.miner) }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">Gas Used:</span>
                    <span class="value">{{ block.gasUsed }}</span>
                  </div>
                </div>

                <div class="block-actions">
                  <el-button type="primary" text @click="viewBlock(block.hash)">
                    <i class="fas fa-eye"></i>
                    查看详情
                  </el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 分页 -->
      <div class="pagination-section">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="totalTransactions"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadData"
            @current-change="loadData"
        />
      </div>
    </main>

    <!-- 页脚 -->
    <footer class="page-footer">
      <div class="footer-content">
        <p>版权所有 © 2025 贷动花开平台</p>
        <p class="rednote">rednoteID:94164635886</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import Navigation from "@/components/index/Navigation.vue";

// 响应式数据
const activeMenu = ref('ledger')
const isConnected = ref(true)
const autoRefresh = ref(true)
const currentPage = ref(1)
const pageSize = ref(10)
const totalTransactions = ref(1560)

// 统计数据
const stats = reactive({
  totalBlocks: '1,234,567',
  totalTransactions: '45,678,901',
  activeWallets: '2,345,678',
  avgGasPrice: '25.6'
})

// 实时交易数据
const realtimeTransactions = ref([
  {
    hash: '0x7c5a35e9cb3e8ae0e221cd4705c...',
    type: 'transfer',
    from: '0x742d35Cc6634C0532925a3b8D...',
    to: '0x53d284357ec70cE289D6D6413...',
    amount: '1.245',
    gasUsed: '21,000',
    blockNumber: '18456789',
    timestamp: '2秒前',
    status: '成功'
  },
  {
    hash: '0x8d6a45e9cb3e8ae0e221cd4705c...',
    type: 'contract',
    from: '0x842d35Cc6634C0532925a3b8D...',
    to: '0x63d284357ec70cE289D6D6413...',
    amount: '0.845',
    gasUsed: '45,210',
    blockNumber: '18456789',
    timestamp: '5秒前',
    status: '成功'
  },
  {
    hash: '0x9e7a35e9cb3e8ae0e221cd4705c...',
    type: 'other',
    from: '0x942d35Cc6634C0532925a3b8D...',
    to: '0x73d284357ec70cE289D6D6413...',
    amount: '5.120',
    gasUsed: '32,150',
    blockNumber: '18456788',
    timestamp: '12秒前',
    status: '待确认'
  },
  {
    hash: '0x1a2b35e9cb3e8ae0e221cd4705c...',
    type: 'transfer',
    from: '0xa42d35Cc6634C0532925a3b8D...',
    to: '0xb3d284357ec70cE289D6D6413...',
    amount: '0.543',
    gasUsed: '21,000',
    blockNumber: '18456788',
    timestamp: '18秒前',
    status: '成功'
  },
  {
    hash: '0x2b3c45e9cb3e8ae0e221cd4705c...',
    type: 'contract',
    from: '0xb52d35Cc6634C0532925a3b8D...',
    to: '0xc4d284357ec70cE289D6D6413...',
    amount: '2.780',
    gasUsed: '67,890',
    blockNumber: '18456787',
    timestamp: '25秒前',
    status: '成功'
  }
])

// 最新区块数据
const latestBlocks = ref([
  {
    number: '18456789',
    hash: '0x5e7a35e9cb3e8ae0e221cd4705c...',
    timestamp: '2024-01-15 14:30:25',
    transactionCount: 156,
    miner: '0xE359ab04cEC41AC6c0dC886...',
    gasUsed: '12,456,789',
    confirmations: 12
  },
  {
    number: '18456788',
    hash: '0x4d6a35e9cb3e8ae0e221cd4705c...',
    timestamp: '2024-01-15 14:29:45',
    transactionCount: 89,
    miner: '0xF469ab04cEC41AC6c0dC886...',
    gasUsed: '8,945,123',
    confirmations: 8
  },
  {
    number: '18456787',
    hash: '0x3c5a35e9cb3e8ae0e221cd4705c...',
    timestamp: '2024-01-15 14:28:15',
    transactionCount: 234,
    miner: '0xD279ab04cEC41AC6c0dC886...',
    gasUsed: '15,678,901',
    confirmations: 5
  }
])

// 方法
const formatHash = (hash) => {
  return hash.length > 20 ? `${hash.substring(0, 10)}...${hash.substring(hash.length - 8)}` : hash
}

const formatAddress = (address) => {
  return address.length > 20 ? `${address.substring(0, 8)}...${address.substring(address.length - 6)}` : address
}

const getStatusType = (status) => {
  const typeMap = {
    '成功': 'success',
    '失败': 'danger',
    '待确认': 'warning',
    '打包中': 'info'
  }
  return typeMap[status] || 'info'
}

const viewTransaction = (hash) => {
  ElMessage.info(`查看交易详情: ${hash}`)
  // 实际项目中这里会跳转到交易详情页面
}

const viewBlock = (hash) => {
  ElMessage.info(`查看区块详情: ${hash}`)
  // 实际项目中这里会跳转到区块详情页面
}

const toggleAutoRefresh = () => {
  autoRefresh.value = !autoRefresh.value
  ElMessage.info(autoRefresh.value ? '已开启自动刷新' : '已关闭自动刷新')
}

const loadData = () => {
  // 模拟加载数据
  console.log('加载数据...', { page: currentPage.value, size: pageSize.value })
}

// 模拟实时数据更新
let refreshInterval = null

const startAutoRefresh = () => {
  if (refreshInterval) clearInterval(refreshInterval)
  refreshInterval = setInterval(() => {
    if (autoRefresh.value) {
      // 模拟新交易
      const newTransaction = {
        hash: `0x${Math.random().toString(16).substr(2, 40)}...`,
        type: ['transfer', 'contract', 'other'][Math.floor(Math.random() * 3)],
        from: `0x${Math.random().toString(16).substr(2, 40)}...`,
        to: `0x${Math.random().toString(16).substr(2, 40)}...`,
        amount: (Math.random() * 10).toFixed(3),
        gasUsed: (21000 + Math.random() * 30000).toFixed(0),
        blockNumber: '18456789',
        timestamp: '刚刚',
        status: '成功'
      }
      realtimeTransactions.value.unshift(newTransaction)

      // 保持列表长度
      if (realtimeTransactions.value.length > 10) {
        realtimeTransactions.value = realtimeTransactions.value.slice(0, 10)
      }
    }
  }, 3000)
}

// 生命周期
onMounted(() => {
  startAutoRefresh()
})

onUnmounted(() => {
  if (refreshInterval) clearInterval(refreshInterval)
})
</script>

<style scoped>
.blockchain-ledger-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #0c0e2b 0%, #1a1d3d 100%);
  color: #e0e0ff;
}

.page-header {
  background: rgba(13, 17, 54, 0.8);
  backdrop-filter: blur(10px);
  padding: 0 20px;
  border-bottom: 1px solid rgba(64, 224, 208, 0.3);
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 0;
}

.blog-title {
  background: linear-gradient(90deg, #40e0d0, #7b68ee);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  font-size: 28px;
  font-weight: bold;
  margin: 0;
}

.main-nav {
  flex: 1;
  display: flex;
  justify-content: center;
}

:deep(.el-menu--horizontal) {
  border-bottom: none;
}

:deep(.el-menu--horizontal .el-menu-item) {
  font-size: 16px;
  font-weight: 500;
  transition: all 0.3s ease;
}

:deep(.el-menu--horizontal .el-menu-item:hover) {
  background: rgba(64, 224, 208, 0.1);
  transform: translateY(-2px);
}

.main-content {
  flex: 1;
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px 20px;
  width: 100%;
}

/* 统计卡片 */
.stats-cards {
  margin-bottom: 30px;
}

.stat-card {
  background: rgba(25, 28, 60, 0.8);
  padding: 24px;
  border-radius: 12px;
  border: 1px solid rgba(64, 224, 208, 0.2);
  display: flex;
  align-items: center;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.stat-card:hover {
  transform: translateY(-4px);
  border-color: rgba(64, 224, 208, 0.5);
  box-shadow: 0 8px 25px rgba(64, 224, 208, 0.2);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
  color: white;
}

.stat-icon.blockchain {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.transaction {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.wallet {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.gas {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #40e0d0;
  margin-bottom: 4px;
}

.stat-label {
  color: #a0a0c0;
  font-size: 14px;
}

/* 实时交易流 */
.realtime-section {
  margin-bottom: 30px;
}

.realtime-card {
  background: rgba(25, 28, 60, 0.8);
  border: 1px solid rgba(64, 224, 208, 0.2);
  backdrop-filter: blur(10px);

}

:deep(.el-card__header) {
  background: rgba(13, 17, 54, 0.6);
  border-bottom: 1px solid rgba(64, 224, 208, 0.2);
  padding: 16px 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
  color: #40e0d0;
}

.transactions-list {
  max-height: 400px;
  overflow-y: auto;
}

.transaction-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid rgba(64, 224, 208, 0.1);
  transition: background-color 0.3s ease;
}

.transaction-item:hover {
  background: rgba(64, 224, 208, 0.05);
}

.transaction-item:last-child {
  border-bottom: none;
}

.transaction-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: rgba(64, 224, 208, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  color: #40e0d0;
}

.transaction-content {
  flex: 1;
}

.transaction-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.transaction-hash {
  font-family: 'Courier New', monospace;
  font-weight: 600;
  color: #e0e0ff;
  cursor: pointer;
  transition: color 0.3s ease;
}

.transaction-hash:hover {
  color: #40e0d0;
}

.transaction-time {
  color: #a0a0c0;
  font-size: 12px;
}

.transaction-details {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 14px;
}

.from-address, .to-address {
  font-family: 'Courier New', monospace;
  color: #c0c0e0;
}

.transaction-details i {
  color: #40e0d0;
  font-size: 12px;
}

.transaction-footer {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
}

.amount {
  font-weight: bold;
  color: #43e97b;
}

.gas, .block {
  color: #a0a0c0;
}

/* 区块卡片 */
.blocks-section {
  margin-bottom: 30px;
}

.section-title {
  color: #40e0d0;
  font-size: 24px;
  margin-bottom: 20px;
  border-left: 4px solid #40e0d0;
  padding-left: 12px;
}

.block-card {
  background: rgba(25, 28, 60, 0.8);
  border: 1px solid rgba(64, 224, 208, 0.2);
  backdrop-filter: blur(10px);
  margin-bottom: 20px;
  transition: all 0.3s ease;
}

.block-card:hover {
  transform: translateY(-2px);
  border-color: rgba(64, 224, 208, 0.5);
  box-shadow: 0 5px 15px rgba(64, 224, 208, 0.2);
}

.block-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.block-number {
  font-weight: 600;
  color: #40e0d0;
}

.block-content {
  padding: 8px 0;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
}

.info-item .label {
  color: #a0a0c0;
}

.info-item .value {
  color: #e0e0ff;
  font-weight: 500;
}

.info-item .hash, .info-item .miner {
  font-family: 'Courier New', monospace;
  cursor: pointer;
  transition: color 0.3s ease;
}

.info-item .hash:hover, .info-item .miner:hover {
  color: #40e0d0;
}

.block-actions {
  margin-top: 16px;
  text-align: center;
}

/* 分页 */
.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

:deep(.el-pagination) {
  --el-pagination-bg-color: rgba(25, 28, 60, 0.8);
  --el-pagination-text-color: #e0e0ff;
  --el-pagination-border-color: rgba(64, 224, 208, 0.2);
  --el-pagination-hover-color: #40e0d0;
}

:deep(.el-pagination .btn-prev),
:deep(.el-pagination .btn-next),
:deep(.el-pagination .number) {
  background: rgba(25, 28, 60, 0.8);
  border: 1px solid rgba(64, 224, 208, 0.2);
  color: #e0e0ff;
}

:deep(.el-pagination .number:hover),
:deep(.el-pagination .btn-prev:hover),
:deep(.el-pagination .btn-next:hover) {
  color: #40e0d0;
  border-color: #40e0d0;
}

:deep(.el-pagination .number.active) {
  background: #40e0d0;
  border-color: #40e0d0;
  color: #0c0e2b;
}

/* 页脚 */
.page-footer {
  background: rgba(13, 17, 54, 0.8);
  color: #a0a0c0;
  text-align: center;
  padding: 30px 20px;
  margin-top: auto;
  border-top: 1px solid rgba(64, 224, 208, 0.2);
}

.footer-content p {
  margin: 5px 0;
}

.rednote {
  color: #ff6b6b;
  font-weight: bold;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    padding: 20px 0;
  }

  .blog-title {
    margin-bottom: 20px;
  }

  .stats-cards .el-col {
    margin-bottom: 16px;
  }

  .blocks-section .el-col {
    margin-bottom: 16px;
  }

  .transaction-details {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }

  .transaction-footer {
    flex-wrap: wrap;
    gap: 8px;
  }

  .card-header {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
}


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