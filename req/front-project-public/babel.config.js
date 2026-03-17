module.exports = {
  presets: [
    '@vue/app',
    [
      '@babel/preset-env',
      {
        corejs: '3',
        useBuiltIns: 'entry',
        modules: false
      }
    ]
  ],
  sourceType: 'unambiguous'
}
