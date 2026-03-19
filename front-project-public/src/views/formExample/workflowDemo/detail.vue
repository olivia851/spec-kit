<template>
  <div>
    <common-title title="基本信息" />
    <el-form
      ref="workflowFormDemo"
      inline
      size="small"
      :model="workflowFormDemo"
      :rules="rulesWorkflowFormDemo"
      label-width="120px"
      class="inline-form workflow-form"
    >
      <el-row class="row-bg">
        <el-col :span="8">
          <el-form-item label="项目编号" prop="projectId">
            <el-input v-model="workflowFormDemo.projectId" placeholder="自动生成" disabled />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="项目名称" prop="projectName">
            <el-input v-model="workflowFormDemo.projectName" placeholder="请输入项目名称" :disabled="formDisabled" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="项目类型" prop="projectType">
            <el-select v-model="workflowFormDemo.projectType" placeholder="请选择项目类型" :disabled="formDisabled">
              <el-option v-for="item in projectStatus" :key="item.code" :label="item.name" :value="item.code" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row class="row-bg">
        <el-col :span="8">
          <el-form-item label="项目子类型" prop="projectSubType">
            <el-select
              v-model="workflowFormDemo.projectSubType"
              placeholder="请选择项目子类型"
              :disabled="formDisabled"
            >
              <el-option v-for="item in projectSubType" :key="item.code" :label="item.name" :value="item.code" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="所属行业" prop="vocation">
            <el-select v-model="workflowFormDemo.vocation" placeholder="请选择所属行业" :disabled="formDisabled">
              <el-option v-for="item in vocation" :key="item.code" :label="item.name" :value="item.code" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="项目所在地" prop="projectAddress">
            <el-input
              v-model="workflowFormDemo.projectAddress"
              placeholder="请输入项目所在地"
              :disabled="formDisabled"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row class="row-bg">
        <el-col :span="8">
          <el-form-item label="项目权限" prop="projectAuthority">
            <el-select
              v-model="workflowFormDemo.projectAuthority"
              placeholder="请选择项目权限"
              :disabled="formDisabled"
            >
              <el-option v-for="item in projectAuthority" :key="item.code" :label="item.name" :value="item.code" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="项目详细地址" prop="projectAddressDetail">
            <el-input
              v-model="workflowFormDemo.projectAddressDetail"
              placeholder="请输入项目详细地址"
              :disabled="formDisabled"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="邮编" prop="postalCode">
            <el-input v-model="workflowFormDemo.postalCode" placeholder="请输入邮编" :disabled="formDisabled" />
          </el-form-item>
        </el-col>
      </el-row>
      <div class="divide-line-10" />
      <common-title title="金额相关信息" />
      <el-row class="row-bg">
        <el-col :span="8">
          <el-form-item label="主办单位" prop="mainInst" :disabled="formDisabled">
            <!-- <OrgSelector :selected-org-code.sync="workflowFormDemo.mainInst" key-type="code" placeholder="请选择主办单位" /> -->
            <org-selector
              :level="2"
              key-type="code"
              :disabled="formDisabled"
              :selected-org-code.sync="workflowFormDemo.mainInst"
              placeholder="请选择用户公司部门"
            />
            <!-- <el-input v-model="workflowFormDemo.mainInst" placeholder="请选择主办单位" /> -->
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="涉及债转股企业" prop="debtFlag">
            <el-input v-model="workflowFormDemo.debtFlag" placeholder="请选择" :disabled="formDisabled" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="是否联合项目" prop="unionFlag">
            <el-radio-group v-model="workflowFormDemo.unionFlag" :disabled="formDisabled">
              <el-radio
                v-for="(item, index) in wetherFlag"
                :key="index"
                :value="item.value"
                :label="item.name"
              >{{ item.name }}
              </el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row class="row-bg">
        <el-col :span="8">
          <!-- <el-form-item label="后期管理单位" prop="manageInst">
            <OrgSelector :level="2" key-type="code" :disabled="formDisabled" :selected-org-code.sync="workflowFormDemo.manageInst" placeholder="请选择后期管理单位" />
          </el-form-item> -->
        </el-col>
        <el-col :span="8">
          <!-- <el-form-item label="所属部门" prop="manageDept">
            <OrgSelector :level="2" key-type="code" :disabled="formDisabled" :selected-org-code.sync="workflowFormDemo.manageDept" placeholder="请选择所属部门" />
          </el-form-item> -->
        </el-col>
        <el-col :span="8">
          <el-form-item label="项目币种" prop="currency" :disabled="formDisabled">
            <el-select v-model="workflowFormDemo.currency" placeholder="请选择项目币种" :disabled="formDisabled">
              <el-option v-for="item in currency" :key="item.code" :label="item.name" :value="item.code" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row class="row-bg">
        <el-col :span="8">
          <el-form-item label="项目规模（元）" prop="projectScale">
            <el-input v-model="workflowFormDemo.projectScale" placeholder="请填写项目规模" :disabled="formDisabled" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="项目期限（月）" prop="projectLimit">
            <el-input v-model="workflowFormDemo.projectLimit" placeholder="请填写项目期限" :disabled="formDisabled" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="投放时间" prop="projectPutDate">
            <el-date-picker
              v-model="workflowFormDemo.projectPutDate"
              type="date"
              placeholder="请填写投放时间"
              :disabled="formDisabled"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <el-row class="row-bg">
        <el-col :span="8" />
        <el-col :span="8">
          <el-form-item label="是否审批" prop="approveFlag">
            <el-radio-group v-model="workflowFormDemo.approveFlag" :disabled="editApprove">
              <el-radio
                v-for="(item, index) in wetherFlag"
                :key="index"
                :value="item.value"
                :label="item.name"
                @change="changeApprove"
              >{{ item.name }}
              </el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="管理人员" prop="projectManager">
            <el-checkbox-group
              v-if="workflowFormDemo.projectManager"
              v-model="workflowFormDemo.projectManager"
              :disabled="formDisabled"
            >
              <el-checkbox v-for="(item, index) in managers" :key="index" :value="item.code" :label="item.name" />
            </el-checkbox-group>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row class="row-bg">
        <el-col :span="8">
          <el-form-item label="级联组件" prop="cascadeName">
            <location-selector
              :value.sync="workflowFormDemo.cascadeName"
              :init-value="workflowFormDemo.cascadeName"
              :level="2"
              :disabled="formDisabled"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="跳步器组件" prop="sipnnerNum">
            <el-input-number
              v-model="workflowFormDemo.sipnnerNum"
              :min="1"
              :max="10"
              label="描述文字"
              :disabled="formDisabled"
              @change="sipnnerChange"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="项目描述" prop="projectDesc">
            <el-input v-model="workflowFormDemo.projectDesc" :disabled="formDisabled" />
          </el-form-item>
        </el-col>
      </el-row>

      <!-- <el-row class="row-bg">
        <el-col :span="12">
          <el-form-item label="穿梭框" prop="province">
            <el-transfer
              v-model="workflowFormDemo.province"
              filterable
              :filter-method="filterMethod"
              filter-placeholder="请输入城市拼音"
              :data="cities"
            />
          </el-form-item>
        </el-col>

        <el-col :span="12">
          <el-form-item label="字典穿梭框" prop="province">
            <el-transfer
              v-model="workflowFormDemo.province"
              filterable
              :filter-method="filterDict"
              filter-placeholder="请输入城市拼音"
              :data="vocationTransfer"
            />
          </el-form-item>
        </el-col>
      </el-row> -->
      <div class="divide-line-10" />
      <common-title title="上传附件" />
      <el-row class="row-bg">
        <CommonUploader
          ref="uploader"
          download-url="/business/demo/formDemo/attachmentDownload"
          upload-btn-text="上传文件"
          :editable="!formDisabled"
        />
      </el-row>
    </el-form>
    <div v-if="showSaveBtn || showCommitBtn" class="form-bottom-button button-group-right">
      <common-button v-if="showSaveBtn" type="reset" @click="resetForm">重置</common-button>
      <common-button v-if="showSaveBtn" @click="saveForm('workflowFormDemo')">保存</common-button>
      <common-button v-if="showCommitBtn" type="agree" @click="commitForm('')">提交</common-button>
      <common-button
        v-if="showSaveBtn"
        type="agree"
        @click="saveAndCommit('workflowFormDemo')"
      >保存并提交</common-button>
    </div>
    <start-workflow ref="process" :start-param="startParam" :form-data-param="formDataParam" />
  </div>
</template>

<script>
import request from '@/utils/request'
// import StartWorkflow from './StartProcess'
export default {
  name: 'WorkflowDemoManage',
  // components: {
  //   StartWorkflow
  // },
  props: {
    detail: {
      type: Object,
      default: () => {
        return {}
      }
    },
    pageType: {
      type: String,
      default: 'taskInfo'
    }
  },

  data: function() {
    // let id = 0
    const generateData = _ => {
      const data = []
      const cities = ['上海', '北京', '广州', '深圳', '南京', '西安', '成都']
      const pinyin = ['shanghai', 'beijing', 'guangzhou', 'shenzhen', 'nanjing', 'xian', 'chengdu']
      cities.forEach((city, index) => {
        data.push({
          label: city,
          key: index,
          pinyin: pinyin[index]
        })
      })
      return data
    }
    const self = this
    return {
      testArray: [],
      formDisabled: true,
      workflowFormDemo: {
        projectManager: [],
        mainInst: '',
        cascadeName: []
      },
      projectStatus: [],
      rulesWorkflowFormDemo: {
        projectName: [
          {
            required: true,
            message: '请输入项目编号',
            trigger: 'blur'
          }
        ],
        projectType: [
          {
            required: true,
            message: '请选择项目类型',
            trigger: 'change'
          }
        ],
        projectManager: [
          {
            required: true,
            message: '请选择管理人员',
            trigger: 'change'
          }
        ],
        sipnnerNum: [
          {
            required: true,
            message: '请选择跳步器',
            trigger: 'change'
          }
        ],
        projectPutDate: [
          {
            required: true,
            message: '请选择投放时间',
            trigger: 'change'
          }
        ],
        unionFlag: [
          {
            required: true,
            message: '请选择是否联合项目',
            trigger: 'change'
          }
        ]
      },
      projectSubType: [],
      allLeafDict: [],
      vocation: [],
      projectAuthority: [],
      wetherFlag: [],
      currency: [],
      managers: [
        {
          code: 'zhangsan',
          name: '张三'
        },
        {
          code: 'lisi',
          name: '李四'
        }
      ],
      taskInfoParams: {
        taskCommentRules: {
          comment: [{ required: false, message: '请填写审批意见', trigger: 'blur' }],
          files: [{ required: true, message: '请上传审批附件', trigger: 'blur' }]
        },
        showHistoryComment: true,
        showComment: true,
        showFiles: true
      },
      doneInfoParams: {
        showHistoryComment: true,
        showComment: true,
        showFiles: false,
        taskCommentRules: {
          comment: [{ required: true, message: '请填收回意见', trigger: 'blur' }]
        }
      },
      busiParam: {
        variableList: []
      },
      cities: generateData(),
      vocationTransfer: [],
      fileList: [],
      filterDict(query, item) {
        return item.label.indexOf(query) > -1
      },
      staProps: {
        label: 'name',
        value: 'code',
        lazy: true, // 设置lazyLoad，必须配合lazy：true
        checkStrictly: false,
        multiple: true,
        lazyLoad: self.getCascadeData
      },
      showCommitBtn: false, // 提交表单按钮,
      showSaveBtn: false,
      startParam: {},
      editApprove: true,
      formDataParam: new FormData()
    }
  },
  watch: {
    detail: {
      handler: function(newVal) {
        console.log('newVal is:' + JSON.stringify(newVal))
        if (newVal && newVal.processInstance) {
          if (newVal.activity && newVal.activity.id === 'next01') {
            this.editApprove = false
          }
          this.getDemoDetail(newVal.processInstance.businessKey)
          return
        }
      },
      immediate: true,
      deep: true
    }
  },
  created: function() {
    this.initDict()
    console.log('操作类型：' + this.$route)
    this.getDemoDetail(this.$route.params.formId)
    if (Object.keys(this.detail).length > 0) {
      this.formDisabled = true
    } else {
      this.formDisabled = this.$route.params.oper === 'view'
    }
  },
  mounted() {
    this.$emit('update:comment-type', 'table')
    this.$emit('update:form-name', this.$refs.workflowFormDemo)
    this.taskInfoParams['busiParam'] = this.busiParam
    this.doneInfoParams['busiParam'] = this.busiParam
    this.$emit('refresh', this.taskInfoParams)
    this.$emit('refreshDone', this.doneInfoParams)
  },
  methods: {
    handlerFileChange(file) {
      this.appendFile(file)
    },
    fileClickDispatcher(e) {
      const type = e.target.getAttribute('data-type')
      if (!type) return
      const fileId = e.target.parentElement.parentElement.getAttribute('data-uid')
      const file = this.$refs.upload.uploadFiles.find(item => item.uid + '' === fileId)
      if (type === 'download') {
        this.downloadFile(file)
      } else if (type === 'delete') {
        this.handleRemove(file)
        if (this.$refs.upload.uploadFiles.length) {
          for (let i = 0; i < this.$refs.upload.uploadFiles.length; i++) {
            if (this.$refs.upload.uploadFiles[i].uid + '' === fileId) {
              this.$refs.upload.uploadFiles.splice(i, 1)
              i--
            }
          }
        }
        e.target.parentElement.parentElement.remove()
      }
    },
    initDict: function() {
      this.allLeafDict = this.$store.getters.selectDict
      this.projectStatus = this.allLeafDict.project_status
      this.vocation = this.allLeafDict.vocation_type
      this.projectAuthority = this.allLeafDict.project_authority
      this.wetherFlag = this.allLeafDict.whether_flag
      this.currency = this.allLeafDict.currency_type
      this.initVocation()
    },
    initVocation: function() {
      const data = []
      this.vocation.forEach((item, index) => {
        data.push({
          label: item.name,
          key: item.code
        })
      })
      this.vocationTransfer = data
    },
    cascadeChange: function() {},
    sipnnerChange: function() {},
    submitUpload() {
      this.$refs.upload.submit()
    },
    // appendFile(file) {
    //   let str = `<li isOriginal="0" class="el-upload-list__item is-ready" data-uid=${file.uid || file.id}>
    //   <span class="el-upload-list__item-name"><i class="el-icon-document"></i><span class="file-name-span">${file.name}</span>`
    //   this.$route.params.oper !== 'view' && (str += `<span class="file-delete-btn" data-type="delete">删除</span>`)
    //   file.id && (str += '<span class="file-download-btn" data-type="download">下载</span>')
    //   str += '</span></li>'
    //   this.appendFile._tempNode = this.appendFile._tempNode || document.createElement('div')
    //   this.appendFile._tempNode.innerHTML = str
    //   this.$refs.upload.$el.querySelector('ul').appendChild(this.appendFile._tempNode.firstChild)
    // },
    handleRemove(file, fileList) {
      if (!file.id) return
      this.$refs.upload.deletedFiles = this.$refs.upload.deletedFiles || []
      this.$refs.upload.deletedFiles.push(file)
    },
    downloadFile(file) {
      const formData = new FormData()
      formData.append('filePath', file.filePath)
      formData.append('name', '')
      request({
        url: '/business/demo/formDemo/attachmentDownload',
        method: 'post',
        responseType: 'arraybuffer',
        data: formData
      }).then(res => {
        const data = res.data
        if ('msSaveOrOpenBlob' in navigator) {
          window.navigator.msSaveOrOpenBlob(new Blob([data]), file.name)
        } else {
          const url = window.URL.createObjectURL(new Blob([data]))
          const link = document.createElement('a')
          link.style.display = 'none'
          link.href = url
          link.setAttribute('download', file.name)
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link) // 下载完成移除元素
          window.URL.revokeObjectURL(url) // 释放掉blob对象
        }
      })
    },
    getPostData: function(form) {
      const formData = new FormData()
      // 为FormData对象设置表单相关信息
      formData['form'] = new Blob([JSON.stringify(form)], {
        type: 'application/json'
      })
      formData.append(
        'form',
        new Blob([JSON.stringify(form)], {
          type: 'application/json'
        })
      )
      // 调用附件上传组件提供的方法为FormData对象设置附件相关信息
      this.$refs.uploader.setUploadInfo(formData, true)
      return formData
    },
    saveAndCommit: function(formName) {
      this.workflowFormDemo.cascadeName = Array.isArray(this.workflowFormDemo.cascadeName)
        ? this.workflowFormDemo.cascadeName.map(item => item.code).join('-')
        : this.workflowFormDemo.cascadeName
      this.formDataParam = this.getPostData(this.workflowFormDemo) // 处理表单数据，传给子组件
      this.$refs[formName].validate(valid => {
        if (valid) {
          this.buildStartParam('', '/business/demo/formDemo/saveForm/startBmp') // 请注意这里的url，这是保存并发起流程的url
          this.$nextTick(() => {
            this.$refs.process.commitForm(this.startParam)
          })
        }
      })
    },
    // 将发起流程的参数构造提取出来，方便单独提交/保存并提交两种方法公用
    buildStartParam: function(businessKey, url) {
      this.startParam = {
        processKey: 'work_example',
        businessKey: businessKey,
        title: '工作流模块演示 【' + this.workflowFormDemo.projectName + '】',
        skipFirst: false,
        isFirst: true,
        comment: '测试表单提交',
        variables: [
          {
            name: 'isPass',
            type: 'String',
            value: 'WF02'
          }
        ],
        // signUsers: [
        //   ['ceshi@chamc.com.cn@25419', 'ceshi2@chamc.com.cn@27386'],
        //   'ceshi3@chamc.com.cn@27348'
        // ],
        // signOrgs: ['ORG100002274', 'ORG100002272'],
        startProcessUrl: url
      }
    },
    // 去掉以前的isCommit参数，该方法只负责保存表单
    saveForm: function(formName) {
      const self = this
      self.workflowFormDemo.cascadeName = Array.isArray(self.workflowFormDemo.cascadeName)
        ? self.workflowFormDemo.cascadeName.map(item => item.code).join('-')
        : self.workflowFormDemo.cascadeName
      this.$refs[formName].validate(valid => {
        if (valid) {
          request({
            url: '/business/demo/formDemo',
            method: 'post',
            data: this.getPostData(self.workflowFormDemo),
            timeout: 500000
          }).then(res => {
            self.$message({
              message: '保存成功',
              type: 'success'
            })
            self.$store.state.tagsView.visitedViews.pop()
            self.$router.back()
          })
        } else {
          console.log('error submit!!')
          return false
        }
      })
    },
    resetForm: function() {},
    getDemoDetail: function(formId) {
      const self = this
      if (formId !== '' && formId !== undefined) {
        request({
          method: 'get',
          url: '/business/demo/formDemo/' + formId
        })
          .then(res => {
            self.workflowFormDemo = res.data
            console.log(typeof self.workflowFormDemo.cascadeName)
            self.showCommitBtn = res.data.formStatus === 'FS01' && this.$route.params.oper === 'view'
            self.showSaveBtn = this.$route.params.oper === 'edit'
            self.$refs.uploader.setUploadFiles(res.data.uploadedFiles, true)
          })
          .catch(err => {
            console.log(err)
          })
      } else {
        self.showSaveBtn = true
      }
    },
    setUploadFiles: function(files) {
      files.forEach(item => {
        this.appendFile(item)
        this.$refs.upload.uploadFiles.push({
          name: item.name,
          size: item.size,
          status: 'ready',
          uid: item.id,
          id: item.id,
          filePath: item.filePath
        })
      })
    },
    getCascadeData(node, resolve) {
      const { data } = node
      let code = ''
      if (node.root) {
        code = 'test'
      } else {
        code = data.code
      }
      if (data && data.leaf === true) {
        // 判断是否有子节点，若没有则进入该判断（判断条件因个人需求不同而不同）
        console.log('data is:' + JSON.stringify(data))
        // this.$refs.cascader.dropDownVisible = false
        return resolve([])
      } else {
        resolve(this.allLeafDict[code])
        // request({
        //   method: 'get',
        //   url: '/sys/setting/dictTree/findByCodeOrParentId',
        //   params: {
        //     code: code
        //   }
        // }).then(res => {
        //   resolve(res.data)
        // })
      }
    },
    // 提交表单方法
    commitForm: function(formId) {
      const self = this
      const businessKey = formId === '' ? this.$route.params.formId : formId
      this.buildStartParam(businessKey, '/business/demo/formDemo/workflow/startBmp') // 请注意这里的url，这是发起流程的url，不负责保存表单
      this.$nextTick(function() {
        self.$refs.process.commitForm(self.startParam)
      })
    },
    changeApprove: function() {
      console.log('我被选中中')
      const param = {
        name: 'aaa',
        type: Boolean,
        ObjectValue: false
      }
      this.busiParam.variableList.push(param)
    },
    workflowAction: function(op) {
      return new Promise((resolve, reject) => {
        if (op.op === 'agree') {
          // 获取表单某一项值, 例如，当activityId是next01时，需要展示表单的某一个元素，获取值，并传递给工作流
          const param = {
            name: 'bbb',
            type: Boolean,
            ObjectValue: false
          }
          this.busiParam.variableList.push(param)
          // 若要修改busi-param必须手动触发
          this.$emit('update:busi-param', this.busiParam)
        }
        console.log('表单操作 op is:' + op.op)
        resolve(true)
      })
    }
  }
}
</script>

<style scoped>
.inline-form ::v-deep .el-form-item {
  width: 100%;
}
.inline-form ::v-deep .el-form-item__content {
  width: calc(100% - 120px);
}
.inline-form ::v-deep .el-form-item__content .el-select {
  width: 100%;
}
.inline-form ::v-deep .el-form-item__content .el-date-editor {
  width: 100%;
}
.inline-form ::v-deep .el-form-item__content .el-cascader {
  width: 100%;
}
.form-bottom-button {
  background: #ffffff;
  margin-top: 5px;
  padding: 5px;
}
.button-group-right {
  text-align: right;
}
.button-group-left {
  text-align: left;
}
.button-group-center {
  text-align: center;
}
.org-menu-list.el-select-dropdown.el-popper {
  width: 100%;
}
.upload-demo {
  margin-left: 20px;
  margin-bottom: 10px;
  width: 500px;
}
</style>
