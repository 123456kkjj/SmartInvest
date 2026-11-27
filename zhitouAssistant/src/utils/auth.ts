import store from '@/store'
import Cookies from 'js-cookie'
import { getModelList } from '@/views/wangdao/wangdaoModel/service/api'
import { ElMessage } from 'element-plus'
import router from '@/router/index'
import { nextTick } from 'vue'
import { clearAllBidDraft } from '@/views/aiDoc/outline/components/service/draftStore'

export interface SettingsType {
  TokenKey:string,
  LoginKey:string
}
const TokenKey = 'vue_wangdaomodel_token'
// 时间
const LoginKey = "wangdaomodel_login_time";
export const getToken = ()=>{
  return Cookies.get(TokenKey)
}

export const setToken= (token?:string) => {
   // 记录一下登录时候的时间戳
  Cookies.set(LoginKey, Date.now(),{ expires: 7 })
  return Cookies.set(TokenKey, token, { expires: 1 })
}

// 移除token
export const removeToken = () => {
  return Cookies.remove(TokenKey)
}

export const removeLoginInfo = (clearDraft = false) => {
  // 移除用户信息
  localStorage.removeItem('allUserList')
  localStorage.removeItem('username')
  // 清除应用形态缓存，避免退出/切换部署后沿用上一次的个人版/企业版形态
  localStorage.removeItem('APP_MODE')
  store.commit('user/saveCurrentUser', {})
  // 移除token
  removeToken()
  // 主动退出登录/改密下线（clearDraft=true）时，清空标书智写的本地草稿与会话缓存，
  // 避免再次进入仍显示上一次上传的文件；token 过期等被动失效保留草稿以便重新登录后继续
  if (clearDraft) {
    sessionStorage.removeItem('aiDocForm')
    sessionStorage.removeItem('aiDocFile')
    clearAllBidDraft().catch(() => {})
  }
}

// 读取登录的时间
export const getLoginTime = () => {
  return Cookies.get(LoginKey);
}
export const checkTimeOut=()=>{
  // 当前时间 发送请求的时间 在请求拦截器调用这个函数 就是发送请求的当前时间
  const curTime = Date.now()
  //默认情况下cookie有效期截止至用户退出浏览器。此处设置有效期为7天，超过7天的登录时间为null
  if(!getLoginTime()){
    removeLoginInfo()
  }else{
    // 登录时候的时间
    const loginTime = Number(getLoginTime())
    const basetime =16 * 60 * 60 * 1000
    if(curTime-loginTime > basetime || curTime-loginTime == basetime){
      removeLoginInfo()
    }
  }
}
export function getLoginStorage() {
  const username = localStorage.getItem('gdkqUser') || ''
  const password = localStorage.getItem('gdkqPwd') || ''
  let remember = false
  if (username) {
    remember = true
  }
  return {
    username,
    password,
    remember
  }
}
//判断此路由是否有权限
export function getMenuRole(path:string){
  const roles = JSON.parse(localStorage.getItem('LOGIN_USER_MENU_AUTH')) || []
  const allMenuRoles:string[] = roles.map((item)=>{return item.path})
  if(allMenuRoles.indexOf(path) !=-1){
    return true
  }else{
    return false
  }
}

//获取第一个菜单
export function getFirstMenu(){
  const  menus = JSON.parse(localStorage.getItem('menus')) || []
  let href=''
  if(menus && menus.length>0){
    if(menus[0].children && menus[0].children.length>0 && !menus[0].children[0].hidden){
      href = menus[0].children[0].path
    }else{
      href = menus[0].path
    }
  }
  return href
}

// 设置默认模型
export const setDefaultModelInfo = (defaultModelCode, { isShowErrorTip = true } = {}) => {
  return new Promise((resolve, reject) => {
    
    // 默认访问的模型
    const defaultCode = defaultModelCode
    // 处理模型无权限情况
    if (defaultCode) {
      localStorage.setItem('modelCode',String(defaultCode))
    }

    getModelList().then((model) => {
      const defaultModelData = model.data.find(item => item.modelCode == defaultCode)

      if (defaultModelData) {
        setDefaultModelData(defaultModelData)
        resolve({})
      }
      else {
        if (isShowErrorTip) {
          ElMessage.error('默认模型不存在')
        }
        reject()
      }
    })
  })
}
export const setDefaultModelData = (modelData) => {
  return new Promise((resolve, reject) => {
    const query = {
      modelData: modelData
    }
    localStorage.setItem('chatQuery', JSON.stringify(query))
    resolve({})
  })
}
/**
 * 设置默认访问模型
 * to: 路由对象
 * from: 来源路由对象
 * next: 跳转函数
 * defaultModelCode?: 默认访问的模型code
*/
export const setDefaultModel = async (to, from, next, defaultModelCode?) => {
  // 默认访问的模型
  const defaultCode = defaultModelCode || to.query.modelCode
  setDefaultModelInfo(defaultCode).catch(() => {
    next('/404')
  })
}
// 进入助手的逻辑
export const toAssistantModel = () => {
  const usermModelList = store.getters.usermModelList

  // 只有一个模型时，直接进入模型
  if (usermModelList?.length === 1) {
    const modelData = usermModelList?.[0]
    setDefaultModelData(modelData).then(() => {
      router.push('/modelTalk')
    })
  }
  // 其余情况
  else {
      router.push('/modelindex')
  }
}
// 更新默认助手的默认发送文本
export const updateDefaultInputText = (text) => {
  const usermModelList = store.getters.usermModelList
  const index = usermModelList.findIndex(item => item.defaultKey === true)
  usermModelList[index].inputText = text
  store.commit('user/setUserModelList',usermModelList)

  setDefaultModelData(usermModelList[index])
}
// 进入默认的单个助手
export const toDefaultAiAssistant = () => {
  const usermModelList = store.getters.usermModelList
  const defaultKeyModelInfo = usermModelList.filter(item => item.defaultKey === true)?.[0]
  
  if (defaultKeyModelInfo) {
    setDefaultModelData(defaultKeyModelInfo).then(() => {
      nextTick(() => {
        router.push('/modelTalk')
      })
    })
  }
}
// 默认进入：助手 、模型、 悟道聊天
export const toTalkConversion = () => {
  store.dispatch('dict/getDict', ['default_talk_conversion_type']).then(res => {               
    const setValue = res?.[0]?.[0]?.value
     console.log('toTalkConversion---------',setValue);
    // 助手
    if (setValue === 'assistant') {
      toAssistantModel()
    // 悟道聊天
    } else if (setValue === 'wudao') {
      toWudaoPage()
    }else{
      toModelPage()
    }
  })
}
// 进入模型的逻辑
const toModelPage = () => {
  router.push('/modelTalkSingle')
}
// 进入悟道对话的逻辑
const toWudaoPage = () => {
  // router.push('/aiAssistant/index') //过滤这个页面
  router.push('/aiDoc/generateOutline')

}
