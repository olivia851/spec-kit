import md5 from 'js-md5'
export function openTab(title, link) {
  const hash = md5(link)
  this.$router.push({
    name: 'OuterLink',
    params: {
      link: hash
    }
  }, function(route) {
    route.meta.title = title
    route.meta.link = link
  })
}
