<template>
  <div class="home">
    <!-- 仅师生端（学生）首页做任务导向改造；医生/管理员保留原看板 -->
    <template v-if="isStudent">
      <div class="student-hero">
        <div class="hero-content">
          <div class="hero-badge">🏥 校园医院预约系统</div>
          <h1>您好，{{ profile?.realName || profile?.username || '同学' }} 👋</h1>
          <p class="hero-desc">提供便捷的在线预约服务，为您和家人的健康保驾护航</p>
          <div class="hero-search-box">
            <el-input
              v-model="studentSearch"
              placeholder="搜索科室、医生或疾病名称..."
              prefix-icon="el-icon-search"
              clearable
              class="hero-search"
              @keyup.enter.native="onStudentSearch"
            />
            <el-button type="primary" class="search-btn" @click="onStudentSearch">
              <i class="el-icon-search"></i> 搜索
            </el-button>
          </div>
        </div>
      </div>

      <div class="quick-services">
        <div class="section-title">快捷服务</div>
        <el-row :gutter="16" class="service-row">
          <el-col :span="6">
            <div class="service-card" @click="$router.push('/student/dashboard')">
              <div class="service-icon service-icon-blue">
                <i class="el-icon-date"></i>
              </div>
              <div class="service-title">预约挂号</div>
              <div class="service-desc">在线选择科室与专家，省时省力</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="service-card" @click="$router.push('/student/dashboard')">
              <div class="service-icon service-icon-indigo">
                <i class="el-icon-document"></i>
              </div>
              <div class="service-title">我的挂号</div>
              <div class="service-desc">查看预约记录，管理就诊计划</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="service-card" @click="$router.push('/student/records')">
              <div class="service-icon service-icon-green">
                <i class="el-icon-reading"></i>
              </div>
              <div class="service-title">我的病历</div>
              <div class="service-desc">电子病历云端存储，随时查阅</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="service-card" @click="$router.push('/student/doctor-list')">
              <div class="service-icon service-icon-orange">
                <i class="el-icon-user"></i>
              </div>
              <div class="service-title">医生介绍</div>
              <div class="service-desc">查看医生专长，选择合适专家</div>
            </div>
          </el-col>
        </el-row>
      </div>

      <div class="content-area">
        <div class="main-content">
          <el-card class="card student-card" shadow="never">
            <div class="card-header-with-action">
              <div class="card-header">
                <h3>最近预约</h3>
              </div>
              <el-button type="text" @click="$router.push('/student/dashboard')">查看全部</el-button>
            </div>
            <div v-if="recentAppointments.length" class="appointment-list">
              <div v-for="item in recentAppointments" :key="item.id" class="appointment-card">
                <div class="appointment-header">
                  <div class="appointment-left">
                    <div class="appointment-id">REG{{ String(item.id).padStart(4, '0') }}</div>
                    <el-tag :type="getStatusType(item.status)" size="small" effect="light">{{ getStatusText(item.status) }}</el-tag>
                  </div>
                  <div class="appointment-date" v-if="item.appointmentDate || item.scheduleDate">
                    <i class="el-icon-date"></i>
                    <span>{{ formatAppointmentDate(item.appointmentDate || item.scheduleDate) }}</span>
                  </div>
                </div>
                <div class="appointment-body">
                  <div class="appointment-main">
                    <div class="appointment-row">
                      <div class="info-item">
                        <i class="el-icon-office-building"></i>
                        <span class="label">科室</span>
                        <span class="value">{{ getDeptName(item.deptId) }}</span>
                      </div>
                      <div class="info-item">
                        <i class="el-icon-user"></i>
                        <span class="label">医生</span>
                        <span class="value">{{ getDoctorName(item.doctorId) }}</span>
                      </div>
                    </div>
                    <div class="appointment-row">
                      <div class="info-item">
                        <i class="el-icon-time"></i>
                        <span class="label">就诊时间</span>
                        <span class="value">
                          <span v-if="item.signTime">{{ formatDateTime(item.signTime) }}</span>
                          <span v-else-if="item.appointmentDate || item.scheduleDate">{{ formatDate(item.appointmentDate || item.scheduleDate) }} {{ periodLabel(item.period) }}</span>
                          <span v-else class="placeholder">暂无排班信息</span>
                        </span>
                      </div>
                      <div class="info-item">
                        <i class="el-icon-s-order"></i>
                        <span class="label">排队号</span>
                        <span class="value">
                          <span v-if="item.queueNum" class="queue-num">{{ String(item.queueNum).padStart(3, '0') }}</span>
                          <span v-else-if="item.status === 'SIGNED_IN'" class="placeholder">生成中...</span>
                          <span v-else class="placeholder">待签到</span>
                        </span>
                      </div>
                    </div>
                  </div>
                  <div class="appointment-footer">
                    <div class="fee-item">
                      <span class="fee-label">挂号费</span>
                      <span class="fee-value">¥{{ item.registrationFee || 5.00 }}</span>
                    </div>
                    <div class="action-buttons">
                      <el-button size="small" type="primary" plain @click="viewAppointment(item)">详情</el-button>
                      <el-button v-if="item.status === 'PENDING'" size="small" type="danger" plain @click="cancelAppointment(item)">取消</el-button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="empty-block">
              <div class="empty-text">暂无预约记录</div>
              <el-button type="primary" class="primary-btn" @click="$router.push('/student/dashboard')">去预约</el-button>
            </div>
          </el-card>
        </div>

        <div class="sidebar">
          <el-card class="card student-card" shadow="never">
            <div class="card-header">
              <h3>今日值班医生</h3>
              <el-tag size="mini" type="success">{{ todayStr }}</el-tag>
            </div>
            <div class="duty-body">
              <div v-if="dutyDoctors.length" class="duty-list">
                <div v-for="d in dutyDoctors" :key="d.id" class="duty-item">
                  <div class="duty-main">
                    <div class="duty-name">{{ getDoctorName(d.doctorId) }}</div>
                    <div class="duty-sub">
                      <span>{{ getDeptName(d.deptId) }}</span>
                      <span class="sep">|</span>
                      <span>{{ periodLabel(d.period) }}</span>
                    </div>
                  </div>
                  <div class="duty-right">
                    <div class="slots-badge">余号 {{ d.remainingSlots }}</div>
                    <el-button size="mini" type="primary" class="primary-btn" @click="goReserve(d)">预约</el-button>
                  </div>
                </div>
              </div>
              <div v-else class="empty-block">
                <div class="empty-text">今日暂无开放排班</div>
                <el-button type="primary" class="primary-btn" @click="$router.push('/student/dashboard')">去预约中心</el-button>
              </div>
            </div>
          </el-card>

          <el-card class="card student-card" shadow="never">
            <div class="card-header">
              <h3>健康资讯</h3>
              <el-button type="text" @click="viewAllNews">更多</el-button>
            </div>
            <ul class="news-list">
              <li v-for="(item, idx) in infoList" :key="idx" class="news-item">
                <span class="news-dot"></span>
                <div class="news-content">
                  <div class="news-title">{{ item.title }}</div>
                  <div class="news-date">{{ item.date }}</div>
                </div>
              </li>
            </ul>
          </el-card>
        </div>
      </div>

      <div class="bottom-row student-bottom">
        <el-card class="card student-card info-card" shadow="never">
          <div class="card-header">
            <h3>公告 / 就诊提示</h3>
          </div>
          <ul class="info-list">
            <li v-for="(item, idx) in infoList" :key="idx">
              <span class="dot"></span>
              <div class="info-text">
                <div class="info-title">{{ item.title }}</div>
                <div class="info-desc">{{ item.desc }}</div>
              </div>
            </li>
          </ul>
        </el-card>

        <el-card class="card student-card carousel-card" shadow="never">
          <div class="card-header">
            <h3>医院资讯</h3>
          </div>
          <el-carousel height="180px" indicator-position="outside">
            <el-carousel-item v-for="(banner, index) in banners" :key="index">
              <div class="banner" :style="{ backgroundImage: `url(${banner.img})` }">
                <div class="banner-mask">
                  <div class="banner-title">{{ banner.title }}</div>
                  <div class="banner-desc">{{ banner.desc }}</div>
                </div>
              </div>
            </el-carousel-item>
          </el-carousel>
        </el-card>
      </div>
    </template>

    <!-- 其他角色：保留原首页看板不动 -->
    <template v-else>
      <div class="top-row">
        <el-card class="card stats-card">
          <div class="card-header">
            <h3>今日概览</h3>
            <span class="tag" v-if="roleLabel">{{ roleLabel }}</span>
          </div>
          <div class="stats">
            <div class="stat">
              <div class="stat-icon primary"><i class="el-icon-date"></i></div>
              <div>
                <div class="label">今日预约</div>
                <div class="value">{{ stats.todayAppointments }}</div>
              </div>
            </div>
            <div class="stat">
              <div class="stat-icon warning"><i class="el-icon-time"></i></div>
              <div>
                <div class="label">待就诊</div>
                <div class="value warning">{{ stats.pending }}</div>
              </div>
            </div>
            <div class="stat">
              <div class="stat-icon success"><i class="el-icon-check"></i></div>
              <div>
                <div class="label">已完成</div>
                <div class="value success">{{ stats.completed }}</div>
              </div>
            </div>
            <div class="stat" v-if="isDoctor">
              <div class="stat-icon info"><i class="el-icon-s-help"></i></div>
              <div>
                <div class="label">剩余号源</div>
                <div class="value">{{ stats.remainingSlots }}</div>
              </div>
            </div>
          </div>
        </el-card>

        <div class="aside-stack">
          <el-card class="card quick-card">
            <div class="card-header">
              <h3>快捷入口</h3>
            </div>
            <div class="quick-grid">
              <el-button
                v-for="item in quickLinks"
                :key="item.path"
                type="primary"
                plain
                icon="el-icon-right"
                @click="$router.push(item.path)"
              >
                {{ item.label }}
              </el-button>
            </div>
          </el-card>

          <el-card class="card list-card compact-list">
            <div class="card-header">
              <h3>{{ listTitle }}</h3>
              <el-button type="text" @click="goList">查看全部</el-button>
            </div>
            <el-timeline v-if="items.length">
              <el-timeline-item
                v-for="item in items"
                :key="item.id"
                :timestamp="item.time"
                :type="item.type"
                placement="top"
              >
                <p class="item-title">{{ item.title }}</p>
                <p class="item-sub">{{ item.sub }}</p>
              </el-timeline-item>
            </el-timeline>
            <div v-else class="empty">暂无数据</div>
          </el-card>
        </div>
      </div>

      <div class="mid-row">
        <el-card class="card carousel-card">
          <div class="card-header">
            <h3>医院资讯 / 温馨提示</h3>
          </div>
          <el-carousel height="220px" indicator-position="outside">
            <el-carousel-item v-for="(banner, index) in banners" :key="index">
              <div class="banner" :style="{ backgroundImage: `url(${banner.img})` }">
                <div class="banner-mask">
                  <div class="banner-title">{{ banner.title }}</div>
                  <div class="banner-desc">{{ banner.desc }}</div>
                </div>
              </div>
            </el-carousel-item>
          </el-carousel>
        </el-card>
      </div>

      <div class="bottom-row">
        <el-card class="card chart-card">
          <div class="card-header">
            <h3>预约状态分布</h3>
          </div>
          <div v-if="statusDist.total > 0" class="bars">
            <div class="bar-row" v-for="item in statusDist.items" :key="item.label">
              <div class="bar-label">{{ item.label }}</div>
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: item.percent + '%', background: item.color }"></div>
              </div>
              <div class="bar-value">{{ item.count }}（{{ item.percent }}%）</div>
            </div>
          </div>
          <div v-else class="empty">暂无数据</div>
        </el-card>

        <el-card class="card info-card">
          <div class="card-header">
            <h3>公告 / 帮助</h3>
          </div>
          <ul class="info-list">
            <li v-for="(item, idx) in infoList" :key="idx">
              <span class="dot"></span>
              <div class="info-text">
                <div class="info-title">{{ item.title }}</div>
                <div class="info-desc">{{ item.desc }}</div>
              </div>
            </li>
          </ul>
        </el-card>
      </div>
    </template>
  </div>
</template>

<script>
import { mapGetters } from 'vuex';
import appointmentApi from '@/api/appointment';
import scheduleApi from '@/api/schedule';
import deptApi from '@/api/dept';
import doctorApi from '@/api/doctor';

export default {
  name: 'Home',
  data() {
    return {
      stats: {
        todayAppointments: 0,
        pending: 0,
        completed: 0,
        remainingSlots: 0
      },
      items: [],
      loading: false,
      statusDist: {
        total: 0,
        items: []
      },
      allDoctors: [],
      depts: [],
      todayStr: '',
      dutyDoctors: [],
      recentAppointments: [],
      studentSearch: '',
      banners: [
        {
          img: 'https://images.unsplash.com/photo-1584433144859-1fc3ab64a957?auto=format&fit=crop&w=1200&q=80',
          title: '就诊须知',
          desc: '请提前10分钟到院签到，携带校园卡和有效证件。'
        },
        {
          img: 'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=1200&q=80',
          title: '防疫提醒',
          desc: '进入诊区请佩戴口罩，保持安全距离。'
        },
        {
          img: 'https://images.unsplash.com/photo-1504439468489-c8920d796a29?auto=format&fit=crop&w=1200&q=80',
          title: '健康科普',
          desc: '关注作息与饮食，定期进行健康体检。'
        }
      ],
      infoList: [
        { title: '签到提示', desc: '请在就诊时间前到院签到，超时可能无法就诊。' },
        { title: '取消规则', desc: '就诊前请尽早取消预约，避免占用号源。' },
        { title: '病历查看', desc: '就诊完成后可在「预约中心」查看电子病历与处方。' }
      ]
    };
  },
  computed: {
    ...mapGetters('auth', ['profile']),
    roles() {
      return this.profile?.roles || [];
    },
    isAdmin() {
      return this.roles.includes('ADMIN');
    },
    isDoctor() {
      return this.roles.includes('DOCTOR');
    },
    isStudent() {
      return this.roles.includes('STUDENT') || this.roles.includes('TEACHER');
    },
    roleLabel() {
      if (this.isAdmin) return '管理员';
      if (this.isDoctor) return '医生';
      if (this.roles.includes('TEACHER')) return '教师';
      if (this.roles.includes('STUDENT')) return '学生';
      return '';
    },
    quickLinks() {
      if (this.isAdmin) {
        return [
          { label: '预约列表', path: '/admin/dashboard' },
          { label: '科室管理', path: '/admin/dashboard' },
          { label: '医生管理', path: '/admin/dashboard' },
          { label: '排班管理', path: '/admin/dashboard' }
        ];
      }
      if (this.isDoctor) {
        return [
          { label: '我的预约', path: '/doctor/dashboard' },
          { label: '录入病历', path: '/doctor/dashboard' }
        ];
      }
      return [
        { label: '预约挂号', path: '/student/dashboard' },
        { label: '我的预约', path: '/student/dashboard' }
      ];
    },
    listTitle() {
      if (this.isAdmin) return '近期预约动态';
      if (this.isDoctor) return '今日排班/预约';
      return '我的预约进度';
    }
  },
  created() {
    this.fetchData();
  },
  methods: {
    getDeptName(id) {
      const dept = this.depts.find((d) => d.id === id);
      return dept ? dept.name : id ? `科室#${id}` : '-';
    },
    getDoctorName(id) {
      const doc = this.allDoctors.find((d) => d.id === id);
      return doc ? doc.name : id ? `医生#${id}` : '-';
    },
    periodLabel(period) {
      const map = { MORNING: '上午', AFTERNOON: '下午', EVENING: '晚上' };
      return map[period] || period || '-';
    },
    statusLabel(status) {
      const map = {
        PENDING: '待就诊',
        SIGNED_IN: '已签到',
        COMPLETED: '已完成',
        CANCELLED: '已取消',
        EXPIRED: '已过期'
      };
      return map[status] || status || '-';
    },
    statusTagType(status) {
      if (status === 'COMPLETED') return 'success';
      if (status === 'SIGNED_IN') return 'warning';
      if (status === 'PENDING') return 'primary';
      if (status === 'CANCELLED' || status === 'EXPIRED') return 'info';
      return 'info';
    },
    goReserve(s) {
      // 直接跳转到预约中心；可进一步实现自动带筛选参数
      this.$router.push('/student/dashboard');
    },
    onStudentSearch() {
      const keyword = (this.studentSearch || '').trim();
      if (!keyword) {
        this.$router.push('/student/doctor-list');
        return;
      }
      this.$router.push({
        path: '/student/doctor-list',
        query: { keyword }
      });
    },
    viewAppointment(item) {
      // 跳转到我的预约页面，并传递预约 ID 以便查看详情
      this.$router.push({
        path: '/student/my-appointments',
        query: { appointmentId: item.id }
      });
    },
    cancelAppointment(item) {
      this.$confirm('确定要取消该预约吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await appointmentApi.cancel(item.id);
          this.$message.success('取消成功');
          await this.fetchStudentHomeData();
        } catch (error) {
          this.$message.error(error.message || '取消失败');
        }
      }).catch(() => {});
    },
    statusLabelLegacy(status) {
      const map = {
        PENDING: '待就诊',
        SIGNED_IN: '待就诊',
        COMPLETED: '已完成',
        CANCELLED: '已取消',
        EXPIRED: '已过期'
      };
      return map[status] || status || '';
    },
    getStatusType(status) {
      const map = {
        PENDING: 'warning',
        SIGNED_IN: 'success',
        COMPLETED: 'success',
        CANCELLED: 'info',
        EXPIRED: 'danger'
      };
      return map[status] || 'info';
    },
    getStatusText(status) {
      const map = {
        PENDING: '待就诊',
        SIGNED_IN: '已签到',
        COMPLETED: '已完成',
        CANCELLED: '已取消',
        EXPIRED: '已过期'
      };
      return map[status] || status || '';
    },
    formatDate(dateStr) {
      if (!dateStr) return '';
      const date = new Date(dateStr);
      const now = new Date();
      const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
      const tomorrow = new Date(today);
      tomorrow.setDate(tomorrow.getDate() + 1);
      const appointmentDate = new Date(date.getFullYear(), date.getMonth(), date.getDate());
      
      if (appointmentDate.getTime() === today.getTime()) {
        return '今天';
      } else if (appointmentDate.getTime() === tomorrow.getTime()) {
        return '明天';
      } else {
        const mm = String(date.getMonth() + 1).padStart(2, '0');
        const dd = String(date.getDate()).padStart(2, '0');
        const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
        const weekday = weekdays[date.getDay()];
        return `${mm}-${dd} ${weekday}`;
      }
    },
    formatDateTime(dateTimeStr) {
      if (!dateTimeStr) return '';
      const date = new Date(dateTimeStr);
      const now = new Date();
      const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
      const appointmentDate = new Date(date.getFullYear(), date.getMonth(), date.getDate());
      
      let datePart;
      if (appointmentDate.getTime() === today.getTime()) {
        datePart = '今天';
      } else {
        const mm = String(date.getMonth() + 1).padStart(2, '0');
        const dd = String(date.getDate()).padStart(2, '0');
        datePart = `${mm}-${dd}`;
      }
      
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      return `${datePart} ${hours}:${minutes}`;
    },
    itemType(status) {
      if (status === 'COMPLETED') return 'success';
      if (status === 'CANCELLED' || status === 'EXPIRED') return 'warning';
      return 'primary';
    },
    computeStats(records) {
      const statusCount = records.reduce(
        (acc, r) => {
          const s = r.status || '';
          acc[s] = (acc[s] || 0) + 1;
          return acc;
        },
        {}
      );
      const todayAppointments = records.length;
      const pending = (statusCount.PENDING || 0) + (statusCount.SIGNED_IN || 0);
      const completed = statusCount.COMPLETED || 0;
      this.stats = {
        ...this.stats,
        todayAppointments,
        pending,
        completed
      };
      this.computeStatusDist(statusCount);
    },
    buildItems(records) {
      return records.slice(0, 6).map((r, idx) => {
        const time = r.createdAt || r.appointmentDate || `#${idx + 1}`;
        const title = `${r.userName || r.studentName || '用户'} ${this.statusLabelLegacy(r.status)}`;
        const sub = `排班${r.scheduleId ? `#${r.scheduleId}` : ''} ${r.doctorName ? `| 医生 ${r.doctorName}` : ''}`.trim();
        return {
          id: r.id || idx,
          time,
          title,
          sub,
          type: this.itemType(r.status)
        };
      });
    },
    async fetchRemainingSlotsForDoctor() {
      try {
        const { data } = await scheduleApi.page({ pageNo: 1, pageSize: 20 });
        const list = data.data?.records || [];
        const doctorId = this.profile?.doctorId || this.profile?.id;
        const filtered = doctorId ? list.filter((s) => s.doctorId === doctorId) : list;
        const remaining = filtered.reduce((sum, s) => sum + (s.remainingSlots || 0), 0);
        this.stats = { ...this.stats, remainingSlots: remaining };
      } catch (e) {
        // ignore
      }
    },
    async fetchStudentHomeData() {
      // today string
      const d = new Date();
      const mm = String(d.getMonth() + 1).padStart(2, '0');
      const dd = String(d.getDate()).padStart(2, '0');
      this.todayStr = `${d.getFullYear()}-${mm}-${dd}`;

      try {
        const deptRes = await deptApi.page({ pageNo: 1, pageSize: 100, enabled: true });
        this.depts = deptRes.data.data.records || [];
        const docRes = await doctorApi.page({ pageNo: 1, pageSize: 1000, enabled: true });
        this.allDoctors = docRes.data.data.records || [];
      } catch (_) {
        // ignore
      }

      // 今日排班（开放且有号源）
      try {
        const { data } = await scheduleApi.page({ pageNo: 1, pageSize: 50, date: this.todayStr, status: 'OPEN' });
        const list = data.data?.records || [];
        this.dutyDoctors = list
          .filter((s) => (s.remainingSlots || 0) > 0 && s.scheduleDate >= this.todayStr)
          .slice(0, 6);
      } catch (_) {
        this.dutyDoctors = [];
      }

      // 最近预约
      try {
        const res = await appointmentApi.pageMy({ pageNo: 1, pageSize: 50 });
        const list = res?.data?.data?.records || [];
        const sorted = [...list].sort((a, b) => String(b.createdAt || '').localeCompare(String(a.createdAt || '')));
        this.recentAppointments = sorted.slice(0, 6);
      } catch (_) {
        this.recentAppointments = [];
      }
    },
    async fetchData() {
      this.loading = true;
      try {
        if (this.isStudent) {
          await this.fetchStudentHomeData();
          return;
        }
        const params = { pageNo: 1, pageSize: 50 };
        let res;
        if (this.isAdmin) {
          res = await appointmentApi.pageAdmin(params);
        } else if (this.isDoctor) {
          res = await appointmentApi.pageDoctor(params);
        } else {
          res = await appointmentApi.pageMy(params);
        }
        const records = res?.data?.data?.records || [];
        this.computeStats(records);
        this.items = this.buildItems(records);
        if (this.isDoctor) {
          this.fetchRemainingSlotsForDoctor();
        }
      } finally {
        this.loading = false;
      }
    },
    computeStatusDist(statusCount) {
      const mapping = [
        { key: 'PENDING', label: '待就诊', color: '#409eff' },
        { key: 'SIGNED_IN', label: '已签到', color: '#67c23a' },
        { key: 'COMPLETED', label: '已完成', color: '#52c41a' },
        { key: 'CANCELLED', label: '已取消', color: '#e6a23c' },
        { key: 'EXPIRED', label: '已过期', color: '#909399' }
      ];
      const total = Object.values(statusCount).reduce((a, b) => a + b, 0);
      const items = mapping
        .map((m) => {
          const count = statusCount[m.key] || 0;
          const percent = total ? Math.round((count / total) * 100) : 0;
          return { ...m, count, percent };
        })
        .filter((i) => i.count > 0);
      this.statusDist = { total, items };
    },
    goList() {
      if (this.isAdmin) {
        this.$router.push('/admin/dashboard');
      } else if (this.isDoctor) {
        this.$router.push('/doctor/dashboard');
      } else {
        this.$router.push('/student/dashboard');
      }
    }
  }
};
</script>

<style scoped>
/* 师生端首页新样式 - 参考原型图设计 */
.home {
  padding: 0;
  background: #f5f9ff;
  min-height: calc(100vh - 120px);
}

/* 顶部欢迎区域 */
.student-hero {
  background: linear-gradient(135deg, #409eff 0%, #0b3a82 100%);
  padding: 48px 40px;
  border-radius: 20px;
  margin-bottom: 24px;
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.2);
}

.hero-content {
  max-width: 900px;
  color: #ffffff;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: rgba(255, 255, 255, 0.25);
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
  margin-bottom: 16px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  font-weight: 600;
}

.hero-content h1 {
  font-size: 36px;
  margin: 0 0 12px 0;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.hero-desc {
  font-size: 16px;
  opacity: 0.95;
  margin-bottom: 24px;
  line-height: 1.6;
  max-width: 700px;
}

.hero-search-box {
  display: flex;
  gap: 12px;
  max-width: 640px;
}

.hero-search {
  flex: 1;
}

.hero-search :deep(.el-input__inner) {
  height: 48px;
  border-radius: 24px;
  padding-left: 44px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  background: rgba(255, 255, 255, 0.95);
  font-size: 15px;
  transition: all 0.3s ease;
}

.hero-search :deep(.el-input__inner:hover) {
  border-color: rgba(255, 255, 255, 0.6);
}

.hero-search :deep(.el-input__inner:focus) {
  border-color: #ffffff;
  box-shadow: 0 0 0 3px rgba(255, 255, 255, 0.2);
}

.search-btn {
  height: 48px;
  padding: 0 32px;
  border-radius: 24px;
  background: #ffffff;
  color: #409eff;
  border: none;
  font-weight: 600;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

.search-btn i {
  margin-right: 6px;
}

/* 快捷服务区域 */
.quick-services {
  margin-bottom: 24px;
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: #0b3a82;
  margin-bottom: 20px;
  padding-left: 12px;
  border-left: 4px solid #409eff;
  display: flex;
  align-items: center;
}

.service-row {
  margin: 0;
}

.service-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 36px 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  border: 2px solid transparent;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.service-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(64, 158, 255, 0.15);
  border-color: #e3f2fd;
}

.service-icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  font-size: 32px;
  color: #ffffff;
  transition: all 0.3s ease;
}

.service-card:hover .service-icon {
  transform: scale(1.1) rotate(5deg);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

.service-icon-blue {
  background: linear-gradient(135deg, #409eff, #0b3a82);
}

.service-icon-indigo {
  background: linear-gradient(135deg, #6b5ce7, #3a7bd5);
}

.service-icon-green {
  background: linear-gradient(135deg, #00b894, #00cec9);
}

.service-icon-orange {
  background: linear-gradient(135deg, #fdcb6e, #e17055);
}

.service-title {
  font-size: 18px;
  font-weight: 600;
  color: #0b3a82;
  margin-bottom: 8px;
}

.service-desc {
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
}

/* 内容区域布局 */
.content-area {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 24px;
  margin-bottom: 24px;
}

.main-content {
  min-width: 0;
}

.sidebar {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 卡片头部 */
.card-header-with-action {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #eef0f3;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #0b3a82;
}

/* 预约卡片列表 */
.appointment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-top: 20px;
}

.appointment-card {
  background: #ffffff;
  border: 1px solid #e8eef5;
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s ease;
}

.appointment-card:hover {
  border-color: #409eff;
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.12);
  transform: translateY(-2px);
}

.appointment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f3f8;
}

.appointment-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.appointment-id {
  font-size: 16px;
  font-weight: 700;
  color: #0b3a82;
  letter-spacing: 0.5px;
}

.appointment-date {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #64748b;
  background: #f8fafc;
  padding: 6px 12px;
  border-radius: 8px;
}

.appointment-date i {
  color: #409eff;
}

.appointment-body {
  display: flex;
  justify-content: space-between;
  gap: 24px;
}

.appointment-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.appointment-row {
  display: flex;
  gap: 32px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  color: #606266;
}

.info-item i {
  color: #409eff;
  font-size: 16px;
  width: 18px;
}

.info-item .label {
  color: #94a3b8;
  font-size: 14px;
}

.info-item .value {
  color: #0b3a82;
  font-weight: 500;
}

.info-item .value .placeholder {
  color: #94a3b8;
  font-size: 13px;
  font-style: italic;
}

.info-item .value .queue-num {
  background: linear-gradient(135deg, #409eff, #0b3a82);
  color: #ffffff;
  padding: 2px 8px;
  border-radius: 6px;
  font-weight: 600;
  font-size: 14px;
}

.appointment-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16px;
  margin-top: 8px;
  border-top: 1px solid #f0f3f8;
}

.fee-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.fee-label {
  font-size: 14px;
  color: #64748b;
}

.fee-value {
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.action-buttons .el-button {
  font-weight: 500;
  padding: 8px 16px;
}

/* 值班医生列表 */
.duty-body {
  padding-top: 16px;
}

.duty-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.duty-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: linear-gradient(135deg, #f8fafc, #f0f4ff);
  border-radius: 12px;
  transition: all 0.3s ease;
  border: 1px solid #e8eef5;
}

.duty-item:hover {
  background: linear-gradient(135deg, #e3f2fd, #dbeafe);
  border-color: #409eff;
  transform: translateX(4px);
}

.duty-main {
  flex: 1;
}

.duty-name {
  font-size: 16px;
  font-weight: 600;
  color: #0b3a82;
  margin-bottom: 6px;
}

.duty-sub {
  font-size: 14px;
  color: #64748b;
  display: flex;
  align-items: center;
  gap: 8px;
}

.duty-sub .sep {
  color: #cbd5e1;
}

.duty-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
}

.slots-badge {
  background: linear-gradient(135deg, #00b894, #00cec9);
  color: #ffffff;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(0, 184, 148, 0.2);
}

/* 健康资讯列表 */
.news-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding-top: 16px;
}

.news-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  border-radius: 10px;
  transition: all 0.3s ease;
  background: #f8fafc;
  border: 1px solid transparent;
}

.news-item:hover {
  background: #ffffff;
  border-color: #e3f2fd;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.08);
  transform: translateX(4px);
}

.news-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #409eff;
  margin-top: 6px;
  flex-shrink: 0;
}

.news-content {
  flex: 1;
  min-width: 0;
}

.news-title {
  font-size: 15px;
  color: #0b3a82;
  margin-bottom: 4px;
  line-height: 1.5;
  font-weight: 500;
}

.news-date {
  font-size: 13px;
  color: #94a3b8;
}

/* 空状态 */
.empty-block {
  text-align: center;
  padding: 40px 20px;
}

.empty-text {
  color: #94a3b8;
  font-size: 15px;
  margin-bottom: 16px;
}

/* 卡片通用样式 */
.card {
  background: #ffffff;
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #eef0f3;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #0b3a82;
}

/* 响应式 */
@media (max-width: 1200px) {
  .content-area {
    grid-template-columns: 1fr;
  }
  
  .sidebar {
    flex-direction: column;
  }
  
  .student-hero {
    flex-direction: column;
    text-align: center;
  }
  
  .hero-right {
    margin-left: 0;
    margin-top: 24px;
  }
  
  .hero-search-box {
    max-width: 100%;
  }
}
</style>

<style scoped>
/* 保留原有其他角色的样式 */
.home {
  padding: 24px;
  background: linear-gradient(135deg, #f7faff 0%, #edf3ff 100%);
  min-height: calc(100vh - 120px);
}

.top-row {
  display: grid;
  grid-template-columns: 3fr 2fr;
  grid-gap: 24px;
  align-items: stretch;
  margin-bottom: 24px;
}
.top-row.student-top {
  grid-template-columns: 3fr 2fr;
}
.aside-stack {
  display: grid;
  grid-template-rows: 1fr 1fr;
  grid-gap: 20px;
}
.mid-row {
  margin-bottom: 24px;
}
.bottom-row {
  display: grid;
  grid-template-columns: 2fr 1fr;
  grid-gap: 24px;
}
.bottom-row.student-bottom {
  grid-template-columns: 1fr 1fr;
}
.mid-row .card,
.bottom-row .card {
  height: 100%;
}
@media (max-width: 1200px) {
  .top-row {
    grid-template-columns: 1fr;
  }
  .top-row.student-top {
    grid-template-columns: 1fr;
  }
  .aside-stack {
    grid-template-rows: auto auto;
  }
  .bottom-row {
    grid-template-columns: 1fr;
  }
  .bottom-row.student-bottom {
    grid-template-columns: 1fr;
  }
}
.card {
  min-height: 240px;
  border: none;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
  border-radius: 14px;
  display: flex;
  flex-direction: column;
  height: 100%;
  transition: all 0.3s ease;
}
.card:hover {
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.1);
  transform: translateY(-4px);
}
.student-card {
  border-radius: 18px;
  border: 1px solid #e2ecff;
  box-shadow: 0 8px 18px rgba(11, 58, 130, 0.08);
  background: #fff;
}
.student-card:hover {
  box-shadow: 0 12px 24px rgba(11, 58, 130, 0.12);
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  color: #0b3a82;
}
.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
}
.quick-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 12px;
}
.quick-grid .el-button {
  border-radius: 12px;
  font-weight: 600;
  box-shadow: 0 6px 14px rgba(47, 108, 255, 0.18);
  transition: all 0.3s ease;
}
.quick-grid .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 20px rgba(47, 108, 255, 0.24);
}
.carousel-card .el-carousel__item {
  border-radius: 14px;
  overflow: hidden;
}
.banner {
  height: 220px;
  background-size: cover;
  background-position: center;
  position: relative;
  transition: all 0.3s ease;
}
.banner:hover {
  transform: scale(1.05);
}
.banner-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(120deg, rgba(11, 58, 130, 0.65), rgba(11, 58, 130, 0.35));
  color: #fff;
  padding: 24px;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
}
.banner-title {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 8px;
}
.banner-desc {
  font-size: 14px;
  opacity: 0.95;
  line-height: 1.5;
}
.info-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.info-list li {
  display: grid;
  grid-template-columns: 12px 1fr;
  gap: 12px;
  align-items: flex-start;
  padding: 12px;
  border-radius: 12px;
  transition: all 0.3s ease;
  background: #f7faff;
  border: 1px solid transparent;
}
.info-list li:hover {
  background-color: rgba(47, 108, 255, 0.06);
  transform: translateX(4px);
  border-color: #dfe9ff;
}
.dot {
  width: 8px;
  height: 8px;
  background: #2f6cff;
  border-radius: 50%;
  margin-top: 6px;
}
.info-title {
  font-weight: 700;
  color: #0b3a82;
  font-size: 15px;
  margin-bottom: 4px;
}
.info-desc {
  color: #5f6b7a;
  font-size: 13px;
  line-height: 1.5;
}
.empty {
  text-align: center;
  color: #8a9ab8;
  padding: 24px 0;
  font-size: 14px;
}

/* student specific */
.next-card {
  min-height: 240px;
}
.duty-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.duty-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border: 1px solid #dfe9ff;
  border-radius: 14px;
  background: #fff;
  transition: all 0.3s ease;
}
.duty-item:hover {
  box-shadow: 0 10px 22px rgba(11, 58, 130, 0.12);
  transform: translateY(-2px);
  border-color: #2f6cff;
}
.duty-name {
  font-weight: 700;
  color: #0b3a82;
  width: 120px;
  font-size: 15px;
}
.duty-sub {
  flex: 1;
  color: #5f6b7a;
  font-size: 13px;
  display: flex;
  gap: 12px;
  align-items: center;
}
.sep {
  color: #c0c7d6;
}
.slots {
  color: #2f6cff;
  font-weight: 700;
  font-size: 14px;
}
.duty-actions {
  margin-left: 16px;
}
.empty-block {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  gap: 20px;
}
.empty-text {
  color: #5f6b7a;
  font-size: 16px;
  text-align: center;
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

.student-hero {
  display: grid;
  grid-template-columns: 3fr 2fr;
  gap: 24px;
  padding: 24px;
  border-radius: 20px;
  background: #f5f9ff;
  border: 1px solid #e4edff;
  box-shadow: 0 10px 20px rgba(11, 58, 130, 0.06);
  margin-bottom: 24px;
}

.hero-content h1 {
  margin: 12px 0 8px;
  font-size: 28px;
  color: #0b3a82;
}

.hero-content p {
  margin: 0 0 20px;
  color: #5f6b7a;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 14px;
  background: #fff;
  border-radius: 999px;
  border: 1px solid #dfe9ff;
  color: #2f6cff;
  font-weight: 600;
  font-size: 13px;
  box-shadow: 0 6px 16px rgba(47, 108, 255, 0.12);
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.hero-search {
  flex: 1;
  min-width: 240px;
}

.hero-search :deep(.el-input__inner) {
  height: 42px;
  border-radius: 12px;
  border-color: #cfe0ff;
}

.ghost-btn {
  border-radius: 10px;
  border: 1px solid #cfe0ff;
  color: #0b3a82;
  font-weight: 600;
}

.hero-stats {
  display: flex;
  gap: 24px;
}

.hero-stat {
  background: #ffffff;
  border: 1px solid #e8efff;
  border-radius: 12px;
  padding: 10px 14px;
  min-width: 120px;
  text-align: center;
  box-shadow: 0 4px 10px rgba(47, 108, 255, 0.06);
}

.hero-stat .stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #0b3a82;
}

.hero-stat .stat-label {
  font-size: 12px;
  color: #6b7a99;
}

.hero-card {
  background: #ffffff;
  border-radius: 16px;
  border: 1px solid #e4edff;
  padding: 18px;
  box-shadow: 0 6px 14px rgba(11, 58, 130, 0.06);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.hero-card-title {
  font-size: 16px;
  font-weight: 700;
  color: #0b3a82;
}

.hero-card-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.hero-card-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  align-items: center;
  justify-content: center;
  padding: 14px 12px;
  border-radius: 12px;
  border: 1px solid #e6ecff;
  background: #f5f9ff;
  color: #0b3a82;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.hero-card-item i {
  font-size: 22px;
}

.hero-card-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 16px rgba(47, 108, 255, 0.12);
}

.hero-card-tip {
  font-size: 13px;
  color: #6b7a99;
  background: #f5f9ff;
  border-radius: 12px;
  padding: 10px 12px;
  border: 1px dashed #dfe9ff;
}

@media (max-width: 1200px) {
  .student-hero {
    grid-template-columns: 1fr;
  }
  .hero-stats {
    flex-wrap: wrap;
  }
}
</style>
