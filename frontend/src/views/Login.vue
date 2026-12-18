<template>
  <div class="auth">
    <section class="intro">
      <div class="intro-top">
        <div class="logo">
          <span class="logo-mark">🐾</span>
          <span class="logo-name">爪伴</span>
        </div>
        <span class="logo-tag">JavaEE 期末项目</span>
      </div>

      <div class="intro-body">
        <h1>假期离校，<br />毛孩子也有<span>靠谱的托付</span>。</h1>
        <p>
          面向本校学生的宠物寄养 / 上门代喂撮合平台。认证、托管付款、每日打卡、
          异常上报与交接结算，全流程留痕，让一次口头托付变成一笔可追溯的交易。
        </p>
        <div class="flow">
          <div v-for="(step, index) in steps" :key="step" class="flow-item">
            <span class="flow-index">{{ index + 1 }}</span>
            {{ step }}
          </div>
        </div>
      </div>

      <div class="intro-foot">
        <div class="stat">
          <b>3</b>
          <span>角色权限</span>
        </div>
        <div class="stat">
          <b>8</b>
          <span>状态流转</span>
        </div>
        <div class="stat">
          <b>100%</b>
          <span>过程留痕</span>
        </div>
      </div>

      <div class="blob blob-a"></div>
      <div class="blob blob-b"></div>
      <div class="paw">🐾</div>
    </section>

    <section class="panel">
      <div class="panel-card">
        <div class="panel-head">
          <h2>{{ tab === 'login' ? '欢迎回来' : '创建账号' }}</h2>
          <p>{{ tab === 'login' ? '登录后继续你的托管旅程' : '注册后即可发布需求或申请接单' }}</p>
        </div>

        <el-tabs v-model="tab" class="tabs" stretch>
          <el-tab-pane label="登录" name="login">
            <el-form :model="loginForm" label-position="top" size="large" @keyup.enter="doLogin">
              <el-form-item label="用户名">
                <el-input v-model="loginForm.username" placeholder="请输入用户名" :prefix-icon="User" clearable />
              </el-form-item>
              <el-form-item label="密码">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  show-password
                  placeholder="请输入密码"
                  :prefix-icon="Lock"
                />
              </el-form-item>
              <el-button class="submit" type="primary" :loading="loading" @click="doLogin">登录</el-button>
            </el-form>

            <div class="demo">
              <div class="demo-title">演示账号 · 一键填入</div>
              <div class="demo-list">
                <button v-for="account in accounts" :key="account.username" class="demo-chip" @click="fill(account)">
                  <span class="demo-emoji">{{ account.emoji }}</span>
                  <span>
                    <b>{{ account.label }}</b>
                    <i>{{ account.username }} / 123456</i>
                  </span>
                </button>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <el-form ref="registerRef" :model="registerForm" :rules="rules" label-position="top" size="large">
              <div class="role-picker">
                <div
                  v-for="role in roles"
                  :key="role.value"
                  class="role-option"
                  :class="{ picked: registerForm.role === role.value }"
                  @click="registerForm.role = role.value"
                >
                  <span class="role-emoji">{{ role.emoji }}</span>
                  <b>{{ role.label }}</b>
                  <i>{{ role.desc }}</i>
                </div>
              </div>
              <el-form-item label="用户名" prop="username">
                <el-input v-model="registerForm.username" placeholder="4-20 位字母、数字或下划线" />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="registerForm.nickname" placeholder="同学们怎么称呼你" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="registerForm.phone" placeholder="用于联系与找回账号" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="registerForm.password" type="password" show-password placeholder="至少 6 位" />
              </el-form-item>
              <el-button class="submit" type="primary" :loading="loading" @click="doRegister">注册并登录</el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const tab = ref('login')
const loading = ref(false)
const registerRef = ref()

const steps = ['发布需求', '寄养人申请', '主人选定', '托管付款', '每日打卡', '交接结算']

const accounts = [
  { label: '宠物主人', username: 'owner', emoji: '🧑‍🎓' },
  { label: '寄养人', username: 'sitter', emoji: '🧑‍🍳' },
  { label: '平台管理员', username: 'admin', emoji: '🛡️' }
]

const roles = [
  { value: 'OWNER', label: '我是宠物主人', desc: '发布寄养 / 代喂需求', emoji: '🐱' },
  { value: 'SITTER', label: '我是寄养人', desc: '认证后接单赚零花', emoji: '🏡' }
]

const loginForm = reactive({ username: 'owner', password: '123456' })
const registerForm = reactive({
  username: '',
  nickname: '',
  phone: '',
  password: '',
  role: 'OWNER'
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '长度需在 4-20 位之间', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' }
  ]
}

const fill = (account) => {
  loginForm.username = account.username
  loginForm.password = '123456'
}

const doLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await auth.login(loginForm)
    ElMessage.success('登录成功')
    router.replace(route.query.redirect || '/home')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

const doRegister = async () => {
  await registerRef.value.validate()
  loading.value = true
  try {
    await auth.register(registerForm)
    ElMessage.success('注册成功，欢迎加入爪伴')
    router.replace('/home')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) minmax(420px, 0.9fr);
  background: #f4f6ef;
}

.intro {
  position: relative;
  overflow: hidden;
  padding: 40px 54px;
  background: linear-gradient(150deg, #1f4438 0%, #2e6b5a 60%, #3c7d69 100%);
  color: #eef5ef;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.intro-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  z-index: 2;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-mark {
  width: 44px;
  height: 44px;
  border-radius: 15px;
  background: #f6e7ce;
  display: grid;
  place-items: center;
  font-size: 22px;
}

.logo-name {
  font-size: 24px;
  font-weight: 800;
  letter-spacing: 3px;
}

.logo-tag {
  font-size: 11px;
  padding: 6px 12px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.22);
  color: #cfe0d5;
  letter-spacing: 1px;
}

.intro-body {
  position: relative;
  z-index: 2;
  max-width: 560px;
}

.intro-body h1 {
  font-size: 44px;
  line-height: 1.24;
  font-weight: 800;
  letter-spacing: -1px;
}

.intro-body h1 span {
  color: #f3c9a4;
  position: relative;
}

.intro-body p {
  margin-top: 20px;
  font-size: 15px;
  line-height: 1.9;
  color: #c8d9cd;
  max-width: 500px;
}

.flow {
  display: flex;
  flex-wrap: wrap;
  gap: 9px;
  margin-top: 28px;
}

.flow-item {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 12px;
  padding: 7px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.09);
  border: 1px solid rgba(255, 255, 255, 0.12);
  color: #dcebdf;
}

.flow-index {
  width: 17px;
  height: 17px;
  border-radius: 50%;
  background: #f3c9a4;
  color: #3a2413;
  font-size: 10px;
  font-weight: 800;
  display: grid;
  place-items: center;
}

.intro-foot {
  display: flex;
  gap: 40px;
  position: relative;
  z-index: 2;
}

.stat b {
  display: block;
  font-size: 26px;
  color: #f6e7ce;
}

.stat span {
  font-size: 12px;
  color: #a9c0b2;
  letter-spacing: 1px;
}

.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(10px);
  opacity: 0.5;
}

.blob-a {
  width: 420px;
  height: 420px;
  right: -140px;
  top: -120px;
  background: radial-gradient(circle, rgba(243, 201, 164, 0.35), transparent 65%);
}

.blob-b {
  width: 360px;
  height: 360px;
  left: -120px;
  bottom: -120px;
  background: radial-gradient(circle, rgba(132, 189, 160, 0.4), transparent 65%);
}

.paw {
  position: absolute;
  right: 60px;
  bottom: 130px;
  font-size: 150px;
  opacity: 0.08;
  transform: rotate(-16deg);
}

.panel {
  display: grid;
  place-items: center;
  padding: 40px;
}

.panel-card {
  width: 100%;
  max-width: 430px;
  background: #fff;
  border-radius: 26px;
  padding: 34px 34px 30px;
  box-shadow: 0 24px 60px rgba(28, 48, 40, 0.1);
  border: 1px solid #edf0e9;
}

.panel-head h2 {
  font-size: 26px;
  letter-spacing: -0.5px;
}

.panel-head p {
  color: var(--muted);
  font-size: 13px;
  margin-top: 8px;
}

.tabs {
  margin-top: 18px;
}

.submit {
  width: 100%;
  height: 44px;
  font-size: 15px;
  font-weight: 600;
  margin-top: 4px;
}

.demo {
  margin-top: 24px;
  border-top: 1px dashed var(--line);
  padding-top: 18px;
}

.demo-title {
  font-size: 12px;
  color: var(--muted);
  margin-bottom: 10px;
}

.demo-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.demo-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 12px;
  border-radius: 12px;
  border: 1px solid var(--line);
  background: #fafbf8;
  cursor: pointer;
  text-align: left;
  transition: all 0.18s;
}

.demo-chip:hover {
  border-color: var(--brand);
  background: var(--brand-soft);
}

.demo-emoji {
  font-size: 18px;
}

.demo-chip b {
  display: block;
  font-size: 13px;
  color: var(--ink);
}

.demo-chip i {
  display: block;
  font-style: normal;
  font-size: 11px;
  color: var(--muted);
  margin-top: 1px;
}

.role-picker {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-bottom: 18px;
}

.role-option {
  border: 1.5px solid var(--line);
  border-radius: 14px;
  padding: 12px;
  cursor: pointer;
  transition: all 0.18s;
  background: #fafbf8;
}

.role-option.picked {
  border-color: var(--brand);
  background: var(--brand-soft);
  box-shadow: inset 0 0 0 1px var(--brand);
}

.role-emoji {
  font-size: 20px;
  display: block;
  margin-bottom: 6px;
}

.role-option b {
  display: block;
  font-size: 13px;
}

.role-option i {
  font-style: normal;
  font-size: 11px;
  color: var(--muted);
  margin-top: 3px;
  display: block;
}

@media (max-width: 980px) {
  .auth {
    grid-template-columns: 1fr;
  }
  .intro {
    padding: 28px;
    min-height: 300px;
  }
  .intro-body h1 {
    font-size: 30px;
  }
  .intro-foot,
  .flow {
    display: none;
  }
  .panel {
    padding: 24px;
  }
}
</style>
