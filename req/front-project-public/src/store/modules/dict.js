import { getAllLeafDict, getSelectDict, getAllDict } from '@/api/dict'
const state = {
  allLeafDict: {},
  selectDict: {},
  allNonLeafDict: {}
}

const mutations = {
  SET_All_LEAF_DICT: (state, allLeafDict) => {
    state.allLeafDict = allLeafDict
  },
  SET_SELECT_DICT: (state, selectDict) => {
    state.selectDict = selectDict
  },
  SET_ALL_NON_LEAF_DICT(state, allNonLeafDict) {
    state.allNonLeafDict = allNonLeafDict
  }
}

const actions = {
  setAllLeafDict({ commit }) {
    return new Promise(resolve => {
      getAllLeafDict().then(res => {
        const allLeafDictObj = {}
        res.data.forEach(data => {
          allLeafDictObj[data.typeCode] = data.childCodes
        })
        commit('SET_All_LEAF_DICT', allLeafDictObj)
        resolve(allLeafDictObj)
      })
    })
  },
  setSelectDict({ commit }) {
    return new Promise(resolve => {
      getSelectDict().then(res => {
        const selectDictObj = {}
        res.data.forEach(data => {
          selectDictObj[data.typeCode] = data.childCodes
        })
        commit('SET_SELECT_DICT', selectDictObj)
        resolve(selectDictObj)
      })
    })
  },
  setAllNonSelectDict({ commit }) {
    return new Promise(r => {
      getAllDict().then(res => {
        const nonLeafDict = res.data.filter(item => !item.leaf)
        commit('SET_ALL_NON_LEAF_DICT', nonLeafDict)
        r(nonLeafDict)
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
