<template>
  <div class="page profile-page">
    <el-card class="panel-card" shadow="never">
      <div class="panel-header" slot="header">
        <div class="panel-title">个人信息</div>
      </div>

      <el-tabs v-model="activeTab" class="profile-tabs">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="info">
          <div class="filter-bar">
            <el-form
              :model="profileForm"
              :rules="profileRules"
              ref="profileFormRef"
              label-width="110px"
              class="profile-form"
            >
              <el-form-item label="头像">
                <el-upload
                  class="avatar-uploader"
                  action="#"
                  :show-file-list="false"
                  :http-request="uploadAvatar"
                  :before-upload="beforeAvatarUpload"
                >
                  <img v-if="profile.avatarUrl" :src="profile.avatarUrl" class="avatar" />
                  <i v-else class="el-icon-plus avatar-uploader-icon"></i>
                </el-upload>
              </el-form-item>

            <el-form-item label="用户名">
              <el-input v-model="profile.username" disabled />
            </el-form-item>

            <el-form-item label="角色">
              <el-tag v-for="role in profile.roles" :key="role" style="margin-right: 8px">
                {{ getRoleLabel(role) }}
              </el-tag>
            </el-form-item>

            <el-form-item label="姓名" prop="realName">
              <el-input v-model="profileForm.realName" placeholder="请输入姓名" />
            </el-form-item>

              <el-form-item label="性别">
                <el-select v-model="profileForm.gender" placeholder="请选择性别" style="width: 100%">
                  <el-option label="男" value="MALE" />
                  <el-option label="女" value="FEMALE" />
                  <el-option label="其他" value="OTHER" />
                </el-select>
              </el-form-item>

              <el-form-item label="生日">
                <el-date-picker
                  v-model="profileForm.birthday"
                  type="date"
                  placeholder="请选择日期"
                  value-format="yyyy-MM-dd"
                  style="width: 100%"
                />
              </el-form-item>

              <el-form-item label="简介">
                <el-input type="textarea" :rows="3" v-model="profileForm.bio" placeholder="请输入简介" />
              </el-form-item>

            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>

            <el-form-item v-if="hasStudentRole" label="学号" prop="studentNo">
              <el-input v-model="profileForm.studentNo" placeholder="请输入学号" />
            </el-form-item>

            <el-form-item v-if="hasDoctorOrAdminRole" label="工号" prop="staffNo">
              <el-input v-model="profileForm.staffNo" placeholder="请输入工号" />
            </el-form-item>

            <!-- 医生额外信息 -->
            <template v-if="hasDoctorRole && doctorInfo">
              <el-divider>医生信息</el-divider>
              <el-form-item label="科室">
                <el-input :value="doctorInfo.deptName || `科室ID: ${doctorInfo.deptId}`" disabled />
              </el-form-item>
              <el-form-item label="职称">
                <el-input :value="doctorInfo.title || '-'" disabled />
              </el-form-item>
              <el-form-item label="简介">
                <el-input :value="doctorInfo.intro || '-'" type="textarea" :rows="3" disabled />
              </el-form-item>
            </template>

              <el-form-item class="actions-row">
                <el-button type="primary" class="primary-btn" :loading="profileSaving" @click="saveProfile">保存</el-button>
              <el-button @click="resetProfile">重置</el-button>
            </el-form-item>
          </el-form>
          </div>
        </el-tab-pane>

        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <div class="filter-bar">
            <el-form
              :model="passwordForm"
              :rules="passwordRules"
              ref="passwordFormRef"
              label-width="110px"
              class="profile-form"
            >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" show-password />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
            </el-form-item>
              <el-form-item class="actions-row">
                <el-button type="primary" class="primary-btn" :loading="passwordSaving" @click="savePassword">修改密码</el-button>
              <el-button @click="resetPassword">重置</el-button>
            </el-form-item>
          </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import authApi from '@/api/auth';
import doctorApi from '@/api/doctor';
import deptApi from '@/api/dept';
import fileApi from '@/api/file';
import store from '@/store';

export default {
  name: 'Profile',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.passwordForm.newPassword) {
        callback(new Error('两次输入的密码不一致'));
      } else {
        callback();
      }
    };
    return {
      activeTab: 'info',
      profile: {},
      doctorInfo: null,
      profileForm: {
        realName: '',
        phone: '',
        studentNo: '',
        staffNo: '',
        gender: '',
        birthday: '',
        bio: ''
      },
      profileRules: {
        realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
        studentNo: [{ pattern: /^\d{8,12}$/, message: '学号必须是8-12位数字', trigger: 'blur' }],
        staffNo: [{ pattern: /^[a-zA-Z0-9]{4,12}$/, message: '工号必须是4-12位数字或字母', trigger: 'blur' }]
      },
      profileSaving: false,
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, message: '密码至少6位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认新密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      },
      passwordSaving: false
    };
  },
  computed: {
    hasStudentRole() {
      return this.profile.roles && this.profile.roles.includes('STUDENT');
    },
    hasDoctorRole() {
      return this.profile.roles && this.profile.roles.includes('DOCTOR');
    },
    hasDoctorOrAdminRole() {
      return this.profile.roles && (this.profile.roles.includes('DOCTOR') || this.profile.roles.includes('ADMIN'));
    }
  },
  created() {
    this.loadProfile();
  },
  methods: {
    async loadProfile() {
      try {
        const { data } = await authApi.me();
        this.profile = data.data || {};
        this.profileForm = {
          realName: this.profile.realName || '',
          phone: this.profile.phone || '',
          studentNo: this.profile.studentNo || '',
          staffNo: this.profile.staffNo || '',
          gender: this.profile.gender || '',
          birthday: this.profile.birthday || '',
          bio: this.profile.bio || ''
        };
        store.commit('auth/SET_PROFILE', this.profile);
        if (this.hasDoctorRole) {
          this.loadDoctorInfo();
        }
      } catch (err) {
        this.$message.error('加载个人信息失败');
      }
    },
    async loadDoctorInfo() {
      try {
        const { data } = await doctorApi.getCurrent();
        this.doctorInfo = data.data;
        if (this.doctorInfo && this.doctorInfo.deptId) {
          try {
            const deptRes = await deptApi.page({ pageNo: 1, pageSize: 1000 });
            const dept = deptRes.data.data?.records?.find(d => d.id === this.doctorInfo.deptId);
            if (dept) {
              this.doctorInfo.deptName = dept.name;
            }
          } catch (_) {
            // ignore
          }
        }
      } catch (err) {
        // ignore
      }
    },
    getRoleLabel(role) {
      const map = {
        ADMIN: '管理员',
        DOCTOR: '医生',
        STUDENT: '学生'
      };
      return map[role] || role;
    },
    async saveProfile() {
      this.$refs.profileFormRef.validate(async (valid) => {
        if (!valid) return;
        this.profileSaving = true;
        try {
          await authApi.updateProfile(this.profileForm);
          this.$message.success('保存成功');
          await this.loadProfile();
        } catch (err) {
          const msg = err.response?.data?.message || '保存失败';
          this.$message.error(msg);
        } finally {
          this.profileSaving = false;
        }
      });
    },
    resetProfile() {
      this.profileForm = {
        realName: this.profile.realName || '',
        phone: this.profile.phone || '',
        studentNo: this.profile.studentNo || '',
        staffNo: this.profile.staffNo || '',
        gender: this.profile.gender || '',
        birthday: this.profile.birthday || '',
        bio: this.profile.bio || ''
      };
    },
    async savePassword() {
      this.$refs.passwordFormRef.validate(async (valid) => {
        if (!valid) return;
        this.passwordSaving = true;
        try {
          await authApi.changePassword({
            oldPassword: this.passwordForm.oldPassword,
            newPassword: this.passwordForm.newPassword
          });
          this.$message.success('密码修改成功，请重新登录');
          this.resetPassword();
          setTimeout(() => {
            store.dispatch('auth/logout');
            this.$router.replace('/login');
          }, 1500);
        } catch (err) {
          const msg = err.response?.data?.message || '密码修改失败';
          this.$message.error(msg);
        } finally {
          this.passwordSaving = false;
        }
      });
    },
    resetPassword() {
      this.passwordForm = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      };
      if (this.$refs.passwordFormRef) {
        this.$refs.passwordFormRef.clearValidate();
      }
    },
    async uploadAvatar(options) {
      console.log('uploadAvatar called', options, options?.file);
      try {
        await fileApi.uploadAvatar(options.file);
        this.$message.success('头像上传成功');
        await this.loadProfile();
      } catch (err) {
        console.error('uploadAvatar error', err);
        this.$message.error('头像上传失败');
      }
    },
    beforeAvatarUpload(file) {
      const isImage = file.type.startsWith('image/');
      const isLt2M = file.size / 1024 / 1024 < 2;

      if (!isImage) {
        this.$message.error('上传头像只能是图片格式!');
      }
      if (!isLt2M) {
        this.$message.error('上传头像图片大小不能超过 2MB!');
      }
      return isImage && isLt2M;
    }
  }
};
</script>

<style scoped>
.page { padding: 0; }
.profile-page { padding: 0; }
.panel-card { border: 1px solid #eef0f3; border-radius: 8px; }
.panel-header { display: flex; align-items: center; justify-content: space-between; }
.panel-title { font-size: 16px; font-weight: 600; color: #1f2d3d; }
.filter-bar { background: #f7f9fc; border: 1px solid #eef0f3; border-radius: 8px; padding: 12px; }
.profile-form { max-width: 720px; }
.primary-btn { background: #0b3a82; border-color: #0b3a82; }
.primary-btn:hover, .primary-btn:focus { background: #0a3476; border-color: #0a3476; }
.profile-tabs :deep(.el-tabs__item.is-active) { color: #0b3a82; }
.profile-tabs :deep(.el-tabs__active-bar) { background-color: #0b3a82; }
.actions-row { margin-top: 8px; }
.profile-form :deep(.el-form-item) { margin-bottom: 14px; }
.profile-form :deep(.el-form-item__label) { color: #1f2d3d; font-weight: 600; }
.profile-form :deep(.el-input__inner), .profile-form :deep(.el-textarea__inner) { border-radius: 6px; }

/* Avatar Uploader Styles */
.avatar-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}
.avatar-uploader :deep(.el-upload:hover) {
  border-color: #409EFF;
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 120px;
  height: 120px;
  line-height: 120px;
  text-align: center;
}
.avatar {
  width: 120px;
  height: 120px;
  display: block;
}
</style>
