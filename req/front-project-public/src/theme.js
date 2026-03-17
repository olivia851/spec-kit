const version = require('element-ui/package.json').version // element-ui version from node_modules
const ORIGINAL_THEME = '#409EFF' // default color

const themeData = {
  chalk: '',
  theme: ''
}

export function getChamcTheme(val) {
  const tintColor = (color, tint) => {
    let red = parseInt(color.slice(0, 2), 16)
    let green = parseInt(color.slice(2, 4), 16)
    let blue = parseInt(color.slice(4, 6), 16)

    if (tint === 0) { // when primary color is in its rgb space
      return [red, green, blue].join(',')
    } else {
      red += Math.round(tint * (255 - red))
      green += Math.round(tint * (255 - green))
      blue += Math.round(tint * (255 - blue))

      red = red.toString(16)
      green = green.toString(16)
      blue = blue.toString(16)

      return `#${red}${green}${blue}`
    }
  }
  const tint = tintColor(val.replace('#', ''), 0.1)
  const chamcTheme = `.bg-color-blue{background:${val}!important;}.color-blue{color:${val}!important;}.chamc-color-primary{color:${val}!important;}.title-bar{border-left: 4px solid ${val}!important;}.right-button i.el-input__icon,.title-right-content,a:hover,a:focus,.tags-view-item:not(.active):hover{color: ${val}!important;}.el-pagination.is-background .el-pager li:not(.disabled).active { background-color: ${val}!important;}.tags-view-item:not(.active) .el-icon-close:hover{background: ${val}!important;}li.el-menu-item.is-active:not(.logo) {background-color: ${val}!important;}.el-menu-item:hover:not(.logo):not(.is-active) {background: ${tint}!important;color:#fff!important;}.el-menu-item:hover i:not(.ic-hr-logo-l){color:#fff!important}`
  return chamcTheme
}
function updateStyle(style, oldCluster, newCluster) {
  let newStyle = style
  oldCluster.forEach((color, index) => {
    newStyle = newStyle.replace(new RegExp(color, 'ig'), newCluster[index])
  })
  return newStyle
}

function getCSSString(url, variable) {
  return new Promise(resolve => {
    const xhr = new XMLHttpRequest()
    xhr.onreadystatechange = () => {
      if (xhr.readyState === 4 && xhr.status === 200) {
        themeData[variable] = xhr.responseText.replace(/@font-face{[^}]+}/, '')
        resolve()
      }
    }
    xhr.open('GET', url)
    xhr.send()
  })
}
function getThemeCluster(theme) {
  const tintColor = (color, tint) => {
    let red = parseInt(color.slice(0, 2), 16)
    let green = parseInt(color.slice(2, 4), 16)
    let blue = parseInt(color.slice(4, 6), 16)

    if (tint === 0) { // when primary color is in its rgb space
      return [red, green, blue].join(',')
    } else {
      red += Math.round(tint * (255 - red))
      green += Math.round(tint * (255 - green))
      blue += Math.round(tint * (255 - blue))

      red = red.toString(16)
      green = green.toString(16)
      blue = blue.toString(16)

      return `#${red}${green}${blue}`
    }
  }

  const shadeColor = (color, shade) => {
    let red = parseInt(color.slice(0, 2), 16)
    let green = parseInt(color.slice(2, 4), 16)
    let blue = parseInt(color.slice(4, 6), 16)

    red = Math.round((1 - shade) * red)
    green = Math.round((1 - shade) * green)
    blue = Math.round((1 - shade) * blue)

    red = red.toString(16)
    green = green.toString(16)
    blue = blue.toString(16)

    return `#${red}${green}${blue}`
  }

  const clusters = [theme]
  for (let i = 0; i <= 9; i++) {
    clusters.push(tintColor(theme, Number((i / 10).toFixed(2))))
  }
  clusters.push(shadeColor(theme, 0.1))
  return clusters
}

export async function theme(val) {
  if (typeof val !== 'string') return
  const themeCluster = getThemeCluster(val.replace('#', ''))

  const setStyle = (id, newStyle) => {
    let styleTag = document.getElementById(id)
    if (!styleTag) {
      styleTag = document.createElement('style')
      styleTag.setAttribute('id', id)
      document.head.appendChild(styleTag)
    }
    styleTag.innerText = newStyle
  }
  const chamcStyle = getChamcTheme(val)
  setStyle('chamcStyle', chamcStyle)

  const getHandler = (variable, id) => {
    return () => {
      const originalCluster = getThemeCluster(ORIGINAL_THEME.replace('#', ''))
      const newStyle = updateStyle(themeData[variable], originalCluster, themeCluster)
      setStyle(id, newStyle)
    }
  }

  const url = process.env.VUE_APP_PUBLIC_PATH + `/element-ui@${version}/index.css`
  await getCSSString(url, 'chalk')

  const chalkHandler = getHandler('chalk', 'chalk-style')

  chalkHandler()
}

