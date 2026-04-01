import authApi from '@/api/auth';

const state = {
  token: localStorage.getItem('token') || '',
  profile: JSON.parse(localStorage.getItem('profile') || 'null'),
  loading: false
};

const getters = {
  token: (state) => state.token,
  profile: (state) => state.profile,
  isAuthenticated: (state) => !!state.token
};

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token;
    if (token) {
      localStorage.setItem('token', token);
    } else {
      localStorage.removeItem('token');
    }
  },
  SET_PROFILE(state, profile) {
    state.profile = profile;
    if (profile) {
      localStorage.setItem('profile', JSON.stringify(profile));
    } else {
      localStorage.removeItem('profile');
    }
  },
  SET_LOADING(state, val) {
    state.loading = val;
  }
};

const actions = {
  async login({ commit }, payload) {
    commit('SET_LOADING', true);
    try {
      const { data } = await authApi.login(payload);
      const token = data.data.token;
      const profile = data.data.profile;
      commit('SET_TOKEN', token);
      commit('SET_PROFILE', profile);
      return profile;
    } finally {
      commit('SET_LOADING', false);
    }
  },
  async fetchProfile({ commit, state }) {
    if (!state.token) return null;
    const { data } = await authApi.me();
    commit('SET_PROFILE', data.data);
    return data.data;
  },
  logout({ commit }) {
    commit('SET_TOKEN', '');
    commit('SET_PROFILE', null);
    // 确保 axios 不再携带旧 token
    try {
      // 动态引入，避免循环依赖
      const request = require('@/api/request').default;
      if (request && request.defaults && request.defaults.headers && request.defaults.headers.common) {
        delete request.defaults.headers.common.Authorization;
      }
    } catch (e) {
      // ignore
    }
  }
};

export default {
  namespaced: true,
  state,
  getters,
  mutations,
  actions
};
