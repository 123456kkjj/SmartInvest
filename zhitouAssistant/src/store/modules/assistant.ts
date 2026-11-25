
import request from "@/utils/request";
import { reactive } from "vue";
export default {
  namespaced: true,
  name: "assistant",
  state: {
    chatModelType: 1, // 选择模型 1-deepSeek-R1 2-问答助手
    vuexIsHandleTalk: false, // 是否正在处理对话
  },
  mutations: {
    setChatModelType(state: any, newType: any) {
      state.chatModelType = newType;
    },
    setVuexIsHandleTalk(state: any, value: any) {
      state.vuexIsHandleTalk = value;
    },
  },
  actions: {
    getModelType({ state }, payload) {
      return state.chatModelType;
    },
    getVuexIsHandleTalk({ state }, payload) {
      return state.vuexIsHandleTalk;
    },
  },
};