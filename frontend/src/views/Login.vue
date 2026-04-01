<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-left">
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
      <div class="login-right">
        <div class="login-form-container">
          <div class="welcome-section">
            <h2 class="welcome-title">欢迎登录</h2>
            <p class="welcome-subtitle">校园医院预约系统</p>
          </div>
          <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="form.username" autocomplete="username">
                  <i slot="prefix" class="el-icon-user"></i>
                </el-input>
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="form.password" type="password" autocomplete="current-password">
                  <i slot="prefix" class="el-icon-lock"></i>
                </el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="loading" @click="onSubmit">
                  <i class="el-icon-key"></i> 登录
                </el-button>
                <el-button type="text" @click="$router.push('/register')">
                  <i class="el-icon-user-plus"></i> 去注册
                </el-button>
              </el-form-item>
            </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions, mapGetters } from 'vuex';

export default {
  name: 'Login',
  data() {
    return {
      form: {
        username: '',
        password: ''
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    };
  },
  computed: {
    ...mapGetters('auth', ['profile']),
    loading() {
        return this.$store.state.auth.loading;
    }
  },
  methods: {
    ...mapActions('auth', ['login']),
    onSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) return;
        try {
          await this.login(this.form);
          const redirect = this.$route.query.redirect || '/';
          this.$router.replace(redirect);
          this.$message.success('登录成功');
        } catch (err) {
          const msg = err.response?.data?.message || '登录失败';
          this.$message.error(msg);
        }
      });
    }
  }
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #3a7bd5, #3a6073);
  background-size: 400% 400%;
  animation: gradientShift 15s ease infinite;
}

.login-container {
  display: flex;
  width: 1000px;
  height: 600px;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-left {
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

.login-left::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 20% 80%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
  pointer-events: none;
}

.login-left::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 80% 20%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
  pointer-events: none;
}

.login-right {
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

.login-form-container {
  width: 100%;
  height: 100%;
  padding: 60px 60px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
  justify-content: center;
}

.welcome-section {
  margin-bottom: 40px;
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
  margin-bottom: 60px;
  padding-top: 20px;
}

.logo-icon-wrapper {
  width: 120px;
  height: 120px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
  padding: 20px;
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
  font-size: 36px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: 2px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
}

.el-form-item {
  margin-bottom: 24px;
}

.el-input__inner {
  height: 56px;
  border-radius: 16px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s ease;
  font-size: 18px;
  padding: 0 24px;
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
  font-size: 20px;
  font-weight: 600;
  color: #ffffff;
  padding: 24px 48px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  transition: all 0.3s ease;
  margin-bottom: 20px;
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateX(8px);
}

.feature-item i {
  font-size: 24px;
  color: #4ecdc4;
}

.el-input__inner:focus {
  border-color: #3a7bd5;
  box-shadow: 0 0 0 3px rgba(58, 123, 213, 0.1);
}

.el-button--primary {
  width: 100%;
  height: 64px;
  border-radius: 16px;
  font-size: 20px;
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
</style>
