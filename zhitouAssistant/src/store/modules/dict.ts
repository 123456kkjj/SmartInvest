/*
 * @Copyright: 广电运通 版权所有 
 *  
 *  警告： 
 * 本源代码所有权归广电运通(下称“运通公司”)所有，已采取保密措施加以保护。  受《中华人民共和国刑法》、《反不正当竞争法》和《国家工商行政管理局关于禁止侵犯商业秘密行为的若干规定》等相关法律法规的保护。未经本公司书面许可，任何人披露、使用或者允许他人使用本源代码，必将受到相关法律的严厉惩罚。
 * 
 *  Warning: 
 *  The ownership of this source code belongs to GRG banking Co., Ltd.(GRG banking referred to as 'the company'),which is protected by the criminal law of the People's Republic of China, the anti unfair competition law and theprovisions of the State Administration for Industry and Commerce on prohibiting the infringement of business secrets, etc.Without the written permission of the company, anyone who discloses, uses or allows others to use this source codewill be severely punished by the relevant laws.
 */
import request from '@/utils/request'
import { reactive } from 'vue'
import { postDepart, userNames, modelListAll, getLawDict, menuFull} from '@/api/com'
import { arrayToTree } from '@/utils';
import store from '@/store';
let task = reactive([] as any[]);// 任务序列
let nextDict: any = null // 下一个请求字典
const dictCache: any = {} // 标记已开始请求字典
export default {
  namespaced: true,
  name: 'dict',
  state: {
    BOOLEAN_TRUE_FALSE: [
      { value: true, label: '是', },
      { value: false, label: '否', }
    ],
    SEX_TYPE: [
      { value: 0, label: '男', },
      { value: 1, label: '女', }
    ],
    FEEDBACK_TYPE: [
      { value: true, label: '点赞', },
      { value: false, label: '点踩', }
    ],
    MODEL_TYPE:null,
    evaluate_type:null,
    audit_status: null,
    data_source: null,
    feedback_type: null,
    handle_result: null,
    login_status: null,
    stream_type: null,
    xf_set_audio_name: null,
    law_file: [],
    data_category: [],
    publish_org: [],
    USE_TYPE: [
      { label: '提问', value: 1 },
      { label: '跳转', value: 2 },
    ],
    modelList: [],
    request_method: null,
    xf_key: null,
    xf_set_tts_version: null,
    xf_set_asr_version: null,
    xf_set_asr_url: null,
    xf_set_tts_url: null,
    xf_set_tts_fadeout: null,
    common_status:null,
    system_boolean:null,
    system_menu_type:null,
    menuTileData: null, // 平铺的一维数组
    menuTileDataRoot: null, // 平铺的一维数组（包含根目录）
    menuTreeData: null, // 树形数组
    menuTreeDataRoot: null, // 树形数组（包含根目录）
    role_status: null,
    role_type: null,
    default_talk_conversion_type: null,
    default_model_talk_single_title: null,
    system_dict_param_type: null,
    system_dict_status: null,
    tts_capability: null,
    system_preference: null,
    wangdao_recommend_type: null,
    aiDoc_chat_config: null,
    material_status: null,

    system_theme: null, // 主题
    document_display_text: null,
  },
  mutations: {
    updateDict(state: { [key: string]: any }, payload: { name: string, value: { [key: string]: any } }) {
      state[payload.name] = payload.value
    },
    // SET_DEPTTREE(state: { [key: string]: any }, payload: { name: string, value: { [key: string]: any } }) {
    //   state.deptTree = payload
    // },
    checkTask(state: { [key: string]: any }, payload: { name: string, value: { [key: string]: any } }) {
      nextDict = null
      for (let i = 0; i < task.length; i++) {
        const loaded = reactive([] as any[])
        for (let j = 0; j < task[i].data.length; j++) {
          if ('undefined' == typeof state[task[i].data[j]]) {
            console.error('未定义字典值 ' + task[i].data[j])
            return
          }
          if (state[task[i].data[j]]) {
            loaded.push(state[task[i].data[j]])
          } else if (!nextDict) {
            nextDict = task[i].data[j] // 标记第一个未请求的字典
          }

        }
        if (loaded.length == task[i].data.length) {
          task[i].resolve(loaded) // 这里有问题
          task.splice(i, 1)
          i--
        }
      }
    },
    setMenuTree(state, payload) {
			state.menuTileData = payload.tileData;
			state.menuTileDataRoot = payload.tileDataRoot;
			state.menuTreeData = payload.treeData;
			state.menuTreeDataRoot = payload.treeDataRoot;
		},
  },
  actions: {
    //获取所有用户
    getUserList({ commit, dispatch }, payload) {
      const allUsers = JSON.parse(localStorage.getItem('allUserList')) || []
      if (allUsers.length == 0) {
        userNames().then((res?: any) => {
          const result: any = res.data || []
          result.forEach((item, index) => {
            const obj = {
              value: item.id,
              text: item.username,
              label: item.username
            }
            allUsers.push(obj)
          })
          localStorage.setItem('allUserList', JSON.stringify(allUsers))
          commit('updateDict', {
            name: 'allUserList',
            value: allUsers
          })
        })
      } else {
        commit('updateDict', {
          name: 'allUserList',
          value: allUsers
        })
      }
    },
    getModelListAll({ commit, dispatch }, payload) {
      const arr = []
      modelListAll().then((res?: any) => {
        const result: any = res.data || [] 
        result.forEach((item, index) => {
          const obj = {
            value: item.id,
            name: item.modelName,
            label: item.modelName
          }
          arr.push(obj)
        })
        commit('updateDict', {
          name: 'modelList',
          value: arr
        })
      })
    },
    getLawHelperDict({ commit, dispatch }, payload){
      const dictObj = {
        dataFromDict: [{
          value: "",
          name: "全部",
          label: "全部"
        }],
        dataCategoryDict: [],
        publishOrgDict: []
      }
      // 格式
      // 接口字段 : 字典名称
      const dictName = {
        dataFromDict: "law_file",
        dataCategoryDict: "data_category",
        publishOrgDict: "publish_org",
      }
      getLawDict(payload).then((res: any) => {
        //依次对字典填入内容
        for(const key in dictName){
          res.data[key].forEach((item) => {
            dictObj[key].push({
              value: item,
              name: item,
              label: item
            })
          })
        }
        //
        for(const key in dictName){
          commit('updateDict', {
            name: dictName[key],
            value: dictObj[key]
          })
        }
      })
    },
    discern({ commit }, { payload, isAuth }) {
      if (!payload || !payload.length) return
      return new Promise((resolve, reject) => {
        function handleDist() {
          commit('checkTask') // 检查任务状态
          if (!nextDict) return // 如果任务皆已完成
          dictCache[nextDict] = true

          const isAuthApi = `/manage/sys/dict/${nextDict}/items`
          const isNotAuthApi = `/dict/items?dictCode=${nextDict}`
          request({
            url: isAuth ? isAuthApi : isNotAuthApi,
            method: 'get'
          }).then(res => {
            const result = res.data || []
            result.forEach(item => {
              item.text = item.itemName
              item.label = item.itemName
              item.value = item.itemValue
            })
            commit('updateDict', {
              name: nextDict,
              value: result
            })
            handleDist()
          }).catch((err) => {
            task = []
          })
        }

        // 添加任务
        task.push({
          data: payload,
          resolve: resolve,
        })

        if (task.length === 1) {
          handleDist()
        }
      })
    },
    getDict({ commit }, payload) {
      return store.dispatch('dict/discern', { payload, isAuth: true })
    },
    getDictFree({ commit }, payload) {
      return store.dispatch('dict/discern', { payload, isAuth: false })
    },
    
    // 单项字典类型且不需要回调，主要针对字典过滤时的频繁调用
    getItem({
      dispatch,
    }, payload) {
      if (!dictCache[nextDict]) {
        dispatch('getDict', [payload])
      }
    },
    // 获取菜单树
    getMenus({ commit, dispatch }, payload) {
      menuFull().then((res) => {
          const root = {
            id: 0,
            name: '根目录',

            alwaysShow: true,
            component: null,
            componentName: null,
            createTime: 0,
            icon: "ep:avatar",
            keepAlive: true,
            parentId: 0,
            url: "",
            permission: "",
            sort: 0,
            status: 0,
            type: 1,
            visible: true,
          }
          
          // 平铺的一维数组
          const tileData = JSON.parse(JSON.stringify(res.data))
          // 平铺的一维数组（根目录）
          const tileDataRoot = [...tileData, root]
          // 树形数据
          const treeData = arrayToTree(tileData, 'id', 'parentId', 'children', 'name')
          // 树形数据（根目录）
          const treeDataRoot = [{
              ...root,
              children: treeData,
          }]
          
          commit('setMenuTree', {
            tileData,
            tileDataRoot,
            treeData,
            treeDataRoot,
          })
      })
    },
  }
}

