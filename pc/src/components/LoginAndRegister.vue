<template>
  <div class="login-container">
    <div class="login-box">
      <div class="form-header">
        <h2>{{ isLogin ? '登录' : '注册' }}</h2>
      </div>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        class="login-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item v-if="!isLogin" label="确认密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        
        <el-form-item v-if="!isLogin" label="邮箱" prop="email">
          <el-input
            v-model="form.email"
            placeholder="请输入邮箱"
            :prefix-icon="Message"
          />
        </el-form-item>
        
        
          <div class="button-container-parent">
            <div class="button-container">
              <el-button
                type="primary"
                :loading="loading"
                @click="handleSubmit"
                class="submit-btn"
              >
                {{ isLogin ? '登录' : '注册' }}
              </el-button>
            </div>
          </div>
        
      </el-form>
      
      <div class="switch-form">
        <span>{{ isLogin ? '还没有账号？' : '已有账号？' }}</span>
        <el-button type="text" @click="toggleForm">
          {{ isLogin ? '去注册' : '去登录' }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Message } from '@element-plus/icons-vue'
import { useAuthStore } from '../store/auth'
import { register } from '../api/auth'

const router = useRouter()
const authStore = useAuthStore()

// 表单引用
const formRef = ref()
const loading = ref(false)
const isLogin = ref(true)

// 表单数据
const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: ''
})

// 表单验证规则
const validatePassword = (rule, value, callback) => {
  if (!isLogin.value) {
    if (value !== form.password) {
      callback(new Error('两次输入密码不一致!'))
    } else {
      callback()
    }
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validatePassword, trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
  ]
}

// 切换登录/注册表单
const toggleForm = () => {
  isLogin.value = !isLogin.value
  resetForm()
}

// 重置表单
const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      
      try {
        if (isLogin.value) {
          // 登录
          await authStore.login({
            username: form.username,
            password: form.password
          })
          
          ElMessage.success('登录成功！')
          router.push('/search')
        } else {
          // 注册
          await register({
            username: form.username,
            password: form.password,
            email: form.email
          })
          
          ElMessage.success('注册成功！请登录')
          toggleForm()
        }
      } catch (error) {
       
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped lang="scss">
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  // background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  
  
  .login-box {
    width: 400px;
    padding: 40px;
    background: #f8f9fa;
    border-radius: 10px;
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
    border: palegreen 1px solid;
    
    .form-header {
      text-align: center;
      margin-bottom: 30px;
      
      h2 {
        color: #333;
        font-size: 24px;
        margin: 0;
      }
    }
    
    .login-form {
      .submit-btn {
        width: 100%;
        height: 30px;
        margin-top: 10px;
      }
    }
    
    .switch-form {
      text-align: center;
      margin-top: 20px;
      color: #666;
      
      .el-button {
        padding: 0;
        margin-left: 5px;
      }
    }
  }
}
.button-container{
  
  display: flex;
  justify-content: center;
}
.button-container-parent{
  width: 100%;
  display: flex;
  justify-content: center;  
}
@media (max-width: 768px) {
  .login-container .login-box {
    width: 90%;
    padding: 30px 20px;
  }
}
</style>