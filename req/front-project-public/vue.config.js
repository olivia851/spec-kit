'use strict'
const path = require('path')
const defaultSettings = require('./src/settings.js')

const NodePolyfillPlugin = require('node-polyfill-webpack-plugin')
function resolve(dir) {
  return path.join(__dirname, dir)
}

const name = defaultSettings.title || ' ' // page title

// If your port is set to 80,
// use administrator privileges to execute the command line.
// For example, Mac: sudo npm run
// You can change the port by the following methods:
// port = 8081 npm run dev OR npm run dev --port = 8081
const port = process.env.port || process.env.npm_config_port || 8081 // dev port

// 解决【post】请求在【mock】和【后台请求】同时开启时不能发送的问题
var restream = function(proxyReq, req, res, options) {
  if (req.body) {
    const bodyData = JSON.stringify(req.body)
    // incase if content-type is application/x-www-form-urlencoded -> we need to change to application/json
    proxyReq.setHeader('Content-Type', 'application/json')
    proxyReq.setHeader('Content-Length', Buffer.byteLength(bodyData))
    // stream the content
    proxyReq.write(bodyData)
  }
}
// All configuration item explanations can be find in https://cli.vuejs.org/config/
module.exports = {
  /**
   * You will need to set publicPath if you plan to deploy your site under a sub path,
   * for example GitHub Pages. If you plan to deploy your site to https://foo.github.io/bar/,
   * then publicPath should be set to "/bar/".
   * In most cases please use '/' !!!
   * Detail: https://cli.vuejs.org/config/#publicpath
   */
  publicPath: process.env.VUE_APP_PUBLIC_PATH,
  outputDir: 'dev/platform',
  assetsDir: 'static',
  lintOnSave: process.env.NODE_ENV === 'development',
  productionSourceMap: false,
  devServer: {
    port: port,
    host: 'localhost',
    open: false,
    proxy: {
      // [process.env.VUE_APP_BASE_API + '/workFlow/*']: {
      //   target: `http://localhost:8081`,
      //   changeOrigin: true,
      //   pathRewrite: {
      //     ['^' + process.env.VUE_APP_BASE_API]: [process.env.VUE_APP_BASE_API]
      //   },
      //   onProxyReq: restream
      // },
      '/': {
        ws: false,
        target: process.env.VUE_APP_BACKGROUND_APPLICATION_URL,
        changeOrigin: true,
        // pathRewrite: {
        //   ['^' + process.env.VUE_APP_BASE_API]: [process.env.VUE_APP_BASE_API]
        // },
        onProxyReq: restream
      }
    }
    // onBeforeSetupMiddleware: require('./mock/mock-server')
  },
  configureWebpack: {
    // provide the app's title in webpack's name field, so that
    // it can be accessed in index.html to inject the correct title.
    name: name,
    resolve: {
      alias: {
        '@': resolve('src')
      }
    },
    plugins: [new NodePolyfillPlugin()],
    // 解决打包提示内存不足问题
    // 关闭 webpack 的性能提示
    // performance: {
    //   hints:false
    // },
    // 或者
    // 警告 webpack 的性能提示
    performance: {
      hints: 'warning',
      // 入口起点的最大体积
      maxEntrypointSize: 50000000,
      // 生成文件的最大体积
      maxAssetSize: 50000000,
      // 只给出 js 文件的性能提示
      assetFilter: function(assetFilename) {
        return assetFilename.endsWith('.js')
      }
    }
  },
  css: {
    loaderOptions: {
      sass: {
        additionalData: `@import "@/styles/variables.module.scss";`
      }
    }
  },
  chainWebpack(config) {
    config.plugins.delete('preload') // TODO: need test
    config.plugins.delete('prefetch') // TODO: need test
    // set svg-sprite-loader
    config.module.rule('svg').exclude.add(resolve('src/icons')).end()
    config.module
      .rule('icons')
      .test(/\.svg$/)
      .include.add(resolve('src/icons'))
      .end()
      .use('svg-sprite-loader')
      .loader('svg-sprite-loader')
      .options({
        symbolId: 'icon-[name]'
      })
      .end()

    // set preserveWhitespace
    config.module
      .rule('vue')
      .use('vue-loader')
      .loader('vue-loader')
      .tap(options => {
        options.compilerOptions.preserveWhitespace = true
        return options
      })
      .end()
    config.module
      .rule('js')
      .use('babel')
      .loader('babel-loader')
      .tap(options => {
        return options
      })
      .end()
    config.when(process.env.NODE_ENV !== 'development', config => {
      config.optimization.splitChunks({
        chunks: 'all',
        maxAsyncRequests: 10,
        maxInitialRequests: 20,
        name: false,
        cacheGroups: {
          libs: {
            name: 'chunk-libs',
            test: /[\\/]node_modules[\\/]/,
            priority: -10,
            chunks: 'initial' // only package third parties that are initially dependent
          },
          vue: {
            name: 'chunk-vue',
            test: /[\\/]node_modules[\\/]_?vue(.*)/,
            priority: 30,
            chunks: 'initial'
          },
          elementUI: {
            name: 'chunk-elementUI', // split elementUI into a single package
            priority: 30, // the weight needs to be larger than libs and app or it will be packaged into libs or app
            test: /[\\/]node_modules[\\/]_?element-ui(.*)/, // in order to adapt to cnpm
            chunks: 'all'
          },
          chamcWebModulesIndex: {
            name: 'chunk-chamcWebModules-index',
            priority: 20,
            test: /[\\/]node_modules[\\/]_?chamc-web-modules[\\/]lib[\\/]index.js/,
            chunks: 'initial'
          },
          chamcWebModulesCommon: {
            name: 'chunk-chamcWebModules-common',
            priority: 20,
            test: /[\\/]node_modules[\\/]_?chamc-web-modules[\\/]lib[\\/]modulesCommonJs.js/,
            chunks: 'initial'
          },
          chamcWebModulesToolsgen: {
            name: 'chunk-chamcWebModules-toolsgen',
            priority: 20,
            test: /[\\/]node_modules[\\/]_?chamc-web-modules[\\/]lib[\\/]tools-gen.js/,
            chunks: 'initial'
          },
          echarts: {
            name: 'chunk-echarts',
            priority: 30,
            test: /[\\/]node_modules[\\/]_?echarts(.*)/,
            chunks: 'initial'
          },
          lodash: {
            name: 'chunk-lodash',
            priority: 30,
            test: /[\\/]node_modules[\\/]_?lodash(.*)/,
            chunks: 'initial'
          },
          commons: {
            name: 'chunk-commons',
            test: resolve('src/components'), // can customize your rules
            minChunks: 3, //  minimum common number
            priority: -20,
            reuseExistingChunk: true
          }
        }
      })
      config.optimization.runtimeChunk('single')
    })
  }
}
