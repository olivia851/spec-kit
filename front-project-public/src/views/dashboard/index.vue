<template>
  <div class="dashboard-container">
    <div>
      <HomepageMonitor @more-action="moreAction" />
    </div>
    <div class="column-parent">
      <div class="column-flex">
        <EntryManagement
          v-if="entryAuthority"
          :action-info="entryActionInfo"
          @more-action="moreAction"
          @handleEntry="handleEntry"
        />
      </div>
    </div>
    <div class="column-parent">
      <div class="column-flex flex-three">
        <HomepageVisitCount v-if="visitAuthority" @more-action="moreAction" />
      </div>
      <div class="column-flex flex-two">
        <HomepageJobTable v-if="jobAuthority" @more-action="moreAction" />
      </div>
    </div>

    <div class="column-parent">
      <div class="column-flex">
        <HomepageNoticeList v-if="noticeAuthority" @more-action="viewNotice" />
      </div>
      <div class="column-flex">
        <HomepageNewsList v-if="newsAuthority" @more-action="moreAction" />
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
export default {
  name: 'Dashboard',
  components: {},
  data: function() {
    return {
      entryActionInfo: [
        {
          actionName: '配置',
          actionUrl: 'user'
        },
        {
          actionName: '默认配置',
          actionUrl: 'default'
        }
      ],
      newsAuthority: false,
      noticeAuthority: false,
      jobAuthority: false,
      entryAuthority: false,
      visitAuthority: false
    }
  },
  computed: {
    ...mapGetters(['name', 'roles', 'authorities'])
  },
  created: function() {
    if (this.authorities.authorities.includes('ROLE_ADMIN', 0)) {
      this.noticeAuthority = true
      this.newsAuthority = true
      this.noticeAuthority = true
      this.entryAuthority = true
      this.jobAuthority = true
      this.visitAuthority = true
    } else {
      this.noticeAuthority = this.authorities.authorities.includes('notice', 0)
      this.newsAuthority = this.authorities.authorities.includes('news', 0)
      this.jobAuthority = this.authorities.authorities.includes('sys:job:manage', 0)
      this.entryAuthority = this.authorities.authorities.includes('entry:manage:permission', 0)
      this.visitAuthority = this.authorities.authorities.includes('sys:loginLog:list', 0)
    }
  },
  mounted: function() {},
  activated: function() {},
  deactivated: function() {},
  destroyed: function() {},
  methods: {
    moreAction: function(url) {
      this.$router.push({ name: url })
    },
    handleEntry(entry) {
      this.$router.push({ name: entry.routeName })
    },
    viewNotice(url) {
      if (typeof url === 'object' && url && url.id) {
        this.$router.push({ name: 'NoticeDetail', params: { id: url.id }})
      } else {
        this.$router.push({ name: 'Notice' })
      }
    }
  }
}
</script>

<style lang="scss" scoped>
@import '~@/styles/variables.module.scss';
.app-main {
  .dashboard {
    &-container {
      margin-top: -6px;
      padding: 0px 10px 5px 10px !important;
    }
  }
}
#myChart {
  padding: 10px;
}
.homePage-entrance {
  width: 100%;
}
</style>
