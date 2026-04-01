<template>
  <div class="page drug-manage-page">
    <el-card class="panel-card" shadow="never">
      <div class="panel-header" slot="header">
        <div class="panel-title">药品管理</div>
        <el-button type="primary" class="primary-btn" @click="openDialog(null)">新增药品</el-button>
      </div>

      <div class="filter-bar">
        <el-form :inline="true" :model="filters" class="filter-form">
          <el-form-item label="关键词">
            <el-input v-model="filters.keyword" placeholder="药品名/规格" clearable style="width: 240px" @keyup.enter.native="onQuery" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="filters.enabled" placeholder="全部" clearable style="width: 140px" @change="onQuery">
              <el-option label="启用" :value="true" />
              <el-option label="停用" :value="false" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="primary-btn" @click="onQuery">查询</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="list" v-loading="loading" class="data-table" style="width:100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="药品名称" min-width="160" />
        <el-table-column prop="spec" label="规格" min-width="140" />
        <el-table-column prop="unit" label="单位" width="90" />
        <el-table-column prop="price" label="单价" width="90" />
        <el-table-column prop="stock" label="库存" width="90" />
        <el-table-column prop="enabled" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="360" fixed="right">
          <template #default="{ row }">
            <el-button size="mini" @click="openDialog(row)">编辑</el-button>
            <el-button size="mini" type="primary" plain @click="openRestock(row)">补货</el-button>
            <el-button
              size="mini"
              :type="row.enabled ? 'warning' : 'success'"
              @click="toggleEnabled(row)"
            >{{ row.enabled ? '停用' : '启用' }}</el-button>
            <el-button size="mini" type="danger" plain @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          background
          layout="prev, pager, next"
          :page-size="page.pageSize"
          :current-page.sync="page.pageNo"
          :total="page.total"
          @current-change="fetchList"
        />
      </div>
    </el-card>

    <el-dialog :title="form.id ? '编辑药品' : '新增药品'" :visible.sync="dialogVisible" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="药品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入药品名称" />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="form.spec" placeholder="如：0.5g*24片" />
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="form.unit" placeholder="如：盒/瓶/片" />
        </el-form-item>
        <el-form-item label="单价">
          <el-input-number v-model="form.price" :min="0" :step="0.5" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.enabled" style="width: 100%">
            <el-option label="启用" :value="true" />
            <el-option label="停用" :value="false" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" class="primary-btn" :loading="saving" @click="save">保存</el-button>
      </div>
    </el-dialog>

    <el-dialog
      title="药品补货"
      :visible.sync="restockVisible"
      width="420px"
    >
      <el-form label-width="90px">
        <el-form-item label="药品">
          <el-input :value="restockForm.name" disabled />
        </el-form-item>
        <el-form-item label="补货数量">
          <el-input-number v-model="restockForm.qty" :min="1" :step="1" style="width: 100%" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="restockVisible = false">取消</el-button>
        <el-button type="primary" class="primary-btn" :loading="restockSaving" @click="restock">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import drugApi from '@/api/drug';

export default {
  name: 'DrugManage',
  data() {
    return {
      filters: {
        keyword: '',
        enabled: null
      },
      list: [],
      loading: false,
      page: {
        pageNo: 1,
        pageSize: 10,
        total: 0
      },
      dialogVisible: false,
      restockVisible: false,
      restockSaving: false,
      restockForm: {
        id: null,
        name: '',
        qty: 100
      },
      saving: false,
      form: {
        id: null,
        name: '',
        spec: '',
        unit: '',
        price: null,
        enabled: true
      },
      rules: {
        name: [{ required: true, message: '请输入药品名称', trigger: 'blur' }]
      }
    };
  },
  created() {
    this.fetchList();
  },
  methods: {
    onQuery() {
      this.page.pageNo = 1;
      this.fetchList();
    },
    async fetchList() {
      this.loading = true;
      try {
        const { data } = await drugApi.page({
          pageNo: this.page.pageNo,
          pageSize: this.page.pageSize,
          keyword: this.filters.keyword || null,
          enabled: this.filters.enabled
        });
        this.list = data.data.records || [];
        this.page.total = data.data.total || 0;
      } catch (_) {
        this.$message.error('加载药品列表失败');
      } finally {
        this.loading = false;
      }
    },
    openDialog(row) {
      if (row) {
        this.form = {
          id: row.id,
          name: row.name,
          spec: row.spec,
          unit: row.unit,
          price: row.price,
          enabled: row.enabled
        };
      } else {
        this.form = {
          id: null,
          name: '',
          spec: '',
          unit: '',
          price: null,
          enabled: true
        };
      }
      this.dialogVisible = true;
    },
    openRestock(row) {
      this.restockForm = {
        id: row.id,
        name: row.name,
        qty: 100
      };
      this.restockVisible = true;
    },
    restock() {
      if (!this.restockForm.id) {
        this.$message.error('药品ID为空');
        return;
      }
      const qty = Number(this.restockForm.qty);
      if (!qty || qty < 1) {
        this.$message.warning('补货数量至少为1');
        return;
      }
      this.restockSaving = true;
      drugApi.restock(this.restockForm.id, qty)
        .then(() => {
          this.$message.success('补货成功');
          this.restockVisible = false;
          this.fetchList();
        })
        .catch((err) => {
          const msg = err.response?.data?.message || '补货失败';
          this.$message.error(msg);
        })
        .finally(() => {
          this.restockSaving = false;
        });
    },
    save() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) return;
        this.saving = true;
        try {
          const payload = {
            name: this.form.name,
            spec: this.form.spec,
            unit: this.form.unit,
            price: this.form.price,
            enabled: this.form.enabled
          };
          if (this.form.id) {
            await drugApi.update(this.form.id, payload);
            this.$message.success('更新成功');
          } else {
            await drugApi.create(payload);
            this.$message.success('创建成功');
          }
          this.dialogVisible = false;
          this.fetchList();
        } catch (err) {
          const msg = err.response?.data?.message || '保存失败';
          this.$message.error(msg);
        } finally {
          this.saving = false;
        }
      });
    },
    async toggleEnabled(row) {
      try {
        await drugApi.changeEnabled(row.id, !row.enabled);
        this.$message.success('操作成功');
        this.fetchList();
      } catch (err) {
        const msg = err.response?.data?.message || '操作失败';
        this.$message.error(msg);
      }
    },
    async remove(row) {
      try {
        await this.$confirm(`确认删除药品“${row.name}”？`, '提示', { type: 'warning' });
        await drugApi.delete(row.id);
        this.$message.success('删除成功');
        this.fetchList();
      } catch (err) {
        if (err === 'cancel' || err === 'close') return;
        const msg = err.response?.data?.message || '删除失败';
        this.$message.error(msg);
      }
    }
  }
};
</script>

<style scoped>
.page {
  padding: 24px;
}
.panel-card {
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}
.panel-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.12);
}
.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #eef0f3;
  background: linear-gradient(135deg, #f6f9ff 0%, #f3f5f9 100%);
  border-radius: 16px 16px 0 0;
}
.panel-title {
  font-size: 18px;
  font-weight: 700;
  color: #1f2d3d;
}
.filter-bar {
  background: linear-gradient(135deg, #f7f9fc 0%, #f3f5f9 100%);
  border: 1px solid #eef0f3;
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}
.filter-form :deep(.el-form-item) {
  margin-bottom: 0;
}
.data-table :deep(th) {
  background: linear-gradient(135deg, #f5f7fb 0%, #eef0f3 100%);
  color: #1f2d3d;
  font-weight: 700;
  border-bottom: 2px solid #eef0f3;
}
.data-table :deep(tr) {
  transition: all 0.3s ease;
}
.data-table :deep(tr:hover) {
  background-color: rgba(11, 58, 130, 0.05);
}
.pagination {
  margin-top: 20px;
  text-align: right;
}
.primary-btn {
  background: #0b3a82;
  border-color: #0b3a82;
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
}
.primary-btn:hover,
.primary-btn:focus {
  background: #0a3476;
  border-color: #0a3476;
  box-shadow: 0 8px 20px rgba(11, 58, 130, 0.3);
  transform: translateY(-2px);
}
.el-button {
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
}
.el-button:hover {
  transform: translateY(-2px);
}
.el-dialog {
  border-radius: 16px;
}
.el-dialog__header {
  background: linear-gradient(135deg, #0b3a82 0%, #1a57b8 100%);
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
