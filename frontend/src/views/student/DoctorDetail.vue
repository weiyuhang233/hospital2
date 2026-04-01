<template>
  <div class="page doctor-detail-page">
    <el-card class="panel-card" shadow="never">
      <div class="panel-header" slot="header">
        <div class="panel-title">医生详情</div>
        <el-button class="back-btn" size="mini" @click="$router.back()">返回</el-button>
      </div>
      <div class="doctor-profile">
        <div class="avatar-wrap">
          <img :src="detail.avatarUrl || defaultAvatar" class="avatar" />
        </div>
        <div class="meta">
          <div class="name-line">
            <span class="name">{{ detail.realName }}</span>
            <span class="title">{{ detail.title || '-' }}</span>
          </div>
          <div class="sub">科室：{{ detail.deptName || '-' }}</div>
          <div class="intro">简介：{{ detail.intro || '-' }}</div>
        </div>
      </div>
    </el-card>

    <el-card class="panel-card" shadow="never" style="margin-top: 16px">
      <div class="panel-header" slot="header">
        <div class="panel-title">未来排班</div>
      </div>
      <el-table :data="detail.schedules" border stripe class="data-table" style="width: 100%">
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column prop="period" label="时段" width="120">
          <template #default="{ row }">
            <span v-if="row.period === 'MORNING'">上午</span>
            <span v-else-if="row.period === 'AFTERNOON'">下午</span>
            <span v-else-if="row.period === 'EVENING'">晚上</span>
            <span v-else>{{ row.period }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="remain" label="剩余号源" width="120">
          <template #default="{ row }">
            <span :style="{ color: row.remain === 0 ? '#F56C6C' : '#67C23A', fontWeight: 600 }">
              {{ row.remain }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              class="primary-btn"
              :disabled="scope.row.remain === 0"
              @click="openReserveDialog(scope.row)"
            >预约</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog title="确认预约" :visible.sync="reserveDialog.visible" width="620px">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="姓名">{{ $store.getters['auth/profile']?.realName || $store.getters['auth/profile']?.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ $store.getters['auth/profile']?.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="学号">{{ $store.getters['auth/profile']?.studentNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="就诊日期">{{ reserveDialog.schedule?.date || '-' }}</el-descriptions-item>
        <el-descriptions-item label="时段">
          <span v-if="reserveDialog.schedule?.period === 'MORNING'">上午</span>
          <span v-else-if="reserveDialog.schedule?.period === 'AFTERNOON'">下午</span>
          <span v-else-if="reserveDialog.schedule?.period === 'EVENING'">晚上</span>
          <span v-else>{{ reserveDialog.schedule?.period || '-' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="剩余号源">{{ reserveDialog.schedule?.remain ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="医生">{{ detail.realName || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div style="margin-top: 12px;">
        <el-form :model="reserveDialog.form" label-width="90px">
          <el-form-item label="症状描述">
            <el-input
              type="textarea"
              :rows="3"
              maxlength="200"
              show-word-limit
              v-model="reserveDialog.form.remark"
              placeholder="可选：简要描述症状或需求（最多200字）"
            />
          </el-form-item>
        </el-form>
      </div>

      <span slot="footer">
        <el-button @click="reserveDialog.visible = false">取消</el-button>
        <el-button type="primary" class="primary-btn" :loading="reserveDialog.submitting" @click="submitReserve">确认预约</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
import doctorApi from '@/api/doctor';
import appointmentApi from '@/api/appointment';
const defaultAvatar = 'https://via.placeholder.com/150';

export default {
  name: 'DoctorDetail',
  props: ['id'],
  data() {
    return {
      detail: {},
      defaultAvatar,
      reserveDialog: {
        visible: false,
        submitting: false,
        schedule: null,
        form: {
          scheduleId: null,
          remark: ''
        }
      }
    };
  },
  created() {
    this.loadDetail();
  },
  methods: {
    async loadDetail() {
      try {
        const { data } = await doctorApi.detail(this.id);
        this.detail = data.data || {};
      } catch (_) {
        this.$message.error('加载详情失败');
      }
    },
    openReserveDialog(row) {
      this.reserveDialog.form = {
        scheduleId: row.id,
        remark: ''
      };
      this.reserveDialog.schedule = { ...row };
      this.reserveDialog.visible = true;
    },
    async submitReserve() {
      this.reserveDialog.submitting = true;
      try {
        await appointmentApi.create({
          scheduleId: this.reserveDialog.form.scheduleId,
          remark: this.reserveDialog.form.remark
        });
        this.$message.success('预约成功');
        this.reserveDialog.visible = false;
        this.loadDetail();
      } catch (err) {
        const msg = err.response?.data?.message || '预约失败';
        this.$message.error(msg);
      } finally {
        this.reserveDialog.submitting = false;
      }
    }
  }
};
</script>

<style scoped>
.page {
  padding: 24px;
  background: linear-gradient(135deg, #f7faff 0%, #edf3ff 100%);
  min-height: 100vh;
}
.doctor-detail-page {
  padding: 0;
}
.panel-card {
  border-radius: 18px;
  box-shadow: 0 10px 28px rgba(11, 58, 130, 0.1);
  transition: all 0.3s ease;
  border: 1px solid #dfe9ff;
  background: #ffffff;
}
.panel-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 14px 34px rgba(11, 58, 130, 0.16);
}
.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f4f8ff 0%, #eaf2ff 100%);
  border-radius: 18px 18px 0 0;
}
.panel-title {
  font-size: 18px;
  font-weight: 700;
  color: #0b3a82;
}
.back-btn {
  color: #0b3a82;
  border-radius: 10px;
  font-weight: 600;
  transition: all 0.3s ease;
  border: 1px solid #dbe7ff;
  background: #f5f9ff;
}
.back-btn:hover {
  transform: translateY(-2px);
  border-color: #2f6cff;
}
.doctor-profile {
  display: flex;
  gap: 24px;
  padding: 26px 24px;
}
.avatar-wrap {
  width: 200px;
  display: flex;
  justify-content: center;
  align-items: center;
}
.avatar {
  width: 160px;
  height: 160px;
  border-radius: 28px;
  object-fit: cover;
  border: 4px solid #e6f0ff;
  box-shadow: 0 10px 24px rgba(11, 58, 130, 0.16);
}
.meta {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.name-line {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 18px;
}
.name {
  font-size: 26px;
  font-weight: 700;
  color: #0b3a82;
}
.title {
  font-size: 14px;
  color: #4a5b7a;
  background: #eaf2ff;
  padding: 6px 14px;
  border-radius: 20px;
  font-weight: 600;
}
.sub {
  font-size: 15px;
  color: #5f6b7a;
  margin-bottom: 18px;
  font-weight: 600;
}
.intro {
  font-size: 14px;
  color: #5f6b7a;
  line-height: 1.8;
  background: #f5f9ff;
  padding: 18px;
  border-radius: 14px;
}
.data-table :deep(th) {
  background: linear-gradient(135deg, #f3f7ff 0%, #eaf2ff 100%);
  color: #0b3a82;
  font-weight: 700;
  border-bottom: 2px solid #dfe9ff;
}
.data-table :deep(tr) {
  transition: all 0.3s ease;
}
.data-table :deep(tr:hover) {
  background-color: rgba(47, 108, 255, 0.06);
}
.primary-btn {
  background: linear-gradient(135deg, #2f6cff 0%, #0b3a82 100%);
  border-color: #2f6cff;
  border-radius: 10px;
  font-weight: 600;
  transition: all 0.3s ease;
}
.primary-btn:hover,
.primary-btn:focus {
  box-shadow: 0 8px 18px rgba(47, 108, 255, 0.35);
  transform: translateY(-2px);
}
.el-button {
  border-radius: 10px;
  font-weight: 600;
  transition: all 0.3s ease;
}
.el-button:hover {
  transform: translateY(-2px);
}
.el-dialog {
  border-radius: 16px;
  overflow: hidden;
}
.el-dialog__header {
  background: linear-gradient(135deg, #2f6cff 0%, #0b3a82 100%);
  color: #fff;
  border-radius: 16px 16px 0 0;
  padding: 20px 24px;
}
.el-dialog__title {
  font-weight: 700;
  color: #fff;
}
.el-dialog__body {
  padding: 24px;
}
</style>
