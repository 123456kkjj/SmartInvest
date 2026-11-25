/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-07-14 15:01:39
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-07-31 13:37:37
 * @FilePath: \zhitouAssistant\src\utils\header.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import CryptoJS from "crypto-js";
import moment from 'moment'
import axios, { AxiosRequestConfig, AxiosResponse } from 'axios';

export const getUuid = () => {
  const s = [];
  const hexDigits = "0123456789abcdef";
  for (let i = 0; i < 36; i++) {
    s[i] = hexDigits.substr(Math.floor(Math.random() * 0x10), 1);
  }
  s[14] = "4"; // bits 12-15 of the time_hi_and_version field to 0010
  s[19] = hexDigits.substr((s[19] & 0x3) | 0x8, 1); // bits 6-7 of the clock_seq_hi_and_reserved to 01
  s[8] = s[13] = s[18] = s[23] = "-";

  const uuid = s.join("");
  return uuid;
};
export const userID = '0000000000000299'; //用户ID
export const agentID = '1309'; //应用id
const accessKey = '10f3017d84174c87843784be75b85ac8'; //访问密钥
const SecretKey = 'cad8726c2b434bac8da04e23bf08420f'; //私密密钥
const uuid = getUuid(); //请求ID，字符串，调用方自行生成的UUID。
const time = moment(new Date()).format('YYYYMMDDHHmmss') //请求时间，字符串，时间格式：yyyyMMddHHmmss。

const daiSign = CryptoJS.HmacSHA1(uuid.toString() + ':' + time.toString(), SecretKey);
const sign = daiSign.toString(CryptoJS.enc.Hex); //请求签名，用于身份认证。
const Apikey = 'Bearer app-r9rnim76rwkvYvjvPFp7Km1N'

export const DifyOutlineApikey = 'Bearer app-1BezXiztbQEQ1RU2d30Pwroj' //只有大纲--工作流
export const DifyRequireApikey = 'Bearer app-d3JRwrQ7QmiIHBCAMSCJLo4V' //只有要求--对话形式
export const DifyApiKey = 'Bearer app-r9rnim76rwkvYvjvPFp7Km1N' // 大纲和要求--对话
export const DifyApiKeyCon = 'Bearer app-0G0RneeRcaJsfBDXW4zUDYiS' // 生成标书内容--对话
export const DifyStepApiKey = 'Bearer app-b8LYlCPZW0v2oJUTvv9l5fxF'  // 大纲和要求分段提取--对话
export const DifyBidApiKey = 'Bearer app-QyoBESOLxk6ERl7fVkqGmSaW' // 标书解析
export const DifyKeyApiKey = 'Bearer app-kkZnzqUqNYRMK3EhL25cyuZq' // 关键信息提取
export const DifyOutlineApiKey = 'Bearer app-29TCGhf0sQe7ohSxnjrUq1Ty' // 大纲生成
export const DifyWriteApiKey = 'Bearer app-nGz9tTd4Fi2FCmnQiqgZsiS0' // 标书智写
export const DifyPolishApiKey = 'Bearer app-LyuNfMqiY98pxs1KyTRRdoJw' // AI润色
export const DifyCheckApiKey = 'Bearer app-E6js9KmnMA4YYfk1j4tt4WG1' // AI校对
export const DifyReviewApiKey = 'Bearer app-nbxfexKWHYuOxTGaV5brreMv' // AI校对
export const DifyFillApiKey = 'Bearer app-D7aX28z42hcOOxLV67dPLgEG' // 模板填充
export const DifyAnswerApiKey = 'Bearer app-J0lewLGUebckkQUTIEgOtk4W' // 智能回答助手

export const getHeader = () => {
  return {
    // 'Request-Id': uuid,
    // 'Request-Time': time,
    // 'Access-Key': accessKey,
    // 'Access-Sign': sign,
    // Authorization: Apikey
  }
}

export const axiosWithHeaders = (config: AxiosRequestConfig) => {
  // const headers = getHeader();
  return axios({
    ...config,
    headers: {
      ...config.headers,
      // ...headers
    }
  });
};

