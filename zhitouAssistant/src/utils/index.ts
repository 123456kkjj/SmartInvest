
import store from '@/store';
import CryptoJS from "crypto-js";
import { ElNotification, ElMessageBox } from 'element-plus';
import { downloadFileByte, fileDetail,videoUrl } from '@/api/com'
import { ElForm, ElMessage } from "element-plus";
import router, { fullRouter, redirectRouter } from '@/router';
import { nextTick } from 'vue';
import cloneDeep from 'lodash/cloneDeep'
import { openDownloadDialog, openDownloadDialogForResponse } from '@/utils/download'
export function message(type, message, duration = 3000) {
    if (typeof type === 'object') {
        ElNotification(type)
    } else {
        ElNotification({
            title: '提示',
            type,
            message,
            duration
        })
    }
}
export function ElNotificationError(message, duration = 5000) {
    ElNotification({
        title: '提示',
        type: 'error',
        message,
        duration
    })
}
export function confirm(message) {
    if (typeof message === 'object') {
        return ElMessageBox.confirm(message.message, message.title, message)
    } else {
        return ElMessageBox.confirm(message, '提示', {
            type: 'warning',
        })
    }
}
// 深度拷贝
export function deepCopy(data) {
    return cloneDeep(data)

    // function copy(data) {
    //     if (data === null || typeof data === 'undefined') {
    //         return data
    //     }
    //     const source = data instanceof Array ? [] : {};
    //     for (const item in data) {
    //         source[item] = typeof data[item] === 'object' ? copy(data[item]) : data[item];
    //     }
    //     return source;
    // }
    // return copy(data)
}
// 精度问题
export function toFixed(number, precision = 0) {
    if (precision > 0) {
        const val = Math.pow(10, precision)
        number = Math.round(number * val) / val
    } else {
        number = Math.round(number)
    }
    return number
}
export function downloadFileStream(fileName, data) {
    const url = window.URL.createObjectURL(new Blob([data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', fileName)
    link.click()
}
// 打印pdf
export function previewPdf(data) {
    const blob = new Blob([data], {
        type: 'application/pdf'
    })
    if (window.navigator && (window.navigator as any).msSaveOrOpenBlob) {
        (window.navigator as any).msSaveOrOpenBlob(blob, 'blob.pdf');
    } else {
        const url = window.URL.createObjectURL(blob)
        window.open(url)
    }
}
//文字转base64
export function encode(param) {
    const str = encodeURI(param)
    const base64 = btoa(str)
    return base64
}


// base64转blob对象
export function base64ToFile(base64) {
    const arr = base64.split(',')
    const mime = arr[0].match(/:(.*?);/)[1]
    const bstr = atob(arr[1])
    let n: number = bstr.length
    const u8arr = new Uint8Array(n);
    while (n--) {
        u8arr[n] = bstr.charCodeAt(n);
    }
    return new File([u8arr], 'file.jpg', {
        type: mime,
        lastModified: Date.now()
    });
}
export function recursive(data, callback) {
    function recur(data2, parent = null) {
        for (let i = 0; i < data2.length; i++) {
            if (data2[i].children) {
                callback(data2[i], parent, data2[i].children)
                recur(data2[i].children, data2[i]);
            } else {
                callback(data2[i], parent, null)
            }
        }
    }
    recur(data)
    return data
}

export function dictfilter(code, val) {
    const dict = store.state.dict[code]
    if (!dict) {
        return '未知'
    }
    if(val instanceof Array){
        let temp = ''
        val.forEach((item) => {
            temp+=(dictfilter(code, item) + '；')
        })
        return temp.slice(0, temp.length - 1)
    } else {
        for (let i = 0; i < dict.length; i++) {
            if (dict[i].value == val) {
                return dict[i].label || '--'
            }
        }
        return '--'
    }
}
export function dictColorfilter(code, val) {
    const dict = store.state.dict[code]
    if (!dict) {
        return '未知'
    }
    if(val instanceof Array){
        return ''
    } else {
        for (let i = 0; i < dict.length; i++) {
            if (dict[i].value == val) {
                return dict[i].color || '#ffffff'
            }
        }
    }
}
export function checkPassword(value) {
    if (value.length < 8) {
        return '密码长度不能少于8位！'
    }
    if (!/\d/.test(value)) {
        return '密码必须包含数字！'
    }
    if (!/[a-zA-Z]/.test(value)) {
        return '密码必须包含字母！'
    }
    if (!/[~`!@#$%^&*()_\-+={}[\]\\|:;"'<>,.?/]/.test(value)) {
        return '密码必须包含符号！'
    }
    return ''
}
export function ElMessageSuccess(tip?) {
    ElMessage({
        type: "success",
        message: tip || "操作成功",
    });
}
export function ElMessageCancel() {
    ElMessage({
        type: "info",
        message: "已取消",
    });
}
/**
 * 颜色转换，色号转rgba,rgb
 * @param hex 
 * @param opacity 
 * @returns 
 */
export function hexToRgba(hex, opacity) {
    return 'rgba(' + parseInt('0x' + hex.slice(1, 3)) + ',' + parseInt('0x' + hex.slice(3, 5)) + ','
        + parseInt('0x' + hex.slice(5, 7)) + ',' + opacity + ')';
}
//随机生成颜色
export function randomColor() {
    return `#${Math.random().toString(16).substr(2, 6)}`
}


/*下载文件：统一走公用下载弹窗*/
export function downloadFile(response, type = '') {
    openDownloadDialogForResponse(response)
}
export function fileDownload(fileName:string, data: any){
    const a = document.createElement('a')
    // 创键临时url对象
    a.href = data
    a.download = fileName
    a.click()
    // 释放之前创建的URL对象
    window.URL.revokeObjectURL(data)
}
/*下载文件通过previewURL*/
export function downloadFileByUrl(url) {
    const hiddenIFrameID = 'hiddenDownloader' + Date.now();
    const iframe = document.createElement('iframe');
    iframe.id = hiddenIFrameID;
    iframe.style.display = 'none';
    document.body.appendChild(iframe);
    iframe.src = url;
}
export function validName(rule, value, callback) {
    if (!value) {
        callback(new Error("请输入"));
    } else if (!/^[a-zA-Z][a-zA-Z0-9_-]*$/.test(value)) {
        callback(new Error("只能输入字母、数字、下横杠、横杠，字母开头"));
    } else {
        callback();
    }
}

export function otherValidName(rule, value, callback) {
    if (!value) {
        callback(new Error("请输入"));
    } else if (!/^[\u4e00-\u9fa5a-z][\u4e00-\u9fa5a-z0-9-]*$/.test(value)) {
        callback(new Error("必须由中文、英文小写字符、数字及 '-' 组成，其中开头字符必须是中文或英文小写字符"));
    } else {
        callback();
    }
}
export function calcWidth(state, buttonList, length = 3) {
    for (let i = 0; i < length; i++) {
        state.width += ((buttonList[i].text.length) * 14 + 20)
    }
    state.width += 60
}
/* 文件格式校验 */
//checkArray: ['pdf']
export function verificationFormat(fileName, checkArray) {
    const FileExt = fileName.replace(/.+\./, "");
    if (checkArray.indexOf(FileExt.toLowerCase()) === -1) {
        ElMessage.error("上传文件格式错误");
        return false;
    } else {
        return true
    }
}
/* 下载样例文件 */
export function downloadExample(id) {
    fileDetail(id).then((file) => {
        downloadFileByte(id).then((res) => {
            openDownloadDialog({
                fileName: file.data.baseName + '.' + file.data.extension,
                download: (fileName) => downloadFileStream(fileName, res),
            })
        })
    })
}

/**初始化清空数据的工具 */
export function handleClearData(data, excludeData) {
    for (const key in data) {
        if (excludeData.indexOf(key) == -1) {
            data[key] = undefined
        }
    }
}

/** 把数组转成字符串显示*/
export function arrayToString(data) {
    return data.toString()
}

/**翻译转新字典*/
export function translateDict(data,dictName) {
    const arr = []
    if(data && data.length>0){
        data.forEach((val) => {
            const label = dictfilter(dictName, val)
            const obj = {
                value: val,
                label: label
            }
            arr.push(obj)
        })
    }
    return arr
}

/* 查看文件 */
export function openFile(id) {
    fileDetail(id).then((res) => {
        window.open(res.data.previewUrl)
    })
}

/**抓拍 */
export function videoSnap(id) {
    const video = document.getElementById(id)
    const canvas = document.createElement('canvas')
    canvas.width = video.clientWidth
    canvas.height = video.clientHeight
    canvas.getContext('2d')?.drawImage((video.children[0] as any), 0, 0, video.clientWidth, video.clientHeight)
    const base64URI = canvas.toDataURL('image/jpeg')// base64 image/jpeg
    return base64URI
}

/* 下载webm格式视频 */
export function downloadWebmVideo (data) {
    const blob = new Blob([data.recordBlob], { type: 'video/webm' }) // 'video/webm'
    const recordUrl = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = recordUrl
    link.download = `${data.fileName}.webm`
    link.click()
    URL.revokeObjectURL(recordUrl)
}
/**获取播放地址 */
export function getVideoUrl (id) {
    return  new Promise((resolve, reject) =>{
        videoUrl(id).then((res) => {
            resolve(res.data)
        }).catch((e) => {
            reject(e)
        })
    }).then((data) =>{
        //处理成功后的逻辑
        return data
        console.log(data);//这个data 是接收的resolve参数--
    }).catch((err) =>{
        console.log(err);
    })
}
/* 
    AES加密数据
    key： 16/24/32位十进制数字作为密钥
    text：加密文本
 */
export function aesEncrypt (key, text) {
    return CryptoJS.AES.encrypt(text, CryptoJS.enc.Utf8.parse(key), {
        mode: CryptoJS.mode.ECB,
        padding: CryptoJS.pad.Pkcs7
    }).ciphertext.toString()
}

export function arrayToTree (a, idStr, pidStr, chindrenStr, nameKey?) {
    const r = [];
    const hash = {};
    const id = idStr;
    const pid = pidStr;
    const children = chindrenStr;
    let i = 0;
    let j = 0;
    const len = a.length;
    for (; i < len; i++) {
        hash[a[i][id]] = a[i];
    }
    for (; j < len; j++) {
        const aVal = a[j];
        const hashVP = hash[aVal[pid]];
        if (hashVP) {
            !hashVP[children] && (hashVP[children] = []);
            aVal['parentName'] = hashVP[nameKey]
            hashVP[children].push(aVal);
        } else {
            aVal['parentName'] = '根目录'
            r.push(aVal);
        }
    }
    return r;
}

// 剔除隐藏的彩蛋
export const withoutHiddenMenu = (routerArr) => {
    if (routerArr && routerArr.length > 0) {
        routerArr = routerArr.filter(item => item.visible)
        routerArr.forEach(item => {
            if (item.children && item.children.length > 0) {
                item.children = withoutHiddenMenu(item.children)
            }
        })
    }
    return routerArr
}

// 需要重定向的路由
export const isNeedRedirect = (path) => {
    return redirectRouter.includes(path)
}

// 获取router路由的path
export const getRouterPath = (routerArr) => {
    let arr = []
    if (routerArr && routerArr.length > 0) {
        routerArr.forEach((item) => {
            arr.push(item?.path || item?.url)
            if (item.children && item.children.length > 0) {
                arr = [...arr, ...getRouterPath(item.children)]
            }
        })
    }
    return arr
}

// 寻找最靠近的模块路由，重定向
export const getNearRoute = (path) => {
    // 全部路由（除了需要重定向的路由）
    const rFull = getRouterPath(fullRouter).filter(item => !redirectRouter.includes(item))
    // 有权限的路由
    const r = getRouterPath(JSON.parse(localStorage.getItem('systemMenus') || '[]'))

    // 获取属于访问模块下的路由
    const reg = new RegExp(`^${path}/`)
    const moduleR = r.filter(item => reg.test(item))
    
    // 在/router完整路由中存在
    const exist = moduleR.filter(item => rFull.includes(item))

    if (exist.length > 0) {
        return exist[0]
    } else {
        return '/404'
    }
}
export const splitThinkContent = (text, startMark, endMark) => {
    //算法返回的分隔符都带回车
    startMark = `${startMark}\n`
    endMark = `${endMark}\n`
    let result = ['', '']
    //思考推理已经结束
    if(text?.includes(endMark)){
        const res = text.split(endMark)// 第一个字符串 `${startMark}思考内容` 第二个字符串 正文
        const thinkArr = res[0].split(startMark)// 第一个字符串 空 第二个字符串 思考内容
        result = [thinkArr[1], res[1]]
    }else{
        const res = text?.split(startMark)// 第一个字符串 空 第二个字符串 思考内容
        result = [res?.[1], ""]
    }
    return result
}
// 跳转页面
export const toPage = (link, query?) => {
    if (!link) {
      ElMessage.info('暂未开放');
      return;
    }
    const isHttp = /^(http|https):\/\//.test(link);
    const isBlank = /^\/#\//.test(link);
  
    if (isHttp || isBlank) {
      window.open(link);
    } else {
      nextTick(() => {
        const returnEle = document.querySelectorAll('.container')[0];
        if (returnEle) {
          returnEle.scrollTo({
            top: 0,
            behavior: 'smooth'
          });
        }
  
        router.push({
          path: link,
          query
        });
      });
    }
};
export function copyHandler(text) {
    const input = document.createElement('input');
    // 将指定的DOM节点添加到body的末尾
    document.body.appendChild(input);
    // 设置input框的value值为复制的值
    input.setAttribute('value', text);
    // 选取文本域中的内容
    input.select();
    document.execCommand('copy');
    ElMessage.success('复制成功');
    document.body.removeChild(input);
    console.log(text);
}

export function getFileExtension(filename, isLowerCase = true) {
    if (!filename) return
    let ext = filename?.split('.')?.pop()
    const notExtension = ext === filename
    if (notExtension) {
        return ''
    }

    if (isLowerCase) {
        ext = ext.toLowerCase();
    }
    else {
        ext = ext.toUpperCase();
    }
    return ext
}

/* 由Bytes换算合适的单位  */
export const fileSizeFormatter = (cellValue, isUnit = false, fixed = 2) => {
    if (cellValue == 0) {
      return '0'
    }
    const fileSize = cellValue
    const unitArr = ['Bytes', 'KB', 'MB', 'GB', 'TB', 'PB', 'EB', 'ZB', 'YB']
    const srcSize = parseFloat(fileSize)
    const index = Math.floor(Math.log(srcSize) / Math.log(1024))
    const size = srcSize / Math.pow(1024, index)
    const sizeStr = size.toFixed(fixed) //保留的小数位数
    if(isUnit) return { number: Number(sizeStr), string: unitArr[index] };
    else return sizeStr + ' ' + unitArr[index]
}

/*
 文件夹图标
 列表文件名15种文件icon(ui暂提供几种 其他类型后续提供再修改请补充)
 */
 export const getFileIcon = (fileName) => {
    if (!fileName) return
    const ext = fileName?.split('.')?.pop()
    switch (ext) {
      case 'doc':
      case 'docx':
        return require('@/assets/img/file/doc.png')
      case 'pdf':
        return require('@/assets/img/file/pdf.png')
      case 'txt':
        return require('@/assets/img/file/txt.png')
      case 'md':
        return require('@/assets/img/file/md.png')
      case 'xls':
      case 'xlsx':
        return require('@/assets/img/file/xls.png')
      case 'jpg':
      case 'jpeg':
      case 'png':
      case 'gif':
        return require('@/assets/img/file/image.png')

      default:
        return require('@/assets/img/file/txt.png')
    }
}

/**
 * 滚动到容器中心
 * @param container 有滚动条的容器
 * @param element 滚动至目标元素
*/
export const scrollToCenter = (container, element) => {
    const containerRect = container.getBoundingClientRect();
    const elementRect = element.getBoundingClientRect();
  
    const containerScrollTop = container.scrollTop;
    const containerOffset = elementRect.top - containerRect.top;
    
    // 计算滚动目标位置
    const scrollTo = containerScrollTop + containerOffset - container.clientHeight / 2 + elementRect.height / 2;
  
    // 滚动容器到目标位置
    container.scrollTo({
      top: scrollTo,
      behavior: 'smooth',
    });
}

/* 时间戳转化为YYYY-MM-DD HH-MM-SS 从1970年开始算*/
export const timestampTransform = (timestamp) => {
    if (!timestamp) {
      return '/';
    }
    const date = new Date(timestamp);
    return date.toLocaleDateString().replace(/\//g, '-') + ' ' + date.toTimeString().substr(0, 8);
};


// debounce utility
export function debounce<T extends (...args: any[]) => void>(fn: T, wait: number) {
    let timer: ReturnType<typeof setTimeout> | null = null
    let hasCalled = false
    let hasPending = false

    const debounced = (...args: Parameters<T>) => {
        if (!hasCalled) {
            fn(...args)
            hasCalled = true
            timer = setTimeout(() => {
                if (hasPending) {
                    fn(...args)
                    hasPending = false
                }
                hasCalled = false
                timer = null
            }, wait)
        } else {
            hasPending = true
        }
    }

    return debounced
}

export const passLimitSizeMB = (sizeLimitMB, file) => {
    return new Promise((resolve, reject) => {
        if (sizeLimitMB <= 0) {
            resolve({})
            return
        }

        const fileMb = file.size / (1024 * 1024)
        if (fileMb >= sizeLimitMB) {
            ElMessageBox.confirm(`文件体积不可以大于${sizeLimitMB}MB`)
            reject()
        }

        resolve({})
    })
}
export const getDictValue = (dict, label) => {
    const data = store.getters[dict]
    const obj = data?.find(item => item.label === label)
    const val = obj?.value
    return val
}

export async function copyText(text) {
  if (navigator.clipboard) {
    try {
      await navigator.clipboard.writeText(text) // 将文本写入剪贴板
      ElMessage.success('复制成功')
    } catch (err) {
      ElMessage.error('复制失败')
      console.error('复制失败: ', err)
    }
  } else {
  // 兼容旧浏览器
    const textarea = document.createElement('textarea')
    // textarea.style.display = 'none'
    textarea.value = text
    textarea.style.position = 'fixed' // 防止滚动到页面底部
    document.body.appendChild(textarea)
    // textarea.focus()
    textarea.select()
    try {
      const successful = document.execCommand('copy')
      ElMessage.success(successful ? '复制成功' : '复制失败，请手动复制。')
      // alert(successful ? '复制成功' : '复制失败，请手动复制。')
    } catch (err) {
      ElMessage.error('复制失败')
      console.error('复制失败:', err)
    }
    document.body.removeChild(textarea)
  }
}

// 模拟进度条
export const simulateProgress = (duration = 60000, callback) => {
    let progress = 0;
    const target = 99;
    const totalSteps = 50;
    const stepBase = target / totalSteps;
    const delay = Math.floor(duration / totalSteps);

    let currentStep = 0;

    function step() {
        if (currentStep >= totalSteps || progress >= target) {
            callback(target);
            return;
        }

        const variation = stepBase * 0.3; // 30% variation
        const stepAmount = stepBase + (Math.random() * variation - variation / 2);
        progress = Math.min(progress + stepAmount, target);
        callback(Math.floor(progress));
        currentStep++;

        setTimeout(step, delay);
    }

    step();
}

// 数字千位分隔符
export function formatNumberSeparator(num:number) {
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}
