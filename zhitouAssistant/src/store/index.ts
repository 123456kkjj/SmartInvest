import { createStore } from 'vuex'
import user from './modules/user'
import dict from './modules/dict'
import doc from './modules/doc'
import others from './modules/others'
import getters from './getters'
import assistant from "./modules/assistant";
const store = createStore({
  modules: {
    user,
    dict,
    doc,
    others,
    assistant,
  },
  getters,
});
export default store