import { check, loginError, loginSuccess, login, logout, getSSOUrl, csAjaxLogin, getCurrentUser, getCurrentUserInfo } from '@/api/user'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { resetRouter } from '@/router'
import { defaultUserAvatar } from '@/utils/image'

const getDefaultState = () => {
  return {
    token: getToken(),
    name: '',
    avatar: '',
    roles: [],
    orgPathName: '',
    userInfo: {},
    authorities: {}
  }
}

const state = getDefaultState()

const mutations = {
  RESET_STATE: (state) => {
    Object.assign(state, getDefaultState())
  },
  SET_TOKEN: (state, token) => {
    state.token = token
  },
  SET_NAME: (state, name) => {
    state.name = name
  },
  SET_AVATAR: (state, avatar) => {
    state.avatar = avatar
  },
  SET_ROLES: (state, roles) => {
    state.roles = roles
  },
  SET_ORGPATHNAME: (state, orgPathName) => {
    state.orgPathName = orgPathName
  },
  SET_USERINFO: (state, userInfo) => {
    state.userInfo = userInfo
  },
  SET_AUTHORITY: (state, authorities) => {
    state.authorities = authorities
  }
}

const actions = {
  ajaxLogin({ commit }, userInfo58914) {
    return new Promise((resolve, reject) => {
      csAjaxLogin(userInfo58914).then(response => {
        const { data } = response
        commit('SET_TOKEN', userInfo58914)
        setToken(userInfo58914)
        resolve(data)
      }).catch(error => {
        reject(error)
      })
    })
  },
  getSSOUrl({ commit }) {
    return new Promise((resolve, reject) => {
      getSSOUrl().then(response => {
        const { data } = response
        resolve(data)
      }).catch(error => {
        reject(error)
      })
    })
  },
  check({ commit }, userInfo) {
    const { email } = userInfo
    return new Promise((resolve, reject) => {
      check({ email: email.trim() }).then(response => {
        const { data } = response
        resolve(data)
      }).catch(error => {
        reject(error)
      })
    })
  },
  loginError({ commit }, userInfo) {
    const { email } = userInfo
    return new Promise((resolve, reject) => {
      loginError(email).then(response => {
        const { data } = response
        resolve(data)
      }).catch(error => {
        reject(error)
      })
    })
  },
  loginSuccess({ commit }, userInfo) {
    const { email } = userInfo
    return new Promise((resolve, reject) => {
      loginSuccess(email).then(response => {
        const { data } = response
        resolve(data)
      }).catch(error => {
        reject(error)
      })
    })
  },

  // user login
  login({ commit }, userInfo) {
    const { email, password, randomParam, validateCode } = userInfo
    return new Promise((resolve, reject) => {
      login({ email: email.trim(), password: password, validateCode: validateCode }, randomParam).then(response => {
        const { data } = response
        commit('SET_TOKEN', data.token)
        setToken(data.token)
        resolve()
      }).catch(error => {
        reject(error)
      })
    })
  },

  // get user info
  getInfo({ commit, state }) {
    return new Promise((resolve, reject) => {
      getCurrentUser().then(response => {
        const { data } = response
        if (!data) {
          reject('Verification failed, please Login again.')
        }
        localStorage.setItem('TY_USER_ID', data.account)
        const { roles, name, avatar, orgNamePath } = data
        // roles must be a non-empty array
        // if (!roles || roles.length <= 0) {
        //   // 跳转到403页面
        //   // router.push({ path: '/403' })
        //   reject('getInfo: roles must be a non-null array!')
        // }
        commit('SET_USERINFO', data)
        commit('SET_ORGPATHNAME', orgNamePath)
        commit('SET_ROLES', roles.map(e => e.name))
        commit('SET_NAME', name)
        commit('SET_AVATAR', !avatar ? defaultUserAvatar : avatar)
        resolve(data)
      }).catch(error => {
        console.log(error)
        reject(error)
      })
    })
  },

  getAuthorities({ commit, state }) {
    return new Promise((resolve, reject) => {
      getCurrentUserInfo().then(response => {
        const { data } = response
        const { authorities, userRoles } = data
        // if (!authorities || authorities.length < 0) {
        //   // router.push({ path: '/403' })
        //   reject('getCurrentUserInfo: authorities must be a non-null array!')
        // }
        commit('SET_AUTHORITY', { authorities: authorities, currentRoles: userRoles })
        resolve(data)
      }).catch(error => {
        console.log(error)
        reject(error)
      })
    })
  },
  // user logout
  logout({ commit, state, dispatch }) {
    return new Promise((resolve, reject) => {
      logout(state.token).then(() => {
        commit('SET_TOKEN', '')
        commit('SET_ROLES', [])
        localStorage.removeItem('TY_USER_ID')
        removeToken() // must remove  token  first
        resetRouter()
        commit('RESET_STATE')
        dispatch('tagsView/delAllViews', null, { root: true })
        resolve()
      }).catch(error => {
        reject(error)
      })
    })
  },

  // remove token
  resetToken({ commit }) {
    return new Promise(resolve => {
      removeToken() // must remove  token  first
      commit('RESET_STATE')
      resolve()
    })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}

