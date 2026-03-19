<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="系统名称">
          <el-input
            v-model="searchForm.systemName"
            placeholder="请输入系统名称"
            clearable
            @keyup.enter.native="handleSearch"
          />
        </el-form-item>
        <el-form-item label="系统编码">
          <el-input
            v-model="searchForm.systemCode"
            placeholder="请输入系统编码"
            clearable
            @keyup.enter.native="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="启用" value="ACTIVE" />
            <el-option label="停用" value="INACTIVE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <el-card class="operate-card">
      <el-button type="primary" icon="el-icon-plus" @click="handleCreate">新增系统</el-button>
      <el-button
        type="danger"
        icon="el-icon-delete"
        :disabled="selectedRows.length === 0"
        @click="handleBatchDelete"
      >批量删除</el-button>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="systemName" label="系统名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="systemCode" label="系统编码" width="120" />
        <el-table-column prop="systemDesc" label="系统描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="owner" label="负责人" width="100" />
        <el-table-column prop="ownerEmail" label="负责人邮箱" width="180" />
        <el-table-column prop="status" label="状态" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'info'">
              {{ scope.row.status === 'ACTIVE' ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160">
          <template slot-scope="scope">
            {{ parseTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" size="small" icon="el-icon-view" @click="handleView(scope.row)">查看</el-button>
            <el-popconfirm
              title="确定删除该系统吗？"
              @confirm="handleDelete(scope.row)"
            >
              <el-button slot="reference" type="text" size="small" icon="el-icon-delete" class="delete-btn">删除</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          :current-page="page"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="size"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 表单对话框 -->
    <system-form
      :visible.sync="formVisible"
      :title="formTitle"
      :form-data="currentRow"
      @success="handleFormSuccess"
    />
  </div>
</template>

<script>
import { getSystemList, deleteSystem, batchDeleteSystems } from '@/api/system'
import SystemForm from './form'
import { parseTime } from '@/utils/index'

export default {
  name: 'SystemManagement',
  components: {
    SystemForm
  },
  data() {
    return {
      loading: false,
      searchForm: {
        systemName: '',
        systemCode: '',
        status: ''
      },
      tableData: [],
      selectedRows: [],
      page: 1,
      size: 10,
      total: 0,
      formVisible: false,
      formTitle: '新增系统',
      currentRow: null
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    parseTime,
    async fetchData() {
      this.loading = true
      try {
        const params = {
          page: this.page,
          size: this.size,
          ...this.searchForm
        }
        const res = await getSystemList(params)
        if (res.code === 200) {
          this.tableData = res.data.content || []
          this.total = res.data.totalElements || 0
        } else {
          this.$message.error(res.message || '获取数据失败')
        }
      } catch (error) {
        this.$message.error('获取数据失败')
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.page = 1
      this.fetchData()
    },
    handleReset() {
      this.searchForm = {
        systemName: '',
        systemCode: '',
        status: ''
      }
      this.handleSearch()
    },
    handleCreate() {
      this.formTitle = '新增系统'
      this.currentRow = null
      this.formVisible = true
    },
    handleEdit(row) {
      this.formTitle = '编辑系统'
      this.currentRow = { ...row }
      this.formVisible = true
    },
    handleView(row) {
      this.$router.push({
        path: `/sys/system/detail/${row.id}`
      })
    },
    async handleDelete(row) {
      try {
        const res = await deleteSystem(row.id)
        if (res.code === 200) {
          this.$message.success('删除成功')
          this.fetchData()
        } else {
          this.$message.error(res.message || '删除失败')
        }
      } catch (error) {
        this.$message.error('删除失败')
      }
    },
    handleSelectionChange(selection) {
      this.selectedRows = selection
    },
    async handleBatchDelete() {
      if (this.selectedRows.length === 0) {
        this.$message.warning('请选择要删除的记录')
        return
      }

      try {
        await this.$confirm('确定删除选中的系统吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        const ids = this.selectedRows.map(row => row.id)
        const res = await batchDeleteSystems(ids)
        if (res.code === 200) {
          this.$message.success('批量删除成功')
          this.fetchData()
        } else {
          this.$message.error(res.message || '批量删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('批量删除失败')
        }
      }
    },
    handleFormSuccess() {
      this.formVisible = false
      this.fetchData()
    },
    handleSizeChange(val) {
      this.size = val
      this.fetchData()
    },
    handleCurrentChange(val) {
      this.page = val
      this.fetchData()
    }
  }
}
</script>

<style lang="scss" scoped>
.search-card, .operate-card {
  margin-bottom: 20px;
}

.table-card {
  .delete-btn {
    color: #f56c6c;
    &:hover {
      color: #f78989;
    }
  }
}

.pagination-container {
  margin-top: 20px;
  text-align: right;
}
</style>
