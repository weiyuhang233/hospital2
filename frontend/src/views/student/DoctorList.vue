<template>
  <div class="page doctor-list-page">
    <el-row :gutter="16">
      <el-col :span="6">
        <el-card class="panel-card dept-panel" shadow="never">
          <div class="panel-header">
            <div class="panel-title">
              <svg class="header-icon" viewBox="0 0 1024 1024" width="20" height="20">
                <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
                <path d="M682.7 298.7v512H341.3v-512h341.4z m-85.4 85.3H426.7v85.3h170.6v-85.3z m0 170.7H426.7v85.3h170.6v-85.3z m0 170.6H426.7v85.4h170.6v-85.4z" fill="#409eff"/>
              </svg>
              科室列表
            </div>
          </div>
          <div class="dept-list">
            <div 
              v-for="dept in depts" 
              :key="dept.id"
              class="dept-item"
              :class="{ active: dept.id === deptId }"
              @click="onDeptClick(dept)"
            >
              <svg class="dept-icon" viewBox="0 0 1024 1024" width="20" height="20">
                <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="currentColor" opacity="0.3"/>
                <path d="M682.7 298.7v512H341.3v-512h341.4z m-85.4 85.3H426.7v85.3h170.6v-85.3z m0 170.7H426.7v85.3h170.6v-85.3z m0 170.6H426.7v85.4h170.6v-85.4z" fill="currentColor"/>
              </svg>
              <span>{{ dept.name }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="18">
        <el-card class="panel-card" shadow="never">
          <div class="panel-header header-row">
            <div class="panel-title">
              <svg class="header-icon" viewBox="0 0 1024 1024" width="20" height="20">
                <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
                <path d="M512 256c35.3 0 64 28.7 64 64v192h192c35.3 0 64 28.7 64 64s-28.7 64-64 64H576v192c0 35.3-28.7 64-64 64s-64-28.7-64-64V640H256c-35.3 0-64-28.7-64-64s28.7-64 64-64h192V320c0-35.3 28.7-64 64-64z" fill="#409eff"/>
              </svg>
              医生介绍
            </div>
            <div class="header-actions">
              <el-input
                v-model="keyword"
                placeholder="搜索医生/专长"
                clearable
                @keyup.enter.native="onQuery"
                @clear="onQuery"
                class="search-input"
                style="width: 320px"
              >
                <i slot="prefix" class="el-icon-search" />
              </el-input>
              <el-button type="primary" class="primary-btn" @click="onQuery">查询</el-button>
            </div>
          </div>

          <el-row :gutter="16">
            <el-col :span="8" v-for="d in doctors" :key="d.id" style="margin-bottom: 16px">
              <el-card class="doctor-card" shadow="never" @click.native="openDetail(d.id)">
                <img :src="d.avatarUrl || defaultAvatar" class="avatar" />
                <div class="info">
                  <div class="name-line">
                    <span class="name">{{ d.name }}</span>
                    <span class="title">{{ d.title }}</span>
                  </div>
                  <div class="dept">{{ getDeptName(d.deptId) }}</div>
                  <div class="intro">{{ (d.intro || '').slice(0, 40) }}{{ (d.intro || '').length > 40 ? '...' : '' }}</div>
                </div>
                <div class="go">
                  <i class="el-icon-arrow-right"></i>
                </div>
              </el-card>
            </el-col>
          </el-row>

          <div class="pagination">
            <el-pagination
              background
              layout="prev, pager, next"
              :page-size="pageSize"
              :current-page.sync="pageNo"
              :total="total"
              @current-change="loadDoctors"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import doctorApi from '@/api/doctor';
import deptApi from '@/api/dept';
const defaultAvatar = 'https://via.placeholder.com/80';

export default {
  name: 'DoctorList',
  data() {
    return {
      depts: [],
      deptId: null,
      keyword: '',
      doctors: [],
      pageNo: 1,
      pageSize: 9,
      total: 0,
      defaultAvatar
    };
  },
  created() {
    this.keyword = this.$route.query.keyword || '';
    this.loadDepts();
    this.loadDoctors();
  },
  methods: {
    async loadDepts() {
      try {
        const { data } = await deptApi.page({ pageNo: 1, pageSize: 1000 });
        this.depts = data.data.records || [];
      } catch (_) {}
    },
    async loadDoctors() {
      try {
        const params = {
          pageNo: this.pageNo,
          pageSize: this.pageSize,
          deptId: this.deptId,
          keyword: this.keyword,
          enabled: true
        };
        const { data } = await doctorApi.page(params);
        this.doctors = data.data.records || [];
        this.total = data.data.total || 0;
      } catch (_) {
        this.$message.error('加载医生列表失败');
      }
    },
    onDeptClick(node) {
      this.deptId = node.id;
      this.pageNo = 1;
      this.loadDoctors();
    },
    onQuery() {
      this.pageNo = 1;
      this.loadDoctors();
    },
    openDetail(id) {
      this.$router.push(`/student/doctor/${id}`);
    },
    getDeptName(id) {
      const dept = this.depts.find((d) => d.id === id);
      return dept ? dept.name : '';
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

.doctor-list-page {
  padding: 0;
}

.panel-card {
  border-radius: 18px;
  box-shadow: 0 10px 28px rgba(11, 58, 130, 0.1);
  transition: all 0.3s ease;
  background: #ffffff;
  border: 1px solid #dfe9ff;
}

.panel-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 14px 34px rgba(11, 58, 130, 0.16);
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f4f8ff 0%, #eaf2ff 100%);
  border-radius: 18px 18px 0 0;
}

.panel-title {
  font-size: 18px;
  font-weight: 700;
  color: #0b3a82;
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon {
  flex-shrink: 0;
}

.header-row {
  margin-bottom: 18px;
}

.header-actions {
  display: flex;
  gap: 16px;
  align-items: center;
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
  transform: translateY(-2px);
  box-shadow: 0 8px 18px rgba(47, 108, 255, 0.35);
}

.search-input :deep(.el-input__inner) {
  border-radius: 10px;
  transition: all 0.3s ease;
}

.search-input :deep(.el-input__inner:focus) {
  border-color: #2f6cff;
  box-shadow: 0 0 0 2px rgba(47, 108, 255, 0.16);
}

.dept-panel {
  background: linear-gradient(135deg, #ffffff 0%, #f4f8ff 100%);
  border: 1px solid #dfe9ff;
  border-radius: 18px;
  box-shadow: 0 6px 18px rgba(11, 58, 130, 0.1);
  transition: all 0.3s ease;
}

.dept-panel:hover {
  border-color: #2f6cff;
  box-shadow: 0 12px 26px rgba(11, 58, 130, 0.16);
}

.dept-list {
  padding: 20px;
}

.dept-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  margin-bottom: 12px;
  border-radius: 14px;
  background: linear-gradient(135deg, #f4f8ff 0%, #eaf2ff 100%);
  border: 1px solid transparent;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 16px;
  font-weight: 600;
  color: #5a6b8f;
}

.dept-item:hover {
  background: linear-gradient(135deg, #e6f0ff 0%, #d9e7ff 100%);
  transform: translateX(4px);
}

.dept-item.active {
  background: linear-gradient(135deg, #2f6cff 0%, #0b3a82 100%);
  color: #ffffff;
  border-color: #2f6cff;
}

.dept-item i,
.dept-icon {
  font-size: 20px;
  transition: all 0.3s ease;
}

.dept-item:hover .dept-icon {
  transform: scale(1.1);
}

.dept-item.active .dept-icon {
  color: #ffffff;
}

.doctor-card {
  display: flex;
  align-items: center;
  cursor: pointer;
  border: 1px solid #dfe9ff;
  border-radius: 18px;
  transition: all 0.3s ease;
  padding: 20px;
  background: linear-gradient(135deg, #ffffff 0%, #f4f8ff 100%);
  position: relative;
}

.doctor-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 18px;
  border: 1px solid transparent;
  transition: all 0.3s ease;
}

.doctor-card:hover {
  border-color: #2f6cff;
  box-shadow: 0 14px 34px rgba(47, 108, 255, 0.18);
  transform: translateY(-4px);
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 22px;
  object-fit: cover;
  margin-right: 20px;
  border: 3px solid #e6f0ff;
  box-shadow: 0 4px 12px rgba(11, 58, 130, 0.1);
  transition: all 0.3s ease;
}

.doctor-card:hover .avatar {
  border-color: #2f6cff;
}

.info {
  flex: 1;
  min-width: 0;
}

.name-line {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 10px;
}

.name {
  font-size: 18px;
  font-weight: 700;
  color: #0b3a82;
}

.title {
  font-size: 13px;
  color: #4a5b7a;
  background: linear-gradient(135deg, #e7f0ff 0%, #dbe7ff 100%);
  padding: 4px 12px;
  border-radius: 12px;
  font-weight: 600;
}

.dept {
  font-size: 14px;
  color: #0b3a82;
  margin-bottom: 10px;
  font-weight: 600;
}

.intro {
  font-size: 13px;
  color: #5f6b7a;
  line-height: 1.6;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.go {
  color: #0b3a82;
  margin-left: 16px;
  font-size: 20px;
  transition: all 0.3s ease;
}

.doctor-card:hover .go {
  transform: translateX(4px);
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>
