import axios, { AxiosRequestConfig, AxiosResponse } from 'axios';
import { ElNotification,ElMessage, ElMessageBox } from 'element-plus';
import store from '../store'
import { getToken } from '@/utils/auth'
import { useRouter } from "vue-router"
import router from '@/router/index'
import {removeLoginInfo} from '@/utils/auth' // get token from cookie
// create an axios instance
const service = axios.create({
  baseURL: process.env.VUE_APP_APIHOST, // url = base url + request url
  timeout: 60 * 60 * 1000 // request timeout
})
let reqUrl = null
let needStopTip = false // 防止重复推送错误提醒
const isPersonalEdition = process.env.VUE_APP_EDITION === 'personal'

// 个人版没有登录概念：token 失效时清掉旧 token 并重新走自动登录，
// 不展示“登录失效”，也不能跳到企业版登录页。
const recoverPersonalSession = () => {
  removeLoginInfo()
  if (typeof window !== 'undefined' && !window.location.hash.includes('/activate')) {
    window.location.reload()
  }
}

service.interceptors.request.use(
  (config?: AxiosRequestConfig) => {
    if (getToken()) {
      config.headers['X-Token'] = getToken()
      config.headers['Authorization'] = getToken()
    } 
    reqUrl = config.url
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// response interceptor
service.interceptors.response.use((res: AxiosResponse) => {
  
  const exceptTypes = ['image/png', 'application/octet-stream', 'application/octet-stream;charset=UTF-8', 'application/pdf', 'application/pdf;charset=UTF-8', 'application/zip', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet']
  const isExcept = exceptTypes.includes(res.headers['content-type'])
  if (isExcept) {
    return res
  }else{
    if(res.data.code == '401'){
      if (isPersonalEdition && !String(reqUrl).includes('auto-login')) {
        recoverPersonalSession()
      } else {
        ElNotification({ title: '异常', message: '登录失效，请重新登录', type: 'warning' })
        removeLoginInfo()
        router.replace('/login')
      }
    // } else if (res.data.code != 200) {
    //   alertMsg({ message: res.data.msg ||
    //      res.data.code })
    //   return Promise.reject({response: { data: res.data}})
    } else {
      return res.data
    }
  }
  },
  error => {
    //使用http的状态码
    if(error.response.status == 403 && error.response.data && error.response.data.code == 4031){
      // 软件未激活/授权过期：跳转激活页（不弹通用错误）
      if(router.currentRoute.value.path !== '/activate'){
        router.replace('/activate')
      }
    }else if(error.response.status == 401 ||
      (error.response.data && error.response.data.msg == '访问令牌不合法') ){
      if (isPersonalEdition && !String(reqUrl).includes('auto-login')) {
        recoverPersonalSession()
      } else {
        removeLoginInfo()
        router.replace('/login')
      }
    }else if(error.response.status != 200){
      // 错误上报接口自身失败时静默，避免 404 -> 全局上报 -> 再 404 的循环
      if (reqUrl && String(reqUrl).includes('viewLog')) {
        return Promise.reject(error)
      }
      if(reqUrl.includes('/captcha')){
        alertMsg({ message: '验证码出错', duration: 5*1000 })
      }else{
        const data = error.response.data
        alertMsg({ message: (data && (data.msg || data.message)) || '请求失败' })
      }
    }
    return Promise.reject(error)
  }
)


// 错误信息提示
const alertMsg = (notiInfoObj = {}, judgeStop = false) => {
  if (judgeStop) {
    // 3秒内，错误不再重复提醒
    if (!needStopTip) {
      needStopTip = true
      const timeClock = setTimeout(() => {
        needStopTip = false
        clearTimeout(timeClock)
      }, 3000)
      ElNotification({ title: '异常', message: '', type: 'warning', ...notiInfoObj })
    }
  } else {
    // 普通提示，只要有就提示
    ElNotification({ title: '异常', message: '', type: 'warning', ...notiInfoObj })
  }
}

export default service
