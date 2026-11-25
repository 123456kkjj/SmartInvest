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
export default {
  namespaced: true,
  name: 'others',
  state: {
    stopTTSCount: 0, // 计算tts停止次数
    isMenuCollapse: false, // 左侧菜单是否收起
  },
  mutations: {
    updateDict(state: { [key: string]: any }, payload: { name: string, value: { [key: string]: any } }) {
      state[payload.name] = payload.value
    },
  },
  actions: {
  }
}

