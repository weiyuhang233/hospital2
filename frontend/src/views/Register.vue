<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-left">
        <div class="logo-container">
          <div class="logo-icon-wrapper">
            <svg class="logo-icon" viewBox="0 0 1024 1024" width="60" height="60">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#ffffff" opacity="0.3"/>
              <path d="M512 85.3c235.6 0 426.7 191.1 426.7 426.7S747.6 938.7 512 938.7 85.3 747.6 85.3 512 276.4 85.3 512 85.3z m0 85.4c-188.5 0-341.3 152.8-341.3 341.3S323.5 853.3 512 853.3 853.3 700.5 853.3 512 700.5 170.7 512 170.7z" fill="#ffffff"/>
              <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#ffffff"/>
            </svg>
          </div>
          <h2 class="title">校园医院预约系统</h2>
        </div>
        <div class="features">
          <div class="feature-item">
            <svg class="feature-icon" viewBox="0 0 1024 1024" width="28" height="28">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#4ecdc4" opacity="0.3"/>
              <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#4ecdc4"/>
            </svg>
            <span>专业医疗服务</span>
          </div>
          <div class="feature-item">
            <svg class="feature-icon" viewBox="0 0 1024 1024" width="28" height="28">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#4ecdc4" opacity="0.3"/>
              <path d="M298.7 426.7h426.6v85.3H298.7v-85.3z m85.3 85.3h256v170.7H384V512z m128-213.3v128h-128v85.3h128v256h85.3v-256h128v-85.3h-128v-128h-85.3z" fill="#4ecdc4"/>
            </svg>
            <span>便捷预约挂号</span>
          </div>
          <div class="feature-item">
            <svg class="feature-icon" viewBox="0 0 1024 1024" width="28" height="28">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#4ecdc4" opacity="0.3"/>
              <path d="M682.7 298.7v512H341.3v-512h341.4z m-85.4 85.3H426.7v85.3h170.6v-85.3z m0 170.7H426.7v85.3h170.6v-85.3z m0 170.6H426.7v85.4h170.6v-85.4z" fill="#4ecdc4"/>
            </svg>
            <span>健康档案管理</span>
          </div>
        </div>
      </div>
      <div class="register-right">
        <div class="register-form-container">
          <div class="welcome-section">
            <h2 class="welcome-title">欢迎注册</h2>
            <p class="welcome-subtitle">校园医院预约系统</p>
          </div>
          <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="form.username" autocomplete="username">
                  <i slot="prefix" class="el-icon-user"></i>
                </el-input>
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="form.password" type="password" autocomplete="new-password">
                  <i slot="prefix" class="el-icon-lock"></i>
                </el-input>
              </el-form-item>
              <el-form-item label="姓名" prop="realName">
                <el-input v-model="form.realName">
                  <i slot="prefix" class="el-icon-user-solid"></i>
                </el-input>
              </el-form-item>
              <el-form-item label="角色" prop="roleCode">
                <el-select v-model="form.roleCode" placeholder="选择角色">
                  <i slot="prefix" class="el-icon-s-custom"></i>
                  <el-option label="学生" value="STUDENT" />
                  <el-option label="教师" value="TEACHER" />
                  <el-option label="医生" value="DOCTOR" />
                </el-select>
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="form.phone">
                  <i slot="prefix" class="el-icon-phone"></i>
                </el-input>
              </el-form-item>
              <el-form-item label="学号" prop="studentNo" v-if="form.roleCode === 'STUDENT'">
                <el-input v-model="form.studentNo">
                  <i slot="prefix" class="el-icon-tickets"></i>
                </el-input>
              </el-form-item>
              <el-form-item label="工号" prop="staffNo" v-if="form.roleCode === 'TEACHER' || form.roleCode === 'DOCTOR' || form.roleCode === 'ADMIN'">
                <el-input v-model="form.staffNo">
                  <i slot="prefix" class="el-icon-id-card"></i>
                </el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="loading" @click="onSubmit">
                  <i class="el-icon-user-plus"></i> 注册
                </el-button>
                <el-button type="text" @click="$router.push('/login')">
                  <i class="el-icon-key"></i> 已有账号？去登录
                </el-button>
              </el-form-item>
            </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import authApi from '@/api/auth';
import store from '@/store';

export default {
  name: 'Register',
  data() {
    return {
      form: {
        username: '',
        password: '',
        realName: '',
        roleCode: '',
        phone: '',
        studentNo: '',
        staffNo: ''
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
        realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        roleCode: [{ required: true, message: '请选择角色', trigger: 'change' }],
        studentNo: [
          { required: true, message: '请输入学号', trigger: 'blur' },
          { pattern: /^\d{8,12}$/, message: '学号必须是 8-12 位数字', trigger: 'blur' }
        ],
        staffNo: [
          { required: true, message: '请输入工号', trigger: 'blur' },
          { pattern: /^[a-zA-Z0-9]{4,12}$/, message: '工号必须是 4-12 位数字或字母', trigger: 'blur' }
        ]
      },
      loading: false
    };
  },
  methods: {
    async onSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) return;
        this.loading = true;
        try {
          const { data } = await authApi.register(this.form);
          this.$message.success('注册成功');
          this.$router.push('/login');
        } catch (err) {
          const msg = err.response?.data?.message || '注册失败';
          this.$message.error(msg);
        } finally {
          this.loading = false;
        }
      });
    }
  }
};
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #3a7bd5, #3a6073);
  background-size: 400% 400%;
  animation: gradientShift 15s ease infinite;
}

.register-container {
  display: flex;
  width: 1000px;
  height: 600px;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.register-left {
  width: 50%;
  background: linear-gradient(135deg, #3a7bd5, #3a6073);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: #ffffff;
  position: relative;
  overflow: hidden;
}

.register-left::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 20% 80%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
  pointer-events: none;
}

.register-left::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
  pointer-events: none;
}

.register-right {
  width: 50%;
  background: #ffffff;
  display: flex;
  align-items: stretch;
  justify-content: stretch;
  padding: 0;
}

@keyframes gradientShift {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

.register-form-container {
  width: 100%;
  height: 100%;
  padding: 40px 50px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
  justify-content: flex-start;
  overflow-y: auto;
}

.welcome-section {
  margin-bottom: 24px;
  text-align: center;
}

.welcome-title {
  font-size: 32px;
  font-weight: 700;
  color: #3a7bd5;
  margin-bottom: 8px;
}

.welcome-subtitle {
  font-size: 18px;
  color: #64748b;
  font-weight: 500;
}

.logo-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 40px;
  padding-top: 20px;
}

.logo-icon-wrapper {
  width: 100px;
  height: 100px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
  padding: 16px;
  box-sizing: border-box;
}

.logo-icon {
  width: 100%;
  height: 100%;
  animation: pulse 2s ease-in-out infinite;
}

.feature-icon {
  width: 28px;
  height: 28px;
  margin-right: 16px;
  flex-shrink: 0;
}

@keyframes pulse {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
  }
}

.title {
  text-align: center;
  font-size: 28px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 1px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
}

.el-form-item {
  margin-bottom: 18px;
}

.el-input__inner {
  height: 48px;
  border-radius: 12px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
  font-size: 16px;
  padding: 0 20px;
}

.features {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 18px;
  font-weight: 600;
  color: #ffffff;
  padding: 20px 36px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  transition: all 0.3s ease;
  margin-bottom: 16px;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateX(8px);
}

.el-input__inner:focus {
  border-color: #3a7bd5;
  box-shadow: 0 0 0 3px rgba(58, 123, 213, 0.1);
}

.el-button--primary {
  width: 100%;
  height: 52px;
  border-radius: 12px;
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(135deg, #3a7bd5, #3a6073);
  border: none;
  transition: all 0.3s ease;
}

.el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(58, 123, 213, 0.4);
}

.el-button--primary:active {
  transform: translateY(0);
}

.el-button--text {
  color: #3a7bd5;
  font-weight: 600;
}

.el-button--text:hover {
  color: #3a6073;
}

.el-select {
  width: 100%;
}

.el-select .el-input__inner {
  padding-left: 40px;
}
</style>
