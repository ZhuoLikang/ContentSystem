<template>
  <div class="access-apply">
    <div class="apply-container">
      <div class="title-container">
        <h3 class="apply-title">系统盘申请</h3>
      </div>
      
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        label-position="top"
      >
        <el-form-item label="联系方式" prop="contact">
          <el-input
            v-model="formData.contactWay"
            placeholder="请输入手机号或邮箱"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="申请理由" prop="reason">
          <el-input
            v-model="formData.reason"
            type="textarea"
            :rows="6"
            placeholder="请详细描述申请系统盘的原因和用途..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item>
          <div class="operation-container">
            <el-button
              type="primary"
              :loading="submitting"
              @click="handleSubmit"
            >
              提交
            </el-button>
            <el-button @click="handleReset">
              重置
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/store/auth'
import { systemDiskApplyNetworkApi } from '@/api/systemdiskapply'
const userStore = useAuthStore()
const formRef = ref(null)

const formData = reactive({
  userId: '',
  contactWay: '',
  reason: ''
})

const formRules = {
  contactWay: [
    { required: true, message: '请输入联系方式', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (!value) {
          callback()
          return
        }
        const phoneReg = /^1[3-9]\d{9}$/
        const emailReg = /^[^\s@]+@([^\s@]+\.)+[^\s@]+$/
        if (phoneReg.test(value) || emailReg.test(value)) {
          callback()
        } else {
          callback(new Error('请输入正确的手机号或邮箱'))
        }
      },
      trigger: 'blur'
    }
  ],
  reason: [
    { required: true, message: '请输入申请理由', trigger: 'blur' },
    { min: 10, message: '申请理由至少需要10个字符', trigger: 'blur' },
    { max: 500, message: '申请理由不能超过500个字符', trigger: 'blur' }
  ]
}

const submitting = ref(false)

const handleSubmit = async () => {
  if (!formRef.value) return
  console.log(userStore.userInfo.username)
  formData.userId = userStore.userInfo.id
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      
      // 模拟提交请求
      try {
        const response = systemDiskApplyNetworkApi.applyForSystemDisk(formData)
        if(response.code==200){
          ElMessage.success('申请提交成功！')
        }
        
        handleReset()
      } catch (error) {
        ElMessage.error('提交失败，请稍后重试')
      } finally {
        submitting.value = false
      }
    } else {
      ElMessage.warning('请完善表单信息')
    }
  })
}

const handleReset = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
}
</script>

<style scoped>
.access-apply {
  width: 70%;
  display: flex;
  /* justify-content: center; */
  /* align-items: center; */
  min-height: 500px;
  /* background-color: #f5f7fa; */
  padding: 20px;
  margin: 0 auto;
  
}

.apply-container {
  width: 100%;
  /* max-width: 600px; */
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 32px 40px 40px;
  border: palegreen 1px solid;
}
.title-container{
  margin: 0 auto;
  display: flex;
  justify-content: center;
}
.apply-title {
  text-align: center;
  font-size: 20px;
  font-weight: 500;
  color: #303133;
  margin: 0 0 32px 0;
  padding-bottom: 16px;
  /* border-bottom: 2px solid #409eff; */
  display: inline-block;
  width: auto;
}
.operation-container{
  
  margin: 0 auto;
  margin-top: 40px;
}
:deep(.el-form) {
  .el-form-item__label {
    font-weight: 500;
    color: #606266;
  }
  
  .el-input__wrapper,
  .el-textarea__inner {
    transition: all 0.3s;
  }
  
  .el-button--primary {
    width: 100px;
  }
  
  .el-button + .el-button {
    margin-left: 16px;
  }
}
</style>