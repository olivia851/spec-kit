<template>
  <div>
    <common-search-form button-one-line @reset-callback="resetForm" @query-callback="queryTable">
      <template #searchFormSlot>
        <el-form :model="formModel" inline label-width="75px">
          <el-form-item label="条件1">
            <el-input />
          </el-form-item>
          <el-form-item label="条件2">
            <el-input />
          </el-form-item>
          <el-form-item label="条件3">
            <el-input />
          </el-form-item>
          <el-form-item label="条件4">
            <el-input />
          </el-form-item>
          <el-form-item label="条件5">
            <el-input />
          </el-form-item>
        </el-form>
      </template>
    </common-search-form>
    <common-title title="测试表格组件" />
    <div class="test-table-page">
      <common-table
        :data="tableData"
        :total="totalElements"
        :column-list="jobTableColumn"
        height="200px"
        @handle-button="removeRow"
        @query-table-list="queryTable"
      />
    </div>
  </div>
</template>
<script>
import { getUserJobTable } from '@/api/table.js'
export default {
  data: function() {
    return {
      formModel: {},
      tableData: [],
      totalElements: 0,
      jobTableColumn: [
        {
          label: '工作内容',
          prop: 'jobContent',
          headerAlign: 'left',
          align: 'left'
        },
        {
          label: '工作日期',
          prop: 'jobDate',
          width: '150'
        },
        {
          label: '状态',
          prop: 'status',
          width: '100',
          render: function(row) {
            const oprateName = row.stopUsing ? '停用' : '启用'
            return oprateName
          }
        },
        {
          label: '操作',
          width: '120',
          operations: [
            {
              label: '删除',
              methodName: 'removeRow'
            }
          ]
        }
      ]
    }
  },
  methods: {
    resetForm: function() {
      this.formModel = {}
      this.queryTable()
    },
    removeRow: function(row) {
      console.info(row)
    },
    queryTable: function(pageParam) {
      if (pageParam) {
        pageParam = { page: pageParam.page - 1, size: pageParam.size }
      } else {
        pageParam = { page: 0, size: 20 }
      }
      getUserJobTable(pageParam).then(res => {
        this.totalElements = parseInt(res.data.totalElements)
        this.tableData = res.data.content
      })
    }
  }
}
</script>
