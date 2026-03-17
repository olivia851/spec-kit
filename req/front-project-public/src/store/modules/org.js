import { getAllOrg } from '@/api/org'
const state = {
  allOrgList: []
}
const mutations = {
  SET_All_ORG_LIST: (state, allOrgList) => {
    state.allOrgList = allOrgList
    state.allOrgCodeNameItem = {}
    allOrgList.forEach(item => {
      state.allOrgCodeNameItem[item.code] = item.name
    })
  }
}

const actions = {
  setAllOrgList({ commit }) {
    getAllOrg().then(res => {
      commit('SET_All_ORG_LIST', res.data)
    })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
