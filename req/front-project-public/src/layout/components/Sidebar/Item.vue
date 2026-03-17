<script>
export default {
  name: 'MenuItem',
  functional: true,
  ref: 'MenuItemRef',
  props: {
    icon: {
      type: String,
      default: ''
    },
    title: {
      type: String,
      default: ''
    }
  },
  render(h, context) {
    function checkSpanWidth() {
      if (context.parent.$refs['titleSpan']) {
        context.parent.disableToolTip =
          context.parent.$refs.titleSpan.scrollWidth === context.parent.$refs.titleSpan.offsetWidth
      }
    }
    const { icon, title } = context.props
    const vnodes = []
    const iconList = [icon, 'beauty']
    if (icon) {
      if (icon.indexOf('ic-hr-logo-l') > -1) {
        const imgSrc = require('@/assets/ic-logo-rw-wb.png')
        vnodes.push(
          <div class='logo-img'>
            {' '}
            <img src={imgSrc} />{' '}
          </div>
        )
      } else {
        vnodes.push(<i class={iconList} />)
      }
    }
    if (title) {
      vnodes.push(
        <el-tooltip
          slot='title'
          open-delay={500}
          popper-class='common-cus-popper'
          disabled={context.parent.disableToolTip}
          content={title}
          enterable={false}
        >
          {' '}
          <span ref='titleSpan' onMouseenter={checkSpanWidth}>
            {title}
          </span>{' '}
        </el-tooltip>
      )
    }
    return vnodes
  }
}
</script>
<style scoped>
.beauty {
  margin-right: 10px;
}
.el-menu-item .ic-hr-logo-l {
  color: #f13632;
  font-size: 20px;
}
.el-submenu__title span {
  vertical-align: middle;
  overflow: hidden;
  width: calc(100% - 45px);
  display: inline-block;
  text-overflow: ellipsis;
}
.logo-img {
  text-align: center;
}
.logo-img img {
  height: 26px;
  margin-bottom: 5px;
}
</style>
<style>
li.el-menu-item.logo {
  line-height: 0 !important;
  height: auto !important;
}
</style>
