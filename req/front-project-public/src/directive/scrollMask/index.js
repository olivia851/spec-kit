function debounce(func, wait, immediate) {
  let timeout
  return function() {
    const context = this
    const args = arguments
    const later = function() {
      timeout = null
      if (!immediate) func.apply(context, args)
    }
    const callNow = immediate & !timeout
    clearTimeout(timeout)
    timeout = setTimeout(later, wait)
    if (callNow) func.apply(context, args)
  }
}
export default {
  inserted: function(el, binding) {
    const pinId = el.id
    if (!pinId) return
    const maskDiv = document.createElement('div')
    maskDiv.className = 'scrollMask'
    maskDiv.style.position = 'fixed'
    maskDiv.style.width = '100%'
    maskDiv.style.border = '5px solid red'
    maskDiv.style['z-index'] = '10'
    maskDiv.style.height = '100%'
    maskDiv.style.top = '70px'
    maskDiv.style.display = 'none'
    maskDiv.ref = 'mask'
    el && el.appendChild(maskDiv)
    const showMask = function() {
      const pin = document.getElementById(pinId)
      if (pin) {
        maskDiv.style.display = ''
        debounce(() => {
          maskDiv.style.display = 'none'
        }, 250)()
      }
    }
    window.addEventListener('scroll', showMask)
  },
  unbind: function(el) {
    window.removeEventListener('scroll', el.showMask)
  }
}
