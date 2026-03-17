<template>
  <div>
    <common-title title="业务组件——机构人员选择器" />
    <user-org-selector-group
      ref="userOrgSelector"
      :variable-list.sync="varList"
      :selector-list="userOrgSelectorList"
      :each-variable="true"
      :one-variable="true"
      :column="2"
      label-width="160px"
    />
    <div class="dialog-button">
      <common-button @click="validateButton">按钮操作校验选人工具</common-button>
    </div>

    <common-title title="业务组件——反馈列表" />
    <discussion-list
      ref="discussionList"
      :editable="true"
      :approve-list="discussionList"
      :fallback-file-column="3"
      download-url="/aaa"
      :approve-file-column="3"
    />
    <div class="dialog-button">
      <common-button @click="getFormFileInfo">获取文件列表</common-button>
    </div>

    <common-title title="业务组件——获取角色下机构/用户" />
    <role-user-org-selector
      ref="roleOrgUserSelector"
      :selector-list="selectorList"
      :variable-list.sync="roleSelectorVar"
      :column="3"
    />
    <div class="dialog-button">
      <common-button @click="validateRoleSelector">按钮操作校验角色机构/用户选择器</common-button>
    </div>

    <transfer-detail-step :transfer-list="transferList">
      <template #transferSlot="scope">
        <div v-if="!scope.transfer.endTime">
          <el-form class="radio-row" :model="commentForm">
            <el-form-item
              label="是否同意"
              prop="isAgree"
              :rules="[
                {
                  required: true,
                  message: '请选择是否同意',
                  trigger: 'change',
                },
              ]"
            >
              <el-radio-group v-model="commentForm.isAgree">
                <el-radio :label="true">是</el-radio>
                <el-radio :label="false">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-form>
        </div>
      </template>
    </transfer-detail-step>
  </div>
</template>
<script>
// import TestUserSelector from './TestUserSelector.vue'
export default {
  // components: { TestUserSelector },
  data: function() {
    return {
      commentForm: {},
      transferList: [
        {
          taskId: '7165219',
          taskName: '制单（与申请人同机构）',
          operator: 'ceshi@chamc.com.cn@27640',
          userName: '测试1',
          taskStatusName: 'WD01',
          activityId: 'zhidan',
          startTime: '2020-12-28 10:46:01',
          endTime: '2020-12-28 10:46:01',
          // 'comment': '测试表单提交',
          operateCode: 'COMPLETED',
          operateName: '下一步',
          sysAttachmentEntities: [],
          instanceId: '7165206',
          superProcessInstanceId: null
        },
        {
          taskId: '7165223',
          taskName: '候选用户节点催办',
          operator: 'ceshi@chamc.com.cn@27640',
          userName: '测试1',
          taskStatusName: 'WD01',
          activityId: 'houxuanyonghu',
          startTime: '2020-12-28 10:46:01',
          endTime: '2020-12-28 11:02:49',
          comment: '是否同意立项：同意\naa',
          operateCode: 'COMPLETED',
          operateName: '下一步',
          sysAttachmentEntities: [],
          instanceId: '7165206',
          superProcessInstanceId: null
        },
        {
          taskId: '7164431',
          taskName: '处理人变量',
          operator: 'ceshi@chamc.com.cn@27640',
          userName: '测试1',
          taskStatusName: 'WD01',
          activityId: 'houxuanjuese',
          startTime: '2020-12-28 11:02:49',
          endTime: '2020-12-28 16:12:12',
          comment: '同意',
          operateCode: 'COMPLETED',
          operateName: '下一步',
          sysAttachmentEntities: [
            {
              id: '352485668765614688',
              businessNum: '352403572751647328',
              moduleName: 'file_workflow',
              functionName: 'Workflow',
              filePath: 'test-jsj/352485668141711968.docx',
              name: '方案审查功能实现要点分析.docx',
              size: '31286',
              type: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
              lastModifiedDate: null,
              remoteStoreFlag: '1',
              docStoreId: '2',
              creator: 'ceshi@chamc.com.cn@27640',
              creatorName: '测试1',
              gmtCreate: '2020-12-28 12:00:00',
              modifier: 'ceshi@chamc.com.cn@27640',
              gmtModified: '2020-12-28 12:00:00',
              isTempFile: null,
              activityId: null,
              activityName: null,
              taskId: '7164431',
              replacedId: null,
              status: null,
              new: false
            }
          ],
          instanceId: '7165206',
          superProcessInstanceId: null
        },
        {
          taskId: '7168569',
          taskName: '候选用户变量+指定机构',
          operator: null,
          userName: '测试2',
          taskStatusName: 'WD02',
          activityId: 'node1',
          startTime: '2020-12-28 16:12:12',
          endTime: null,
          comment: null,
          operateCode: null,
          operateName: null,
          sysAttachmentEntities: [],
          instanceId: '7165206',
          superProcessInstanceId: null
        }
      ],
      varList: [],
      userOrgSelectorList: [
        {
          code: 'lawApprove',
          label: '法律审查部门负责人',
          selectType: 'user',
          multiType: 'single',
          selectTip: null,
          placeholder: '请选择法律审查部门负责人',
          defaultValues: [
            {
              account: 'ceshi@chamc.com.cn@27640',
              name: '测试1',
              orgCode: 'ORG100002274',
              orgNamePath: '中国华融|子公司|华融科技|软件开发二部',
              selectorDeptName: '法律审查部',
              order: 0
            }
          ],
          required: true,
          errorMessage: '请选择法律审查部门负责人'
        },
        {
          code: 'busiApproveLeader',
          label: '业务审查部门负责人',
          selectType: 'user',
          multiType: 'single',
          selectTip: null,
          placeholder: '请选择业务审查部门负责人',
          defaultValues: [],
          required: true
        },
        {
          code: 'otherDeptApprove',
          label: '其他审查部门负责人',
          selectType: 'user',
          multiType: 'multi',
          selectTip: '(注：如不需要其他部门会审，则不需要选择此项中的办理人员)',
          placeholder: '请选择其他审查部门负责人',
          defaultValues: [],
          required: false
        }
      ],
      discussionList: [
        {
          label: '法律审查部门',
          infos: [
            {
              id: '351289158048727648',
              instanceId: '7160795',
              approveTaskId: '7160862',
              approveActivityId: 'unionApprove',
              deptName: '法律审查部门',
              approveUser: {
                gmtCreate: '2020-09-21T22:12:59.000+0000',
                createUser: '1',
                gmtUpdate: '2020-09-21T22:12:59.000+0000',
                updateUser: '1',
                id: '317304040972141152',
                account: 'ceshi3@chamc.com.cn@27638',
                name: '测试3',
                email: 'ceshi3@chamc.com.cn',
                domainAccount: 'ceshi3',
                accountNameWithDomain: 'chamc\\ceshi3',
                domainAcco: true,
                mobile: '',
                homePhone: '',
                officePhone: '',
                status: '1',
                new: false
              },
              // approveMessage: '需要反馈',
              approveTime: '2020-12-25 08:57:42',
              order: '0',
              approveAttachment: [
                {
                  id: '352485668765614688',
                  businessNum: '352403572751647328',
                  moduleName: 'approveback-7160862-ceshi3@chamc.com.cn@27638',
                  functionName: 'Workflow',
                  filePath: 'test-jsj/352485668141711968.docx',
                  name: 'XXXXXXX方案审查功能实现要点分析.docx',
                  size: '31286',
                  type: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
                  lastModifiedDate: null,
                  remoteStoreFlag: '1',
                  docStoreId: '2',
                  creator: 'ceshi@chamc.com.cn@27640',
                  creatorName: '测试1',
                  gmtCreate: '2020-12-28 12:00:00',
                  modifier: 'ceshi@chamc.com.cn@27640',
                  gmtModified: '2020-12-28 12:00:00',
                  isTempFile: null,
                  activityId: null,
                  activityName: null,
                  taskId: '7164431',
                  replacedId: null,
                  status: null,
                  new: false
                },
                {
                  id: '352485668765614688',
                  businessNum: '352403572751647328',
                  moduleName: 'fallback',
                  functionName: 'Workflow',
                  filePath: 'test-jsj/352485668141711968.docx',
                  name: 'CCCCCCC方案审查功能实现要点分析.docx',
                  size: '31286',
                  type: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
                  lastModifiedDate: null,
                  remoteStoreFlag: '1',
                  docStoreId: '2',
                  creator: 'ceshi@chamc.com.cn@27640',
                  creatorName: '测试1',
                  gmtCreate: '2020-12-28 12:00:00',
                  modifier: 'ceshi@chamc.com.cn@27640',
                  gmtModified: '2020-12-28 12:00:00',
                  isTempFile: null,
                  activityId: null,
                  activityName: null,
                  taskId: '7164431',
                  replacedId: null,
                  status: null,
                  new: false
                }
              ],
              fallbackMessage: '反馈信息',
              fallbackTime: '2020-12-28 08:55:32',
              fallbackUser: {
                gmtCreate: '2020-09-21T22:12:59.000+0000',
                createUser: '1',
                gmtUpdate: '2020-09-21T22:12:59.000+0000',
                updateUser: '1',
                id: '317304040972141152',
                account: 'ceshi@chamc.com.cn@27640',
                name: '测试1',
                email: 'ceshi1@chamc.com.cn',
                domainAccount: 'ceshi1',
                accountNameWithDomain: 'chamc\\ceshi1',
                domainAcco: true,
                mobile: '',
                homePhone: '',
                officePhone: '',
                status: '1',
                new: false
              },
              fallbackTaskId: '5254845',
              fallbackActivityId: 'nextActivity',
              fallbackAttachment: [
                {
                  id: '352485668765614688',
                  businessNum: '352403572751647328',
                  moduleName: 'fallback-351289158048727648',
                  functionName: 'Workflow',
                  filePath: 'test-jsj/352485668141711968.docx',
                  name: '方案审查功能实现要点分析.docx',
                  size: '31286',
                  type: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
                  lastModifiedDate: null,
                  remoteStoreFlag: '1',
                  docStoreId: '2',
                  creator: 'ceshi@chamc.com.cn@27640',
                  creatorName: '测试1',
                  gmtCreate: '2020-12-28 12:00:00',
                  modifier: 'ceshi@chamc.com.cn@27640',
                  gmtModified: '2020-12-28 12:00:00',
                  isTempFile: null,
                  activityId: null,
                  activityName: null,
                  taskId: '7164431',
                  replacedId: null,
                  status: null,
                  new: false
                },
                {
                  id: '352485668765614688',
                  businessNum: '352403572751647328',
                  moduleName: 'fallback',
                  functionName: 'Workflow',
                  filePath: 'test-jsj/352485668141711968.docx',
                  name: 'AAAAAA方案审查功能实现要点分析.docx',
                  size: '31286',
                  type: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
                  lastModifiedDate: null,
                  remoteStoreFlag: '1',
                  docStoreId: '2',
                  creator: 'ceshi@chamc.com.cn@27640',
                  creatorName: '测试1',
                  gmtCreate: '2020-12-28 12:00:00',
                  modifier: 'ceshi@chamc.com.cn@27640',
                  gmtModified: '2020-12-28 12:00:00',
                  isTempFile: null,
                  activityId: null,
                  activityName: null,
                  taskId: '7164431',
                  replacedId: null,
                  status: null,
                  new: false
                }
              ]
            }
          ]
        },
        {
          label: '其他审查部门',
          infos: [
            {
              id: '351289459354944096',
              instanceId: '7160795',
              approveTaskId: '7160870',
              approveActivityId: 'unionApprove',
              deptName: '其他审查部门',
              approveUser: {
                gmtCreate: '2020-09-21T22:12:59.000+0000',
                createUser: '1',
                gmtUpdate: '2020-09-21T22:12:59.000+0000',
                updateUser: '1',
                id: '317304043421614692',
                account: 'ceshi4@chamc.com.cn@25032',
                name: '测试4',
                email: 'ceshi4@chamc.com.cn',
                domainAccount: 'ceshi4',
                accountNameWithDomain: 'chamc\\ceshi4',
                domainAcco: true,
                mobile: '',
                homePhone: '',
                roomNo: '1709',
                officePhone: '',
                officeShortPhone: '6596',
                status: '1',
                new: false
              },
              // approveMessage: '需要反馈',
              approveTime: '2020-12-25 08:58:54',
              order: '2',
              approveAttachment: []
            }
          ]
        }
      ],
      selectorList: [
        {
          code: 'counterSignDept',
          label: '会商部门',
          selectType: 'org',
          multiType: 'multi',
          selectTip: null,
          placeholder: '请选择会商部门',
          defaultValues: [],
          required: true,
          roleCode: 'ADMIN'
        },
        {
          code: 'decisionMarkingUsers',
          label: '决策委员',
          selectType: 'user',
          multiType: 'multi',
          selectTip: null,
          placeholder: '请选择决策委员',
          defaultValues: [],
          required: true,
          roleCode: 'normal_user'
        },
        {
          code: 'decisionDept',
          label: '决策部门',
          selectType: 'org',
          multiType: 'multi',
          selectTip: null,
          placeholder: '请选择决策部门',
          defaultValues: [],
          required: true,
          roleCode: 'normal_user'
        }
      ],
      roleSelectorVar: []
    }
  },
  methods: {
    validateButton: function() {
      const isValid = this.$refs.userOrgSelector.validateForm()
      console.info(isValid)
      console.info(this.varList)
    },
    getFormFileInfo: function() {
      const formData = new FormData()
      this.$refs.discussionList.setUploadInfo(formData, { activityId: 'aaaa', name: '节点1' }, '1211132')
      console.info(formData)
    },
    validateRoleSelector: function() {
      const isValid = this.$refs.roleOrgUserSelector.validateForm()
      console.info(isValid)
      if (isValid) {
        console.info(this.roleSelectorVar)
      }
    }
  }
}
</script>
<style lang="scss" scoped>
.fallback-approve {
  padding: 15px;
}
</style>
