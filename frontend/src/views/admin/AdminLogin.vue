<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2 class="title">后台管理系统</h2>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" autocomplete="current-password" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="onSubmit">登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { mapActions, mapGetters } from 'vuex';

export default {
  name: 'AdminLogin',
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
    ...mapActions('auth', ['login', 'logout']),
    onSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) return;
        try {
          await this.login(this.form);
          if (!this.profile?.roles?.includes('ADMIN')) {
            this.$message.error('非管理员账号，禁止登录');
            await this.logout();
            return;
          }
          const redirect = this.$route.query.redirect || '/admin/dashboard';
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
  background: linear-gradient(135deg, #2c3e50, #4ca1af);
}
.login-card {
  width: 360px;
}
.title {
  text-align: center;
  margin-bottom: 16px;
}
</style>
