<template>


  <div class="layout-container" style="position: sticky">


    <!-- 在背景上的菜单 -->
    <div class="overlay-menu">
      <!-- 这里可以放你的菜单组件 -->

      <Navigation />
    </div>

  </div>

  <div class="user-assets-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>资产与资金管理</h1>
      <p>实时监控您的资产状况和资金流水</p>
    </div>

    <!-- 资产卡片区域 -->
    <div class="assets-section">
      <el-row :gutter="20">
        <!-- 总资产卡片 -->
        <el-col :span="8">
          <el-card class="asset-card total-assets">
            <template #header>
              <div class="card-header">
                <span>总资产</span>
                <el-tag type="success">实时</el-tag>
              </div>
            </template>
            <div class="asset-content">
              <div class="amount">¥ {{ totalAssets }}</div>
              <div class="description">包含所有绑定的账户余额</div>
            </div>
          </el-card>
        </el-col>

        <!-- 可用余额卡片 -->
        <el-col :span="8">
          <el-card class="asset-card available-balance">
            <template #header>
              <div class="card-header">
                <span>可用余额</span>
                <el-tag type="primary">可提现</el-tag>
              </div>
            </template>
            <div class="asset-content">
              <div class="amount">¥ {{ availableBalance }}</div>
              <div class="description">立即可用于交易的资金</div>
            </div>
          </el-card>
        </el-col>

        <!-- 冻结资金卡片 -->
        <el-col :span="8">
          <el-card class="asset-card frozen-balance">
            <template #header>
              <div class="card-header">
                <span>冻结资金</span>
                <el-tag type="info">冻结中</el-tag>
              </div>
            </template>
            <div class="asset-content">
              <div class="amount">¥ {{ frozenBalance }}</div>
              <div class="description">交易中暂时不可用的资金</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 绑定的账户余额 -->
    <div class="accounts-section">
      <el-card class="accounts-card">
        <template #header>
          <div class="card-header">
            <span>绑定的账户余额</span>
            <el-button type="primary" size="small" @click="refreshBalances">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </template>

        <el-table :data="accountBalances" style="width: 100%">
          <el-table-column prop="accountName" label="账户名称" width="180" />
          <el-table-column prop="accountNumber" label="账户号码" width="200" />
          <el-table-column prop="balance" label="余额" width="150">
            <template #default="scope">
              <span class="balance-amount">¥ {{ scope.row.balance }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="currency" label="币种" width="100" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="scope">
              <el-tag :type="scope.row.status === '正常' ? 'success' : 'danger'">
                {{ scope.row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="scope">
              <el-button link type="primary" @click="viewAccountDetail(scope.row)">
                查看详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 个人资金流水 -->
    <div class="transactions-section">
      <el-card class="transactions-card">
        <template #header>
          <div class="card-header">
            <span>个人资金流水</span>
            <div class="header-actions">
              <el-date-picker
                  v-model="dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  @change="loadTransactions"
              />
              <el-button type="primary" @click="exportTransactions">
                <el-icon><Download /></el-icon>
                导出流水
              </el-button>
            </div>
          </div>
        </template>

        <el-table :data="transactions" style="width: 100%">
          <el-table-column prop="date" label="日期" width="120">
            <template #default="scope">
              {{ formatDate(scope.row.date) }}
            </template>
          </el-table-column>
          <el-table-column prop="time" label="时间" width="100" />
          <el-table-column prop="type" label="类型" width="120">
            <template #default="scope">
              <el-tag :type="getTransactionTypeColor(scope.row.type)">
                {{ scope.row.type }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" width="150">
            <template #default="scope">
              <span :class="getAmountClass(scope.row.amount)">
                {{ scope.row.amount > 0 ? '+' : '' }}¥ {{ Math.abs(scope.row.amount) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="counterparty" label="对方账户" width="180" />
          <el-table-column prop="description" label="描述" />
          <el-table-column prop="balance" label="余额" width="150">
            <template #default="scope">
              ¥ {{ scope.row.balance }}
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="totalTransactions"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadTransactions"
              @current-change="loadTransactions"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Download } from '@element-plus/icons-vue'
import Navigation from "@/components/index/Navigation.vue";

// 响应式数据
const totalAssets = ref('1,234,567.89')
const availableBalance = ref('987,654.32')
const frozenBalance = ref('246,913.57')

// 账户余额数据
const accountBalances = ref([
  {
    accountName: '主储蓄账户',
    accountNumber: '6222 ******** 1234',
    balance: '654,321.00',
    currency: 'CNY',
    status: '正常'
  },
  {
    accountName: '投资账户',
    accountNumber: '6222 ******** 5678',
    balance: '345,678.90',
    currency: 'CNY',
    status: '正常'
  },
  {
    accountName: '信用账户',
    accountNumber: '6222 ******** 9012',
    balance: '-12,345.67',
    currency: 'CNY',
    status: '正常'
  },
  {
    accountName: '美元账户',
    accountNumber: '4567 ******** 3456',
    balance: '50,000.00',
    currency: 'USD',
    status: '正常'
  }
])

// 交易流水数据
const transactions = ref([])
const dateRange = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const totalTransactions = ref(0)

// 方法
const refreshBalances = async () => {
  try {
    ElMessage.success('余额刷新成功')
    // 这里可以调用API刷新数据
  } catch (error) {
    ElMessage.error('刷新失败')
  }
}

const viewAccountDetail = (account) => {
  ElMessageBox.alert(`账户详情：${account.accountName}`, '账户信息', {
    confirmButtonText: '确定'
  })
}

const loadTransactions = () => {
  // 模拟加载交易数据
  const mockTransactions = []
  const types = ['收入', '支出', '转账', '理财', '退款']
  const counterparts = ['支付宝', '微信支付', '银行转账', '证券账户', '基金公司']

  for (let i = 0; i < pageSize.value; i++) {
    const amount = (Math.random() - 0.5) * 10000
    mockTransactions.push({
      id: i + 1,
      date: new Date(Date.now() - i * 24 * 60 * 60 * 1000),
      time: '14:30:25',
      type: types[Math.floor(Math.random() * types.length)],
      amount: amount,
      counterparty: counterparts[Math.floor(Math.random() * counterparts.length)],
      description: '交易描述信息',
      balance: 1000000 + amount * (i + 1)
    })
  }

  transactions.value = mockTransactions
  totalTransactions.value = 156
}

const exportTransactions = () => {
  ElMessage.success('导出功能开发中...')
}

const formatDate = (date) => {
  return new Date(date).toLocaleDateString('zh-CN')
}

const getTransactionTypeColor = (type) => {
  const colorMap = {
    '收入': 'success',
    '支出': 'danger',
    '转账': 'warning',
    '理财': 'primary',
    '退款': 'info'
  }
  return colorMap[type] || 'info'
}

const getAmountClass = (amount) => {
  return amount > 0 ? 'amount-positive' : 'amount-negative'
}

// 生命周期
onMounted(() => {
  loadTransactions()
})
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

.user-assets-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 24px;
  text-align: center;
}

.page-header h1 {
  color: #303133;
  margin-bottom: 8px;
  font-size: 28px;
}

.page-header p {
  color: #909399;
  font-size: 14px;
}

.assets-section {
  margin-bottom: 24px;
}

.asset-card {
  height: 140px;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.asset-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.asset-content {
  text-align: center;
}

.amount {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #303133;
}

.description {
  color: #909399;
  font-size: 14px;
}

.accounts-section,
.transactions-section {
  margin-bottom: 24px;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.balance-amount {
  font-weight: 600;
  color: #67c23a;
}

.amount-positive {
  color: #67c23a;
  font-weight: 600;
}

.amount-negative {
  color: #f56c6c;
  font-weight: 600;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 卡片颜色主题 */
.total-assets {
  border-left: 4px solid #67c23a;
}

.available-balance {
  border-left: 4px solid #409eff;
}

.frozen-balance {
  border-left: 4px solid #909399;
}
</style>