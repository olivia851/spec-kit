<template>
  <div class="dashboard-container">
    <!-- 首页 模板1-->
    <div class="left-container">
      <div class="top-content">
        <MyAttention v-if="workflowAuthority" @more-action="moreAction" />
      </div>
      <div class="bottom-content">
        <HomepageTaskList v-if="workflowAuthority" @more-action="moreAction" />
      </div>
      <div class="bottom-content">
        <HomepageNewsList @more-action="moreAction" />
      </div>
    </div>
    <div class="right-container">
      <div class="top-content">
        <EntryManagement :action-info="entryActionInfo" @more-action="moreAction" @handleEntry="handleEntry" />
      </div>
      <div class="bottom-content">
        <HomepageJobTable @more-action="moreAction" />
      </div>
      <div class="bottom-content">
        <HomepageNoticeList @more-action="viewNotice" />
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import request from '@/utils/request'

export default {
  name: 'Dashboard',
  data: function() {
    return {
      entryActionInfo: [
        {
          actionName: '配置',
          actionUrl: 'user'
        }
      ],
      // newsAuthority: false,
      // noticeAuthority: false,
      // jobAuthority: false,
      workflowAuthority: false
      // entryAuthority: false
    }
  },
  computed: {
    ...mapGetters(['name', 'roles', 'authorities'])
  },
  created: function() {
    // this.noticeAuthority = this.authorities.authorities.includes('notice', 0)
    // this.newsAuthority = this.authorities.authorities.includes('news', 0)
    // this.jobAuthority = this.authorities.authorities.includes('sys:job:manage', 0)
    // this.entryAuthority = this.authorities.authorities.includes('entry:manage:permission', 0)
    this.getWorkflowTenant()
  },
  methods: {
    moreAction: function(url) {
      this.$router.push({ name: url })
    },
    viewNotice(url) {
      if (typeof url === 'object' && url && url.id) {
        this.$router.push({ name: 'NoticeDetail', params: { id: url.id }})
      } else {
        this.$router.push({ name: 'Notice' })
      }
    },
    handleEntry(entry) {
      this.$router.push({ name: entry.routeName })
    },
    // 判断是否引入了工作流
    getWorkflowTenant: function() {
      request({
        url: '/common/system/property/tenant',
        method: 'get'
      }).then(res => {
        if (res.data) {
          this.workflowAuthority = this.authorities.authorities.includes('workflow', 0)
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
@import '~@/styles/variables.module.scss';
.dashboard {
  &-container {
    padding: 5px 10px;
    display: flex;
    justify-content: space-around;
  }
}
.dashboard-container {
  .left-container {
    background: $chamcBgColor;
    flex: 3;
    .bottom-content:first-child {
      margin-top: 0;
    }
    .bottom-content {
      margin-top: 10px;
    }
  }
  .right-container {
    margin-left: 10px;
    background: $chamcBgColor;
    flex: 2;
    .bottom-content {
      margin-top: 10px;
      background: #ffffff;
    }
  }
  div:first-child {
    margin-top: 0;
  }
}
</style>
