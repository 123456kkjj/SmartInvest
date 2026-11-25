import { reactive } from "vue";

const pageData = reactive({
  form: [
    {
      label: "摘要",
      prop: "summary",
      placeholder: "请输入",
      type: "textarea",
      width: "100%",
      rows: 14,
      maxLength: 10000,
      iskeyup: true,
    },
  ],

  /** 表单验证 */
  rulesRef: {
    summary: [{ required: true, message: "必填" }],
  },
dataa:[
    {
        "children": [
            {
                "children": [
                    {
                        "children": [],
                        "data": {
                            "content": [],
                            "id": "4f363d6b-cc8f-4fcc-a44c-05976ad1c9c4",
                            "label": "（一） 背景介绍",
                            "text": "（一） 背景介绍"
                        }
                    },
                    {
                        "children": [],
                        "data": {
                            "content": [],
                            "id": "74c4b4b5-1a3c-492a-a330-5c011a022e99",
                            "label": "（二） 写作目的",
                            "text": "（二） 写作目的"
                        }
                    }
                ],
                "data": {
                    "content": [],
                    "id": "444348ce-bbfa-4be1-a14f-36a512c78f78",
                    "label": "一、 写作背景与目的",
                    "text": "一、 写作背景与目的"
                }
            },
            {
                "children": [
                    {
                        "children": [],
                        "data": {
                            "content": [],
                            "id": "1bf5cc6d-ba39-4a18-9e40-053b51581f43",
                            "label": "（一） 标题“66”的含义",
                            "text": "（一） 标题“66”的含义"
                        }
                    },
                    {
                        "children": [],
                        "data": {
                            "content": [],
                            "id": "2cb4de7e-7968-45d3-917a-cd20bd364306",
                            "label": "（二） 标题与内容的关系",
                            "text": "（二） 标题与内容的关系"
                        }
                    }
                ],
                "data": {
                    "content": [],
                    "id": "408f62b8-601a-4fc2-80ce-5f9aef1c0fdf",
                    "label": "二、 标题解析",
                    "text": "二、 标题解析"
                }
            },
            {
                "children": [
                    {
                        "children": [],
                        "data": {
                            "content": [],
                            "id": "da1e1e85-490c-490e-816f-7c6594f0bcfd",
                            "label": "（一） 摘要的主要观点",
                            "text": "（一） 摘要的主要观点"
                        }
                    },
                    {
                        "children": [],
                        "data": {
                            "content": [],
                            "id": "c24afeb7-654a-48ab-b5bb-28abf7cbfe1c",
                            "label": "（二） 摘要的关键信息",
                            "text": "（二） 摘要的关键信息"
                        }
                    }
                ],
                "data": {
                    "content": [],
                    "id": "2e58a1f7-fbee-4bb7-b6f8-78bdedec9809",
                    "label": "三、 摘要内容概述",
                    "text": "三、 摘要内容概述"
                }
            },
            {
                "children": [
                    {
                        "children": [],
                        "data": {
                            "content": [],
                            "id": "bb619e14-3931-4501-947c-deef36e312fb",
                            "label": "（一） 无关键词的原因分析",
                            "text": "（一） 无关键词的原因分析"
                        }
                    },
                    {
                        "children": [],
                        "data": {
                            "content": [],
                            "id": "b4a775e0-7a15-4fa6-9a4f-e2d61c7396b4",
                            "label": "（二） 如何从文章中提炼关键词",
                            "text": "（二） 如何从文章中提炼关键词"
                        }
                    }
                ],
                "data": {
                    "content": [],
                    "id": "d17aed58-de38-4d91-99ec-d6404160343e",
                    "label": "四、 关键词分析",
                    "text": "四、 关键词分析"
                }
            },
            {
                "children": [
                    {
                        "children": [],
                        "data": {
                            "content": [],
                            "id": "6c6614d8-baf8-44f9-bd06-2e26a33f86ba",
                            "label": "（一） 引言部分的撰写要点",
                            "text": "（一） 引言部分的撰写要点"
                        }
                    },
                    {
                        "children": [],
                        "data": {
                            "content": [],
                            "id": "27abdfd9-6a42-4fb5-8038-491a3a3b085f",
                            "label": "（二） 正文部分的结构安排",
                            "text": "（二） 正文部分的结构安排"
                        }
                    },
                    {
                        "children": [],
                        "data": {
                            "content": [],
                            "id": "8d4a73d6-6104-4c05-9c7a-1625ccecba48",
                            "label": "（三） 结论部分的撰写要点",
                            "text": "（三） 结论部分的撰写要点"
                        }
                    }
                ],
                "data": {
                    "content": [],
                    "id": "56c66652-4bdc-42c6-af58-5ca6cee45e96",
                    "label": "五、 写作结构与要点",
                    "text": "五、 写作结构与要点"
                }
            }
        ],
        "data": {
            "content": [],
            "id": "d09a8560-4b14-45cb-832a-0ef87fcc787f",
            "label": "66",
            "text": "66"
        },
        "istree": true
    }
],
  test1: {
    istree: true,
    data: {
      content: [],
      id: "d82be234-da17-44b3-8a76-105852886b21",
      label: "",
      text: "",
    },
    children: [{
      data: {
        content: [],
        id: "d82be234-da17-44b3-8a76-105852886b21",
        label: "",
        text: "",
      },
      children: [{
        data:{},
        children:[{}]
      }],
    }],
  },
  test2:
     "\n# XX公司智能办公系统建设项目投标文件\n\n## 封面\n## 目录\n\n一、资格性文件\n 1.1、企业法人营业执照副本复印件\n 1.2、资质证书复印件\n 1.3、安全生产许可证复印件\n 1.4、法定代表人身份证明\n 1.5、授权委托书及被授权人身份证明\n\n二、商务部分\n 2.1、公司简介\n 2.2、项目管理团队介绍\n 2.3、类似项目业绩证明\n 2.4、售后服务承诺\n 2.5、质量保证措施\n 2.6、进度计划及保障措施\n 2.7、项目风险管理与应对策略\n 2.8、项目管理方法与流程\n 2.9、合作供应商列表及资质\n\n三、报价部分\n 3.1、报价一览表\n 3.2、分项报价明细表\n 3.3、报价依据及说明\n 3.4、付款方式及条件\n\n四、技术部分\n 4.1、总体技术方案设计\n   4.1.1、项目背景及需求分析\n   4.1.2、系统总体架构设计\n   4.1.3、关键技术选型及说明\n 4.2、软件开发方案\n   4.2.1、系统功能模块划分\n   4.2.2、数据库设计\n   4.2.3、界面设计\n   4.2.4、应用部分方案\n 4.3、实施方案\n   4.3.1、实施步骤\n   4.3.2、时间规划\n   4.3.3、人员安排\n 4.4、培训方案\n   4.4.1、培训对象\n   4.4.2、培训内容\n   4.4.3、培训方式\n 4.5、维护服务方案\n   4.5.1、维护服务范围\n   4.5.2、维护服务响应时间\n   4.5.3、维护服务团队介绍\n\n五、其他要求响应部分\n 5.1、环保节能措施\n 5.2、安全防护措施\n 5.3、知识产权保护措施\n 5.4、保密协议\n```\n\n### 如何使用此模板\n1. **资格性文件**：根据招标文件的要求，列出所有必要的资格证明文件。\n2. **商务部分**：详细描述公司的基本情况、项目管理团队、类似项目的成功案例等。\n3. **报价部分**：提供详细的报价信息，包括总报价、分项报价及付款方式等。\n4. **技术部分**：详细描述技术方案，包括系统设计、软件开发、实施方案等。\n5. **其他要求响应部分**：根据招标文件的其他具体要求，如环保节能措施、安全防护措施等，逐一响应。\n\n如果您可以提供具体的招标文件内容或关键部分，我可以进一步优化这个大纲以更好地满足您的需求。请提供具体的信息以便我为您提供更精确的帮助。"
,
test3:`# 标书框架

## 封面与目录

## 资格性文件
### 公司介绍
### 公司资质证书
#### ISO/IEC27001：2013信息安全管理体系认证证书
#### ISO9001：2015国际质量管理体系认证证书
#### ISO14001：2015国际环境管理体系认证证书
#### ISO45001:2018职业健康安全管理体系认证
#### ISO22301:2019业务连续性管理体系认证证书
#### ISO28000:2007供应链安全管理体系认证证书
#### 知识产权管理体系认证证书
#### AAA两化融合管理体系评定证书
#### 星级售后服务认证证书
### 业绩证明
#### 业绩证明清单
#### 业绩证明
##### 广州空铁融合示范区数字经济产业园区数字化政务服务平台项目
##### 广州市从化区智慧城市建设项目
##### 二手船交易数据库及船舶价格评估系统模型
##### 中国银行广东省分行授信风险预警系统对公客户质量分析项目
### 软著、专利及兼容性证书
#### 悟道知识中台软著
#### 数据标注平台软著
#### 算法开发软著
#### 人工智能应用部署平台软著
#### 异构算力平台软著
#### AI中台平台软著
#### 大语言模型的训练方法及装置、计算机设备和存储介质专利
#### 华为昇腾技术认证
#### 海光生态兼容性认证
#### 沐曦兼容性认证
### 营业执照

## 商务部分
### 联合体投标
#### 资格证明文件
#### 共同投标协议
#### 牵头方及各方拟承担的工作和责任
### 投标文件格式
#### 正本
#### 电子文件
#### 副本
### 投标语言
#### 中文书写
#### 支持资料或印刷的资料
##### 中文翻译本

## 技术部分
### 总体技术方案设计
#### 技术方案概述
#### 技术路线图
#### 关键技术点
### 总体架构
#### 架构设计
#### 架构图
#### 架构说明
### 软件开发
#### 开发计划
#### 开发流程
#### 应用部分方案
##### 各项应用功能说明
##### 应用集成方案
### 实施方案
#### 实施计划
#### 实施步骤
#### 实施保障措施

## 报价部分
### 投标文件编写
#### 投标函
#### 开标一览表（报价表）
#### 投标分项报价表

## 配合招标要求的其他部分
### 货物技术指标
#### 主要技术指标
#### 性能详细说明
### 备件和专用工具
#### 备件清单
#### 专用工具清单
#### 备件和专用工具的货源及现行价格
### 技术规格响应
#### 技术规格响应说明
#### 偏差和例外声明`,
test4:`# 标书框架

## 封面
## 目录

### 资格性文件
#### 公司介绍
#### 公司资质证书
- ISO/IEC27001：2013信息安全管理体系认证证书
- ISO9001：2015国际质量管理体系认证证书
- ISO14001：2015国际环境管理体系认证证书
- ISO45001:2018职业健康安全管理体系认证
- ISO22301:2019业务连续性管理体系认证证书
- ISO28000:2007供应链安全管理体系认证证书
- 知识产权管理体系认证证书
- AAA两化融合管理体系评定证书
- 星级售后服务认证证书
#### 业绩证明
- 业绩证明清单
- 业绩证明
  - 广州空铁融合示范区数字经济产业园区数字化政务服务平台项目
  - 广州市从化区智慧城市建设项目
  - 二手船交易数据库及船舶价格评估系统模型
  - 中国银行广东省分行授信风险预警系统对公客户质量分析项目
#### 软著、专利及兼容性证书
- 悟道知识中台软著
- 数据标注平台软著
- 算法开发软著
- 人工智能应用部署平台软著
- 异构算力平台软著
- AI中台平台软著
- 大语言模型的训练方法及装置、计算机设备和存储介质专利
- 华为昇腾技术认证
- 海光生态兼容性认证
- 沐曦兼容性认证
#### 营业执照

### 商务部分
#### 投标函
#### 开标一览表
#### 投标分项报价表
#### 合同履行能力
#### 联合体投标信息
- 资格证明文件
- 共同投标协议
- 牵头方及各方拟承担的工作和责任
#### 文件签署
#### 文件格式
- 正本、副本和电子文件
- PDF格式要求
- U盘或光盘要求
#### 投标语言
#### 节点时间
- 截止日期

### 技术部分
#### 总体技术方案设计
##### 技术指标和性能
- 主要技术指标
- 具体参数值
##### 技术规格响应
- 技术规格响应说明
- 偏差和例外声明
##### 技术规格标准
- 工艺、材料和设备标准
##### 实施方案
- 运输、安装
- 技术支持
- 培训
- 其他服务
##### 应用方案
- 软件开发方案
  - 应用部分方案

### 报价部分
#### 报价表
- 货物
- 服务
- 各项费用
#### 报价准确性
- 确保报价准确无误

### 其他要求响应部分
#### 配套服务
#### 配件和专用工具
- 清单
- 货源及现行价格
#### 风险警示
- 模糊条款注意事项
- 文件真实性确认`
,
test5 :[
    {
        "content": [],
        "id": "fontcompletion-1753059738468-711041-8031427-6166918",
        "label": "标书框架",
        "text": "标书框架",
        "expand": true,
        "isActive": false,
        "uid": "937a67e3-aba8-47df-b9a3-c74ed509adb4",
        "level": 0
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-5712065-3692819-5632504",
        "label": "封面与目录",
        "text": "封面与目录",
        "expand": true,
        "isActive": false,
        "uid": "abce9483-fd91-4dbb-801b-20cace4f0349",
        "level": 1
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-2363928-2584979-8829338",
        "label": "不编号",
        "text": "不编号",
        "expand": true,
        "isActive": false,
        "uid": "55e42c27-34f2-468c-bd4a-67f66303b414",
        "level": 2
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-5882482-6450993-2797165",
        "label": "资格性文件",
        "text": "资格性文件",
        "expand": true,
        "isActive": false,
        "uid": "97c3d7d5-01f1-4231-882e-45c748d0a3a0",
        "level": 2
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-4990908-8576727-4394889",
        "label": "公司介绍",
        "text": "公司介绍",
        "expand": true,
        "isActive": false,
        "uid": "9f25d06c-12e7-4844-8fc3-2d2a020bf08d",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-1217670-8456843-2219859",
        "label": "公司资质证书",
        "text": "公司资质证书",
        "expand": true,
        "isActive": false,
        "uid": "a097e746-2c8b-418b-aef6-2c16ae8c3be6",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-9349980-8825063-7743937",
        "label": "ISO/IEC27001：2013信息安全管理体系认证证书",
        "text": "ISO/IEC27001：2013信息安全管理体系认证证书",
        "expand": true,
        "isActive": false,
        "uid": "c70583d9-febc-499e-b49e-dd6a5315f49c",
        "level": 4
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-5384635-8063818-8974161",
        "label": "SO9001：2015国际质量管理体系认证证书",
        "text": "SO9001：2015国际质量管理体系认证证书",
        "expand": true,
        "isActive": false,
        "uid": "6a1b1a05-8e44-49fb-940a-7af9708399c2",
        "level": 5
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-3573929-6096487-613028",
        "label": "ISO14001：2015国际环境管理体系认证证书",
        "text": "ISO14001：2015国际环境管理体系认证证书",
        "expand": true,
        "isActive": false,
        "uid": "da236f07-ffd8-4b89-9076-c10dd2616412",
        "level": 6
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-8038084-1749973-7010558",
        "label": "ISO45001:2018职业健康安全管理体系认证",
        "text": "ISO45001:2018职业健康安全管理体系认证",
        "expand": true,
        "isActive": false,
        "uid": "21e728fc-13ae-4bfd-bc93-ec374148fb63",
        "level": 7
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-1612800-5184164-1255466",
        "label": "ISO22301:2019业务连续性管理体系认证证书",
        "text": "ISO22301:2019业务连续性管理体系认证证书",
        "expand": true,
        "isActive": false,
        "uid": "e56dcff3-7af1-493b-bd89-2d25bc0bc5d6",
        "level": 8
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-6190909-3971350-7068122",
        "label": "ISO28000:2007供应链安全管理体系认证证书",
        "text": "ISO28000:2007供应链安全管理体系认证证书",
        "expand": true,
        "isActive": false,
        "uid": "a90ffef1-0ac7-4d36-9927-7afb9d33a9ce",
        "level": 9
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-9619085-1437680-5445845",
        "label": "知识产权管理体系认证证书",
        "text": "知识产权管理体系认证证书",
        "expand": true,
        "isActive": false,
        "uid": "72971f97-e2b1-4558-97e7-e052492e261d",
        "level": 10
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-8486688-6244470-758555",
        "label": "AAA两化融合管理体系评定证书",
        "text": "AAA两化融合管理体系评定证书",
        "expand": true,
        "isActive": false,
        "uid": "eb9f5e55-729f-4de3-b37d-8faa62bc9b86",
        "level": 11
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-8106398-8162237-5928683",
        "label": "星级售后服务认证证书",
        "text": "星级售后服务认证证书",
        "expand": true,
        "isActive": false,
        "uid": "78e750fc-8ed8-477f-91df-7f0e46536402",
        "level": 12
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-75019-9361620-8819904",
        "label": "业绩证明",
        "text": "业绩证明",
        "expand": true,
        "isActive": false,
        "uid": "81548a2d-91ec-4386-89fe-81efd0549a59",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-8378515-3449526-8214134",
        "label": "业绩证明清单",
        "text": "业绩证明清单",
        "expand": true,
        "isActive": false,
        "uid": "2992c9c8-a10a-4b9d-bb00-387b7134a387",
        "level": 4
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-4495235-5206772-3885656",
        "label": "业绩证明",
        "text": "业绩证明",
        "expand": true,
        "isActive": false,
        "uid": "7fd54354-3926-48b0-943c-42ab4806c59b",
        "level": 5
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-1388491-8588809-3787376",
        "label": "广州空铁融合示范区数字经济产业园区数字化政务服务平台项目",
        "text": "广州空铁融合示范区数字经济产业园区数字化政务服务平台项目",
        "expand": true,
        "isActive": false,
        "uid": "e8de01ce-dab2-4edc-bcd7-784c41234dde",
        "level": 6
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-1311022-141333-7623015",
        "label": "广州市从化区智慧城市建设项目",
        "text": "广州市从化区智慧城市建设项目",
        "expand": true,
        "isActive": false,
        "uid": "f57aacb7-b338-413b-8eb3-134af5227102",
        "level": 7
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-5201235-958714-310627",
        "label": "二手船交易数据库及船舶价格评估系统模型",
        "text": "二手船交易数据库及船舶价格评估系统模型",
        "expand": true,
        "isActive": false,
        "uid": "56dc7f0f-f884-4a6d-a083-88532b692f54",
        "level": 8
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-7054730-4074164-2038342",
        "label": "中国银行广东省分行授信风险预警系统对公客户质量分析项目",
        "text": "中国银行广东省分行授信风险预警系统对公客户质量分析项目",
        "expand": true,
        "isActive": false,
        "uid": "53cd7661-75d3-4901-88cc-e3c7bf0977e0",
        "level": 9
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-2427908-5290513-2215294",
        "label": "软著、专利及兼容性证书",
        "text": "软著、专利及兼容性证书",
        "expand": true,
        "isActive": false,
        "uid": "ce51a4bf-cbd8-4a70-9594-39eda517452c",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-9023045-3453792-7147641",
        "label": "悟道知识中台软著",
        "text": "悟道知识中台软著",
        "expand": true,
        "isActive": false,
        "uid": "d280636b-cc68-420c-aa72-70593e33afdd",
        "level": 4
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-8477115-3881092-6130455",
        "label": "数据标注平台软著",
        "text": "数据标注平台软著",
        "expand": true,
        "isActive": false,
        "uid": "229807d7-d401-4483-82fe-98e5f7334702",
        "level": 5
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-2574046-8487110-8863502",
        "label": "算法开发软著",
        "text": "算法开发软著",
        "expand": true,
        "isActive": false,
        "uid": "b5cf17e9-77e9-4d00-806b-7745f256aa5e",
        "level": 6
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-6257771-2115984-1557143",
        "label": "人工智能应用部署平台软著",
        "text": "人工智能应用部署平台软著",
        "expand": true,
        "isActive": false,
        "uid": "e62b8739-9ab9-45cf-9de1-b1b8f3ce3209",
        "level": 7
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-1034646-2546030-6238882",
        "label": "异构算力平台软著",
        "text": "异构算力平台软著",
        "expand": true,
        "isActive": false,
        "uid": "8b6a5ca9-f373-4230-b680-1d024039a4ce",
        "level": 8
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-3752661-9001358-3191550",
        "label": "AI中台平台软著",
        "text": "AI中台平台软著",
        "expand": true,
        "isActive": false,
        "uid": "841d5400-d662-4d8f-a2ff-7d8817e8cfea",
        "level": 9
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-415849-5925005-2663980",
        "label": "专利：大语言模型的训练方法及装置、计算机设备和存储介质",
        "text": "专利：大语言模型的训练方法及装置、计算机设备和存储介质",
        "expand": true,
        "isActive": false,
        "uid": "e532747c-1d98-47df-8cc5-e0ef3d982711",
        "level": 10
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-1475083-5763012-1383977",
        "label": "华为昇腾技术认证",
        "text": "华为昇腾技术认证",
        "expand": true,
        "isActive": false,
        "uid": "812b3e90-4c15-4018-ad3f-3298f1644a21",
        "level": 11
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-3839616-5251098-1162687",
        "label": "海光生态兼容性认证",
        "text": "海光生态兼容性认证",
        "expand": true,
        "isActive": false,
        "uid": "5fe651ac-9287-49e8-8484-2f2d9ca99583",
        "level": 12
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-2737444-9987713-3027965",
        "label": "沐曦兼容性认证",
        "text": "沐曦兼容性认证",
        "expand": true,
        "isActive": false,
        "uid": "4e41c98a-87c7-4d2f-a86c-809ce20d7884",
        "level": 13
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-648566-800954-2022540",
        "label": "营业执照",
        "text": "营业执照",
        "expand": true,
        "isActive": false,
        "uid": "996a0e44-14f6-40b9-9a80-6a289b536ff1",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-7226719-8020619-161151",
        "label": "商务部分",
        "text": "商务部分",
        "expand": true,
        "isActive": false,
        "uid": "445ace89-f31f-4f94-bbc4-fa777b4603e5",
        "level": 2
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-2555989-6765352-2081974",
        "label": "投标人资格要求",
        "text": "投标人资格要求",
        "expand": true,
        "isActive": false,
        "uid": "4cb0c3f3-5f2d-47fc-9fbe-38bdebb79ca3",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-7442239-8559283-1494428",
        "label": "资格证明文件",
        "text": "资格证明文件",
        "expand": true,
        "isActive": false,
        "uid": "ab010060-5ccb-49e4-bf79-f748d8253e90",
        "level": 4
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-6196884-4269064-7840988",
        "label": "联合体资格证明（如有）",
        "text": "联合体资格证明（如有）",
        "expand": true,
        "isActive": false,
        "uid": "f20c7642-3ac1-4492-b663-d06dbb1a2aaa",
        "level": 5
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-154187-6514771-9428794",
        "label": "投标文件编制",
        "text": "投标文件编制",
        "expand": true,
        "isActive": false,
        "uid": "9d30e245-7635-4393-b4f5-77aab3c1d5f2",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-2004381-9781959-6060078",
        "label": "投标函",
        "text": "投标函",
        "expand": true,
        "isActive": false,
        "uid": "b1bd6e22-db3d-46ea-8e6d-b740cd1e8fcf",
        "level": 4
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-733954-973627-7902047",
        "label": "开标一览表",
        "text": "开标一览表",
        "expand": true,
        "isActive": false,
        "uid": "4d6f6ffa-f14a-460a-870c-933998aef7bf",
        "level": 5
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-5193608-4706127-3281137",
        "label": "投标分项报价表",
        "text": "投标分项报价表",
        "expand": true,
        "isActive": false,
        "uid": "3996ed3b-62e6-496e-93b9-c13a4493e57c",
        "level": 6
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-2147876-2263335-7559697",
        "label": "其他内容",
        "text": "其他内容",
        "expand": true,
        "isActive": false,
        "uid": "041c9df7-b41f-43ef-95be-d7dcda971ec7",
        "level": 7
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-8603758-7770299-1039820",
        "label": "投标文件递交",
        "text": "投标文件递交",
        "expand": true,
        "isActive": false,
        "uid": "5516e5e4-bc15-4b22-9925-4d44edf487d6",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-3906904-3318990-6421980",
        "label": "电子投标文件递交",
        "text": "电子投标文件递交",
        "expand": true,
        "isActive": false,
        "uid": "96612ed3-c3d1-4d98-a487-ae16c380ca5b",
        "level": 4
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-6034964-7280733-2865791",
        "label": "电子签名确认",
        "text": "电子签名确认",
        "expand": true,
        "isActive": false,
        "uid": "f7fa3efd-ef8e-4e23-ae99-aa37f73abed2",
        "level": 5
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-2910403-4750358-2706264",
        "label": "投标文件式样和签署",
        "text": "投标文件式样和签署",
        "expand": true,
        "isActive": false,
        "uid": "fd405a96-d0db-4829-b008-155ecb7d0a7f",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-6533826-4294787-1521681",
        "label": "投标文件正本",
        "text": "投标文件正本",
        "expand": true,
        "isActive": false,
        "uid": "50c73080-87cd-4d2c-a98a-ed363d644439",
        "level": 4
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-1467930-9860879-6030283",
        "label": "电子文件",
        "text": "电子文件",
        "expand": true,
        "isActive": false,
        "uid": "a6cb637c-516e-4e1e-ae0b-32720a2b5fad",
        "level": 5
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-6266358-9052967-5960975",
        "label": "投标文件副本",
        "text": "投标文件副本",
        "expand": true,
        "isActive": false,
        "uid": "3eeb8a22-e45a-4182-8697-ca7502948586",
        "level": 6
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-912391-7268635-9150021",
        "label": "投标文件递交时间",
        "text": "投标文件递交时间",
        "expand": true,
        "isActive": false,
        "uid": "f9a051ad-9ca6-4c3b-ac5d-f0e9464199ba",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-9167611-1029378-1463810",
        "label": "截止日期",
        "text": "截止日期",
        "expand": true,
        "isActive": false,
        "uid": "ed115adc-c261-43d9-8df7-3ed759241260",
        "level": 4
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-9728884-4886935-7154875",
        "label": "技术部分",
        "text": "技术部分",
        "expand": true,
        "isActive": false,
        "uid": "7eb51175-7bfb-45a0-856b-75b694d596a3",
        "level": 2
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-723643-3976019-929409",
        "label": "总体技术方案设计",
        "text": "总体技术方案设计",
        "expand": true,
        "isActive": false,
        "uid": "0a86bad8-09b3-4d01-8cdd-7f5ceae637aa",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-6284992-8400350-7618798",
        "label": "总体架构",
        "text": "总体架构",
        "expand": true,
        "isActive": false,
        "uid": "566a47ff-7216-4aea-9234-587909074d49",
        "level": 4
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-5476026-9694026-3449888",
        "label": "软件开发",
        "text": "软件开发",
        "expand": true,
        "isActive": false,
        "uid": "606c64f0-1cc9-48a1-a270-c6d0bf5b43ed",
        "level": 5
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-8568634-1750087-8512568",
        "label": "应用方案",
        "text": "应用方案",
        "expand": true,
        "isActive": false,
        "uid": "d9687db0-4945-4d30-813e-8b77e121b6a3",
        "level": 6
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-3288417-6777494-7378849",
        "label": "实施方案",
        "text": "实施方案",
        "expand": true,
        "isActive": false,
        "uid": "788879d5-4cd0-43c6-9066-bc3854e00252",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-9659674-8032446-1150913",
        "label": "报价部分",
        "text": "报价部分",
        "expand": true,
        "isActive": false,
        "uid": "17cd4743-995a-4ad3-bc86-7362bb7e66d4",
        "level": 2
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-5143580-3882646-3241004",
        "label": "报价表",
        "text": "报价表",
        "expand": true,
        "isActive": false,
        "uid": "7fb2cedb-6621-4696-aa5f-34ca564e95b3",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-2929667-1890979-5419630",
        "label": "详细报价",
        "text": "详细报价",
        "expand": true,
        "isActive": false,
        "uid": "bd7a2799-798e-49b7-a9a3-e84f61befaa2",
        "level": 4
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-4775404-1803448-3715897",
        "label": "风险警示",
        "text": "风险警示",
        "expand": true,
        "isActive": false,
        "uid": "684b2e9f-f177-4049-b6b7-b44b5317f06b",
        "level": 2
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-2360563-6400829-6976976",
        "label": "模糊条款说明",
        "text": "模糊条款说明",
        "expand": true,
        "isActive": false,
        "uid": "be845124-fa7c-4a31-b33b-116fd0e8f895",
        "level": 3
    },
    {
        "content": [],
        "id": "fontcompletion-1753059738468-2985316-8363137-4390028",
        "label": "文件格式检查",
        "text": "文件格式检查",
        "expand": true,
        "isActive": false,
        "uid": "6e4b3418-c34f-4975-8fcb-c267abda38aa",
        "level": 4
    }
],
test :`# 智能投标文件架构方案

## 封面
## 目录

一、资格性文件
  1.1、企业资质证明
  1.2、项目负责人及团队成员资质
  1.3、过往业绩证明
  1.4、质量管理体系认证
  1.5、安全管理体系认证

二、商务部分
  2.1、公司简介
  2.2、项目实施计划
  2.3、售后服务保障措施
  2.4、付款方式及进度安排
  2.5、风险控制措施

三、报价部分
  3.1、分项报价表
  3.2、总价汇总表
  3.3、报价明细及依据

四、技术部分
  4.1、总体技术方案设计
    4.1.1、项目背景分析
    4.1.2、需求分析
    4.1.3、解决方案概述
  4.2、总体架构
    4.2.1、系统架构设计
    4.2.2、网络架构设计
    4.2.3、数据架构设计
  4.3、软件开发
    4.3.1、功能模块设计
    4.3.2、应用部分方案
    4.3.3、用户界面设计
  4.4、实施方案
    4.4.1、项目组织架构
    4.4.2、时间计划表
    4.4.3、质量控制措施
    4.4.4、风险管理措施

五、其他要求响应部分
  5.1、环境保护措施
  5.2、节能减排方案
  5.3、应急处理预案
  5.4、知识产权保护
  5.5、合同条款响应`
});
export default pageData;
