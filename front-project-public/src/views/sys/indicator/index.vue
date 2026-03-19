<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="指标名称">
          <el-input
            v-model="searchForm.indicatorName"
            placeholder="请输入指标名称"
            clearable
            @keyup.enter.native="handleSearch"
          />
        </el-form-item>
        <el-form-item label="维度">
          <el-select v-model="searchForm.dimension" placeholder="请选择维度" clearable>
            <el-option label="安全维度" value="SAFETY" />
            <el-option label="稳定维度" value="STABILITY" />
            <el-option label="实用维度" value="PRACTICALITY" />
            <el-option label="好用维度" value="USABILITY" />
            <el-option label="智能维度" value="INTELLIGENCE" />
          </el-select>
        </el-form-item>
        <el-form-item label="指标性质">
          <el-select v-model="searchForm.nature" placeholder="请选择性质" clearable>
            <el-option label="正向指标" value="positive" />
            <el-option label="负向指标" value="negative" />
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
      <el-button type="primary" icon="el-icon-plus" @click="handleCreate">新增指标</el-button>
      <el-button
        type="success"
        icon="el-icon-setting"
        @click="handleBatchUpdateWeights"
      >批量配置权重</el-button>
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
        <el-table-column prop="indicatorName" label="指标名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="indicatorCode" label="指标编码" width="120" />
        <el-table-column prop="dimension" label="维度" width="100">
          <template slot-scope="scope">
            <el-tag :type="getDimensionTagType(scope.row.dimension)">
              {{ getDimensionName(scope.row.dimension) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="nature" label="性质" width="80">
          <template slot-scope="scope">
            <el-tag :type="scope.row.nature === 'positive' ? 'success' : 'warning'">
              {{ scope.row.nature === 'positive' ? '正向' : '负向' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="weight" label="权重" width="150">
          <template slot-scope="scope">
            <el-progress :percentage="scope.row.weight * 100" :stroke-width="12" />
          </template>
        </el-table-column>
        <el-table-column prop="dataSource" label="数据来源" min-width="120" show-overflow-tooltip />
        <el-table-column prop="calculationMethod" label="计算方式" width="100" />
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
              title="确定删除该指标吗？"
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
    <indicator-form
      :visible.sync="formVisible"
      :title="formTitle"
      :form-data="currentRow"
      @success="handleFormSuccess"
    />

    <!-- 批量配置权重对话框 -->
    <el-dialog
      title="批量配置权重"
      :visible.sync="weightsVisible"
      width="600px"
      @close="handleWeightsClose"
    >
      <el-alert
        title="权重总和必须等于1.0，当前所有指标权重将重新分配"
        type="warning"
        :closable="false"
        show-icon
        style="margin-bottom: 20px"
      />
      <el-form ref="weightsForm" :model="weightsData" label-width="120px">
        <el-form-item
          v-for="indicator in indicatorsList"
          :key="indicator.id"
          :label="indicator.indicatorName"
        >
          <el-slider
            v-model="indicator.weight"
            :min="0"
            :max="1"
            :step="0.01"
            show-input
            input-size="mini"
            @change="handleWeightChange"
          />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="handleWeightsClose">取消</el-button>
        <el-button type="primary" :loading="weightsSubmitting" @click="handleWeightsSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getIndicatorList, deleteIndicator, batchDeleteIndicators, getIndicatorsByDimension, updateIndicatorWeights } from '@/api/indicator'
import IndicatorForm from './form'
import { parseTime } from '@/utils/index'

export default {
  name: 'IndicatorManagement',
  components: {
    IndicatorForm
  },
  data() {
    return {
      loading: false,
      searchForm: {
        indicatorName: '',
        dimension: '',
        nature: ''
      },
      tableData: [],
      selectedRows: [],
      page: 1,
      size: 10,
      total: 0,
      formVisible: false,
      formTitle: '新增指标',
      currentRow: null,
      weightsVisible: false,
      weightsSubmitting: false,
      indicatorsList: []
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    parseTime,
    getDimensionTagType(dimension) {
      const map = {
        'SAFETY': 'danger',
        'STABILITY': 'primary',
        'PRACTICALITY': 'success',
        'USABILITY': 'warning',
        'INTELLIGENCE': 'info'
      }
      return map[dimension] || ''
    },
    getDimensionName(dimension) {
      const map = {
        'SAFETY': '安全维度',
        'STABILITY': '稳定维度',
        'PRACTICALITY': '实用维度',
        'USABILITY': '好用维度',
        'INTELLIGENCE': '智能维度'
      }
      return map[dimension] || dimension
    },
    async fetchData() {
      this.loading = true
      try {
        const params = {
          page: this.page,
          size: this.size,
          ...this.searchForm
        }
        const res = await getIndicatorList(params)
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
        indicatorName: '',
        dimension: '',
        nature: ''
      }
      this.handleSearch()
    },
    handleCreate() {
      this.formTitle = '新增指标'
      this.currentRow = null
      this.formVisible = true
    },
    async handleBatchUpdateWeights() {
      try {
        const res = await getIndicatorsByDimension()
        if (res.code === 200) {
          this.indicatorsList = res.data || []
          this.weightsVisible = true
        } else {
          this.$message.error(res.message || '获取指标列表失败')
        }
      } catch (error) {
        this.$message.error('获取指标列表失败')
      }
    },
    handleWeightChange() {
      // 权重变化时的处理
    },
    async handleWeightsSubmit() {
      const totalWeight = this.indicatorsList.reduce((sum, item) => {
        return sum + (item.weight || 0)
      }, 0)

      if (Math.abs(totalWeight - 1.0) > 0.01) {
        this.$message.error(`权重总和必须为1.0，当前为${totalWeight.toFixed(2)}`)
        return
      }

      this.weightsSubmitting = true
      try {
        const weights = this.indicatorsList.map(item => ({
          id: item.id,
          weight: item.weight
        }))
        const res = await updateIndicatorWeights(weights)
        if (res.code === 200) {
          this.$message.success('权重更新成功')
          this.handleWeightsClose()
          this.fetchData()
        } else {
          this.$message.error(res.message || '权重更新失败')
        }
      } catch (error) {
        this.$message.error('权重更新失败')
      } finally {
        this.weightsSubmitting = false
      }
    },
    handleWeightsClose() {
      this.weightsVisible = false
      this.indicatorsList = []
    },
    handleEdit(row) {
      this.formTitle = '编辑指标'
      this.currentRow = { ...row }
      this.formVisible = true
    },
    handleView(row) {
      this.$router.push({
        path: `/sys/indicator/detail/${row.id}`
      })
    },
    async handleDelete(row) {
      try {
        const res = await deleteIndicator(row.id)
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
        await this.$confirm('确定删除选中的指标吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        const ids = this.selectedRows.map(row => row.id)
        const res = await batchDeleteIndicators(ids)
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
