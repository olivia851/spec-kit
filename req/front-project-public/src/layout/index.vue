<template>
  <div :class="classObj" class="app-wrapper">
    <div v-if="device === 'mobile' && sidebar.opened" class="drawer-bg" @click="handleClickOutside" />
    <sidebar v-if="showMenu" class="sidebar-container" />
    <div
      ref="tagViews"
      :class="{
        hasTagsView: needTagsView,
        'main-container': true,
        'no-menu': !showMenu,
      }"
    >
      <div ref="fixedHeader" :class="{ 'fixed-header': fixedHeader }">
        <navbar :show-menu="showMenu" />
        <tags-view v-if="needTagsView" />
      </div>
      <app-main />
    </div>
  </div>
</template>

<script>
import { Navbar, Sidebar, AppMain, TagsView } from './components'
import ResizeMixin from './mixin/ResizeHandler'
import { mapState } from 'vuex'

export default {
  name: 'Layout',
  components: {
    Navbar,
    Sidebar,
    AppMain,
    TagsView
  },
  mixins: [ResizeMixin],
  data() {
    return {
      needTagsView: true,
      authorities: {},
      showMenu: true
    }
  },
  computed: {
    ...mapState({
      showSettings: state => state.settings.showSettings
    }),
    sidebar() {
      return this.$store.state.app.sidebar
    },
    device() {
      return this.$store.state.app.device
    },
    fixedHeader() {
      return this.$store.state.settings.fixedHeader
    },
    classObj() {
      return {
        hideSidebar: !this.sidebar.opened,
        openSidebar: this.sidebar.opened,
        withoutAnimation: this.sidebar.withoutAnimation,
        mobile: this.device === 'mobile'
      }
    }
  },
  mounted() {
    this.checkShowMenu()
    this.calcHeight()
    window.addEventListener('resize', this.calcHeight)
  },
  destroyed: function() {
    window.removeEventListener('resize', this.calcHeight)
  },
  methods: {
    calcHeight: function() {
      if (this.$store.state.settings.fixedHeader && this.$refs.fixedHeader) {
        document
          .querySelector('.app-main')
          .style.setProperty('min-height', 'calc(100vh - ' + this.$refs.fixedHeader.offsetHeight + 'px);')
        document
          .querySelector('.fixed-header+.app-main')
          .style.setProperty('padding-top', this.$refs.fixedHeader.offsetHeight + 'px')
      }
    },
    checkShowMenu: async function() {
      this.authorities = this.$store
        ? this.$store.getters.authorities
        : await this.$store.dispatch('user/getAuthorities')
      const sysConfig =
        this.$store.getters.effectiveSysConfig.length === 0
          ? await this.$store.dispatch('sysConfig/getEffectiveSysConfig')
          : this.$store.getters.effectiveSysConfig
      const showMenuConf = sysConfig.find(e => e.code === 'open_show_menu_permission')
      const showMenuConfValue = showMenuConf ? showMenuConf.value : 'false'
      this.showMenu =
        showMenuConfValue === 'false' ||
        (Object.keys(this.authorities).length > 0 &&
          (this.authorities.currentRoles.includes('ADMIN') ||
            this.authorities.authorities.includes('show:menu:permission')))
    },
    handleClickOutside() {
      this.$store.dispatch('app/closeSideBar', { withoutAnimation: false })
    }
  }
}
</script>

<style lang="scss" scoped>
@import '~@/styles/mixin.scss';
@import '~@/styles/variables.module.scss';

.hasTagsView {
  .app-main {
    /* 84 = navbar + tags-view = 50 + 34 */
    min-height: calc(100vh - 71px);
  }
  .fixed-header + .app-main {
    padding-top: 71px;
  }
}

.app-wrapper {
  @include clearfix;
  position: relative;
  height: 100%;
  width: 100%;
  &.mobile.openSidebar {
    position: fixed;
    top: 0;
  }
}
.drawer-bg {
  background: #000;
  opacity: 0.3;
  width: 100%;
  top: 0;
  height: 100%;
  position: absolute;
  z-index: 999;
}

.fixed-header {
  position: fixed;
  top: 0;
  right: 0;
  z-index: 9;
  width: calc(100% - #{$sideBarWidth});
  transition: width 0.28s;
}

.hideSidebar .fixed-header {
  width: calc(100% - 54px);
}

.mobile .fixed-header {
  width: 100%;
}
.no-menu {
  margin-left: 0 !important;
}
.no-menu .fixed-header {
  width: 100%;
}
</style>
