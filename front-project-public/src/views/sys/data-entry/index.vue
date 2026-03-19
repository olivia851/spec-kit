<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="系统">
          <el-select
            v-model="searchForm.systemId"
            placeholder="请选择系统"
            clearable
            filterable
            @change="handleSystemChange"
          >
            <el-option
              v-for="system in systemList"
              :key="system.id"
              :label="system.systemName"
              :value="system.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="指标">
          <el-select
            v-model="searchForm.indicatorId"
            placeholder="请选择指标"
            clearable
            filterable
            :disabled="!searchForm.systemId"
          >
            <el-option
              v-for="indicator in indicatorList"
              :key="indicator.id"
              :label="indicator.indicatorName"
              :value="indicator.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="周期">
          <el-date-picker
            v-model="searchForm.period"
            type="month"
            placeholder="选择周期"
            format="yyyy-MM"
            value-format="yyyy-MM"
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏 -->
    <el-card class="operate-card">
      <el-button type="primary" icon="el-icon-plus" @click="handleCreate">添加数据</el-button>
      <el-button type="success" icon="el-icon-upload2" @click="handleImport">Excel导入</el-button>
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
        <el-table-column prop="systemName" label="系统名称" width="150" />
        <el-table-column prop="indicatorName" label="指标名称" width="150" />
        <el-table-column prop="period" label="周期" width="100" />
        <el-table-column prop="actualValue" label="实际值" width="120">
          <template slot-scope="scope">
            <span class="value-text">{{ scope.row.actualValue }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="normalizedScore" label="归一化得分" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.normalizedScore" type="success">
              {{ scope.row.normalizedScore.toFixed(2) }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="weightedScore" label="加权得分" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.weightedScore" type="warning">
              {{ scope.row.weightedScore.toFixed(2) }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="dataSource" label="数据来源" min-width="120" show-overflow-tooltip />
        <el-table-column prop="auditStatus" label="审核状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getAuditStatusType(scope.row.auditStatus)">
              {{ getAuditStatusName(scope.row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="录入时间" width="160">
          <template slot-scope="scope">
            {{ parseTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button
              type="text"
              size="small"
              icon="el-icon-check"
              @click="handleAudit(scope.row)"
            >审核</el-button>
            <el-popconfirm
              title="确定删除该数据吗？"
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
    <data-form
      :visible.sync="formVisible"
      :title="formTitle"
      :form-data="currentRow"
      :system-list="systemList"
      :indicator-list="indicatorList"
      @success="handleFormSuccess"
    />

    <!-- 导入对话框 -->
    <el-dialog
      title="Excel导入"
      :visible.sync="importVisible"
      width="600px"
      @close="handleImportClose"
    >
      <el-alert
        title="请下载模板并按格式填写数据，单次导入不超过1000条记录"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 20px"
      />
      <el-upload
        ref="upload"
        class="upload-demo"
        drag
        action="#"
        :http-request="handleCustomUpload"
        :before-upload="beforeUpload"
        accept=".xlsx,.xls"
        :limit="1"
      >
        <i class="el-icon-upload" />
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <div slot="tip" class="el-upload__tip">只能上传xlsx/xls文件，且不超过10MB</div>
      </el-upload>
      <div slot="footer" class="dialog-footer">
        <el-button @click="downloadTemplate">下载模板</el-button>
        <el-button @click="handleImportClose">取消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getDataList, deleteData, importExcel, downloadTemplate } from '@/api/data'
import { getSystemList } from '@/api/system'
import { getIndicatorList } from '@/api/indicator'
import DataForm from './form'
import { parseTime } from '@/utils/index'

export default {
  name: 'DataEntry',
  components: {
    DataForm
  },
  data() {
    return {
      loading: false,
      searchForm: {
        systemId: '',
        indicatorId: '',
        period: ''
      },
      tableData: [],
      selectedRows: [],
      page: 1,
      size: 10,
      total: 0,
      systemList: [],
      indicatorList: [],
      formVisible: false,
      formTitle: '添加数据',
      currentRow: null,
      importVisible: false
    }
  },
  created() {
    this.fetchData()
    this.loadSystemList()
  },
  methods: {
    parseTime,
    async loadSystemList() {
      try {
        const res = await getSystemList({ page: 1, size: 999 })
        if (res.code === 200) {
          this.systemList = res.data.content || []
        }
      } catch (error) {
        console.error('加载系统列表失败', error)
      }
    },
    async loadIndicatorList() {
      if (!this.searchForm.systemId) {
        this.indicatorList = []
        return
      }
      try {
        const res = await getIndicatorList({ page: 1, size: 999 })
        if (res.code === 200) {
          this.indicatorList = res.data.content || []
        }
      } catch (error) {
        console.error('加载指标列表失败', error)
      }
    },
    handleSystemChange() {
      this.searchForm.indicatorId = ''
      this.loadIndicatorList()
    },
    async fetchData() {
      this.loading = true
      try {
        const params = {
          page: this.page,
          size: this.size,
          ...this.searchForm
        }
        const res = await getDataList(params)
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
        systemId: '',
        indicatorId: '',
        period: ''
      }
      this.indicatorList = []
      this.handleSearch()
    },
    handleCreate() {
      this.formTitle = '添加数据'
      this.currentRow = null
      this.formVisible = true
    },
    handleImport() {
      this.importVisible = true
    },
    beforeUpload(file) {
      const isExcel = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' ||
                      file.type === 'application/vnd.ms-excel'
      const isLt10M = file.size / 1024 / 1024 < 10

      if (!isExcel) {
        this.$message.error('只能上传Excel文件!')
        return false
      }
      if (!isLt10M) {
        this.$message.error('文件大小不能超过10MB!')
        return false
      }
      return true
    },
    async handleCustomUpload({ file }) {
      try {
        const res = await importExcel(file)
        if (res.code === 200) {
          this.$message.success('导入成功')
          this.handleImportClose()
          this.fetchData()
        } else {
          this.$message.error(res.message || '导入失败')
        }
      } catch (error) {
        this.$message.error('导入失败')
      }
    },
    async downloadTemplate() {
      try {
        const res = await downloadTemplate()
        const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = '数据导入模板.xlsx'
        link.click()
        window.URL.revokeObjectURL(url)
        this.$message.success('模板下载成功')
      } catch (error) {
        this.$message.error('模板下载失败')
      }
    },
    handleImportClose() {
      this.importVisible = false
      this.$refs.upload?.clearFiles()
    },
    handleEdit(row) {
      this.formTitle = '编辑数据'
      this.currentRow = { ...row }
      this.formVisible = true
    },
    handleView(row) {
      this.$router.push({
        path: `/sys/data-entry/detail/${row.id}`
      })
    },
    handleAudit(row) {
      this.$prompt('审核意见', '数据审核', {
        confirmButtonText: '通过',
        cancelButtonText: '拒绝',
        distinguishCancelAndClose: true,
        inputType: 'textarea',
        inputPlaceholder: '请输入审核意见（可选）'
      }).then(({ value }) => {
        this.handleAuditSubmit(row.id, 'APPROVED', value)
      }).catch((action) => {
        if (action === 'cancel') {
          this.$prompt('拒绝原因', '数据审核', {
            confirmButtonText: '确定拒绝',
            cancelButtonText: '取消',
            inputType: 'textarea',
            inputPlaceholder: '请输入拒绝原因'
          }).then(({ value }) => {
            this.handleAuditSubmit(row.id, 'REJECTED', value)
          }).catch(() => {})
        }
      })
    },
    async handleAuditSubmit(id, status, opinion) {
      try {
        const res = await this.$api.data.auditData(id, status, opinion)
        if (res.code === 200) {
          this.$message.success('审核成功')
          this.fetchData()
        } else {
          this.$message.error(res.message || '审核失败')
        }
      } catch (error) {
        this.$message.error('审核失败')
      }
    },
    async handleDelete(row) {
      try {
        const res = await deleteData(row.id)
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
        await this.$confirm('确定删除选中的数据吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        const ids = this.selectedRows.map(row => row.id)
        const res = await this.$api.data.batchDeleteData(ids)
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
    },
    getAuditStatusType(status) {
      const map = {
        'DRAFT': 'info',
        'SUBMITTED': 'warning',
        'APPROVED': 'success',
        'REJECTED': 'danger'
      }
      return map[status] || ''
    },
    getAuditStatusName(status) {
      const map = {
        'DRAFT': '草稿',
        'SUBMITTED': '已提交',
        'APPROVED': '已审核',
        'REJECTED': '已拒绝'
      }
      return map[status] || status
    }
  }
}
</script>

<style lang="scss" scoped>
.search-card, .operate-card {
  margin-bottom: 20px;
}

.table-card {
  .value-text {
    font-weight: bold;
    color: #409EFF;
  }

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

.upload-demo {
  ::v-deep .el-upload-dragger {
    width: 100%;
  }
}
</style>
