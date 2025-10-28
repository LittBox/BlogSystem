<template>
  <div class="contact-container">
    <!-- 页面头部 -->
    <div class="layout-container" style="position: sticky">


      <!-- 在背景上的菜单 -->
      <div class="overlay-menu">
        <!-- 这里可以放你的菜单组件 -->

        <Navigation />
      </div>

    </div>

    <!-- 主要内容区域 -->
    <main class="main-content">
      <div class="contact-wrapper">
        <!-- 左侧联系信息 -->
        <div class="contact-info">
          <h2>在线留言</h2>
          <p class="contact-desc">有任何问题或建议，欢迎给我留言！</p>

          <div class="info-cards">
            <div class="info-card">
              <el-icon class="card-icon"><Message /></el-icon>
              <div class="card-content">
                <h3>邮箱联系</h3>
                <p>contact@myblog.com</p>
              </div>
            </div>

            <div class="info-card">
              <el-icon class="card-icon"><Phone /></el-icon>
              <div class="card-content">
                <h3>手机号码</h3>
                <p>138****5678</p>
              </div>
            </div>

            <div class="info-card">
              <el-icon class="card-icon"><Clock /></el-icon>
              <div class="card-content">
                <h3>回复时间</h3>
                <p>24小时内回复</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧留言表单 -->
        <div class="contact-form">
          <el-form
              ref="formRef"
              :model="form"
              :rules="rules"
              label-width="80px"
              class="message-form"
          >
            <el-form-item label="用户名" prop="username">
              <el-input
                  v-model="form.username"
                  placeholder="请输入您的用户名"
                  size="large"
              />
            </el-form-item>

            <el-form-item label="密码" prop="password">
              <el-input
                  v-model="form.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  show-password
              />
            </el-form-item>

            <el-form-item label="Email" prop="email">
              <el-input
                  v-model="form.email"
                  placeholder="请输入邮箱地址"
                  size="large"
              />
            </el-form-item>

            <el-form-item label="手机号" prop="phone">
              <el-input
                  v-model="form.phone"
                  placeholder="请输入手机号码"
                  size="large"
              />
            </el-form-item>

            <el-form-item label="验证码" prop="captcha">
              <div class="captcha-container">
                <el-input
                    v-model="form.captcha"
                    placeholder="请输入验证码"
                    size="large"
                    class="captcha-input"
                />
                <div class="captcha-code" @click="refreshCaptcha">
                  {{ captchaText }}
                </div>
              </div>
            </el-form-item>

            <el-form-item label="留言内容" prop="message">
              <el-input
                  v-model="form.message"
                  type="textarea"
                  :rows="5"
                  placeholder="请输入您的留言内容..."
                  maxlength="500"
                  show-word-limit
              />
            </el-form-item>

            <el-form-item>
              <el-button
                  type="primary"
                  size="large"
                  @click="submitForm"
                  :loading="loading"
                  class="submit-btn"
              >
                <el-icon><ChatDotRound /></el-icon>
                我要留言
              </el-button>
              <el-button size="large" @click="resetForm">
                重置
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>

      <!-- 留言列表 -->
      <div class="messages-section" v-if="messages.length > 0">
        <h3>最新留言</h3>
        <div class="messages-list">
          <div
              v-for="message in messages"
              :key="message.id"
              class="message-item"
          >
            <div class="message-header">
              <span class="user-name">{{ message.username }}</span>
              <span class="message-time">{{ message.time }}</span>
            </div>
            <div class="message-content">
              {{ message.content }}
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- 页脚 -->
    <footer class="page-footer">
      <div class="footer-content">
        <p>版权所有 © 2024 我的个人博客</p>
        <p class="rednote">rednoteID:94164635886</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Message, Phone, Clock, ChatDotRound } from '@element-plus/icons-vue'
import Navigation from "@/components/index/Navigation.vue";

// 响应式数据
const activeMenu = ref('/contact')
const formRef = ref()
const loading = ref(false)
const captchaText = ref('')

// 表单数据
const form = reactive({
  username: '',
  password: '',
  email: '',
  phone: '',
  captcha: '',
  message: ''
})

// 验证规则
const rules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号码', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ],
  message: [
    { required: true, message: '请输入留言内容', trigger: 'blur' },
    { min: 10, message: '留言内容至少 10 个字符', trigger: 'blur' }
  ]
})

// 留言列表数据
const messages = ref([
  {
    id: 1,
    username: '张三',
    time: '2024-01-15 14:30',
    content: '这个博客设计得很不错，内容也很丰富！'
  },
  {
    id: 2,
    username: '李四',
    time: '2024-01-14 10:20',
    content: '期待看到更多关于前端技术的分享。'
  }
])

// 方法
const generateCaptcha = () => {
  const chars = 'ABCDEFGHJKMNPQRSTWXYZabcdefhijkmnprstwxyz2345678'
  let result = ''
  for (let i = 0; i < 4; i++) {
    result += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  captchaText.value = result
}

const refreshCaptcha = () => {
  generateCaptcha()
}

const submitForm = async () => {
  if (!formRef.value) return

  try {
    loading.value = true

    // 验证表单
    await formRef.value.validate()

    // 验证验证码
    if (form.captcha.toUpperCase() !== captchaText.value.toUpperCase()) {
      ElMessage.error('验证码错误，请重新输入')
      refreshCaptcha()
      return
    }

    // 模拟提交
    setTimeout(() => {
      // 添加到留言列表
      messages.value.unshift({
        id: Date.now(),
        username: form.username,
        time: new Date().toLocaleString('zh-CN'),
        content: form.message
      })

      ElMessage.success('留言提交成功！')
      resetForm()
      loading.value = false
    }, 1000)

  } catch (error) {
    loading.value = false
    ElMessage.error('请完善表单信息')
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
  refreshCaptcha()
}

// 生命周期
onMounted(() => {
  generateCaptcha()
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


.contact-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.page-header {
  background: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 0 20px;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.blog-title {
  color: #e74c3c;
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
}

.main-content {
  flex: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  width: 100%;
}

.contact-wrapper {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 40px;
  margin-bottom: 40px;
}

.contact-info h2 {
  color: #333;
  font-size: 32px;
  margin-bottom: 16px;
}

.contact-desc {
  color: #666;
  font-size: 16px;
  margin-bottom: 30px;
  line-height: 1.6;
}

.info-cards {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease;
}

.info-card:hover {
  transform: translateY(-4px);
}

.card-icon {
  font-size: 32px;
  color: #e74c3c;
  margin-right: 16px;
}

.card-content h3 {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 18px;
}

.card-content p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.contact-form {
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.message-form {
  max-width: 500px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #333;
}

.captcha-container {
  display: flex;
  gap: 12px;
  align-items: center;
}

.captcha-input {
  flex: 1;
}

.captcha-code {
  width: 100px;
  height: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 18px;
  letter-spacing: 2px;
  border-radius: 6px;
  cursor: pointer;
  user-select: none;
  transition: opacity 0.3s ease;
}

.captcha-code:hover {
  opacity: 0.8;
}

.submit-btn {
  width: 200px;
}

.messages-section {
  background: white;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.messages-section h3 {
  color: #333;
  font-size: 24px;
  margin-bottom: 20px;
  border-bottom: 2px solid #e74c3c;
  padding-bottom: 10px;
}

.messages-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message-item {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 4px solid #e74c3c;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.user-name {
  font-weight: bold;
  color: #333;
}

.message-time {
  color: #999;
  font-size: 14px;
}

.message-content {
  color: #666;
  line-height: 1.6;
}

.page-footer {
  background: #2c3e50;
  color: white;
  text-align: center;
  padding: 30px 20px;
}

.footer-content p {
  margin: 5px 0;
}

.rednote {
  color: #e74c3c;
  font-weight: bold;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .contact-wrapper {
    grid-template-columns: 1fr;
    gap: 30px;
  }

  .header-content {
    flex-direction: column;
    padding: 20px 0;
  }

  .blog-title {
    margin-bottom: 20px;
  }

  .contact-form {
    padding: 20px;
  }
}
</style>