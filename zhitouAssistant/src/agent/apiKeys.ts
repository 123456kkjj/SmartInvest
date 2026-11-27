/**
 * 智能体应用 ApiKey 集中配置
 * 说明：前端不再直连外部 Dify 平台，这些 Key 仅作为 Authorization 传给后端内置的
 * 智能体网关（/v1/**），需与后端 agent.apps.*.api-key 保持一致。
 */
export const DifyBidApiKey = 'Bearer app-QyoBESOLxk6ERl7fVkqGmSaW' // 标书解析
export const DifyKeyApiKey = 'Bearer app-kkZnzqUqNYRMK3EhL25cyuZq' // 关键信息提取
export const DifyOutlineApiKey = 'Bearer app-29TCGhf0sQe7ohSxnjrUq1Ty' // 大纲生成
export const DifyWriteApiKey = 'Bearer app-nGz9tTd4Fi2FCmnQiqgZsiS0' // 标书智写
export const DifyPolishApiKey = 'Bearer app-LyuNfMqiY98pxs1KyTRRdoJw' // AI润色
export const DifyCheckApiKey = 'Bearer app-E6js9KmnMA4YYfk1j4tt4WG1' // AI校对
export const DifyReviewApiKey = 'Bearer app-nbxfexKWHYuOxTGaV5brreMv' // AI审查
export const DifyFillApiKey = 'Bearer app-D7aX28z42hcOOxLV67dPLgEG' // 模板填充
export const DifyAnswerApiKey = 'Bearer app-J0lewLGUebckkQUTIEgOtk4W' // 智能回答助手
