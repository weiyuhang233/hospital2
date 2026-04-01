<template>
  <div class="doctor-profile-page">
    <el-card class="profile-card">
      <h2 class="title">完善医生资料</h2>
      <el-alert
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 20px"
      >
        请完善您的医生信息，以便正常使用系统功能
      </el-alert>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="所属科室" prop="deptId">
          <el-select v-model="form.deptId" placeholder="请选择科室" style="width: 100%">
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="职称">
          <el-input v-model="form.title" placeholder="如：主任医师、副主任医师等" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input
            v-model="form.intro"
            type="textarea"
            :rows="4"
            placeholder="请输入医生简介"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="onSubmit">提交</el-button>
          <el-button @click="skip">稍后完善</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import doctorApi from '@/api/doctor';
import deptApi from '@/api/dept';
import store from '@/store';

export default {
  name: 'DoctorProfile',
  data() {
    return {
      form: {
        deptId: null,
        name: '',
        title: '',
        intro: ''
      },
      rules: {
        deptId: [{ required: true, message: '请选择科室', trigger: 'change' }],
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
      },
      deptList: [],
      loading: false
    };
  },
  mounted() {
    this.loadDepts();
    // 如果用户已登录，使用用户信息填充姓名
    const profile = store.getters['auth/profile'];
    if (profile && profile.realName) {
      this.form.name = profile.realName;
    }
  },
  methods: {
    async loadDepts() {
      try {
        const { data } = await deptApi.page({ pageNo: 1, pageSize: 1000, enabled: true });
        if (data.success && data.data && data.data.records) {
          this.deptList = data.data.records;
        }
      } catch (err) {
        this.$message.error('加载科室列表失败');
      }
    },
    onSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) return;
        this.loading = true;
        try {
          const profile = store.getters['auth/profile'];
          if (!profile || !profile.id) {
            this.$message.error('请先登录');
            this.$router.push('/login');
            return;
          }
          const data = {
            userId: profile.id,
            deptId: this.form.deptId,
            name: this.form.name,
            title: this.form.title || '',
            intro: this.form.intro || '',
            enabled: true
          };
          await doctorApi.create(data);
          this.$message.success('医生资料完善成功');
          // 跳转到医生工作台
          this.$router.replace('/doctor/dashboard');
        } catch (err) {
          const msg = err.response?.data?.message || '提交失败';
          this.$message.error(msg);
        } finally {
          this.loading = false;
        }
      });
    },
    skip() {
      this.$confirm('确定要稍后完善吗？您可能无法使用部分功能', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$router.replace('/doctor/dashboard');
      }).catch(() => {});
    }
  }
};
</script>

<style scoped>
.doctor-profile-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #3a7bd5, #3a6073);
  padding: 20px;
}
.profile-card {
  width: 600px;
  max-width: 100%;
}
.title {
  text-align: center;
  margin-bottom: 16px;
}
</style>
