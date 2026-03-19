import { getEffective } from '@/api/sysConfig'
const state = {
  effectiveSysConfig: []
}

const mutations = {
  SET_SYS_CONFIG: (state, effectiveSysConfig) => {
    state.effectiveSysConfig = effectiveSysConfig
  }
}

const actions = {
  getEffectiveSysConfig({ commit }) {
    return new Promise(resolve => {
      getEffective()
        .then(res => {
          const effectiveSysConfig = []
          if (res && res.data && res.data.length > 0) {
            res.data.forEach(data => {
              effectiveSysConfig.push({
                id: data.id,
                code: data.code,
                description: data.description,
                value: data.value,
                status: data.status
              })
            })
          }

          commit('SET_SYS_CONFIG', effectiveSysConfig)
          resolve(effectiveSysConfig)
        })
        .catch(e => {
          resolve([])
        })
    })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
