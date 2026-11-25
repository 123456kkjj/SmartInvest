/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-08-13 11:09:20
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-08-18 15:14:45
 * @FilePath: \zhitouAssistant\src\views\aiDoc\docEditor\components\service\cataloguePageService.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import { reactive } from "vue";

const pageData = reactive({
  defaultProps: {
    children: "children",
    label: "label",
  },
  catalog: [], //树节点目录
  test: [
    {
      children: [
        {
          children: [
            {
              children: [
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-3743637-4277447-2667428",
                      label: "1.1.1 营业执照/法人证书复印件",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-5384867-780712-8700232",
                      label: "1.1.2 总公司授权书（如适用）",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-2847312-3247160-9491417",
                      label: "1.1.3 投标人资格声明函",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-2058661-8595948-129417",
                      label: "1.1.4 非联合体投标声明",
                    },
                  ],
                  id: "fontcompletion-1755073243354-8242103-5663961-3731247",
                  label: "1.1 营业执照及相关资质",
                },
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-8733691-3089251-6250788",
                      label: "1.2.1 信用中国查询记录（投标截止日前）",
                    },
                  ],
                  id: "fontcompletion-1755073243354-5804627-5946973-5570299",
                  label: "1.2 信用证明",
                },
              ],
              id: "fontcompletion-1755073243354-8258321-9972998-3365299",
              label: "资格性文件",
            },
            {
              children: [
                {
                  children: [],
                  id: "fontcompletion-1755073243354-2171527-8652837-3484258",
                  label: "2.1 公司简介",
                },
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-7221635-3288616-4757433",
                      label: "2.2.1 ISO9001质量管理体系认证",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-5306839-8915091-3006580",
                      label: "2.2.2 ISO27001信息安全管理认证",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-3936922-2694689-3684586",
                      label: "2.2.3 其他相关资质证书",
                    },
                  ],
                  id: "fontcompletion-1755073243354-910373-2494538-3528262",
                  label: "2.2 资质证书",
                },
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-3944406-9011167-5505602",
                      label: "2.3.1 交货期承诺（30日历天）",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-4748092-3299998-4958827",
                      label: "2.3.2 售后服务方案（1/4/48响应）",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-2376294-626655-3895467",
                      label: "2.3.3 培训计划（1周/2人）",
                    },
                  ],
                  id: "fontcompletion-1755073243354-7557105-5822659-9859771",
                  label: "2.3 履约承诺",
                },
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-8872672-7342137-4417795",
                      label: "2.4.1 预付款30%响应",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-2951708-2038168-6167393",
                      label: "2.4.2 进度款65%响应",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-6072622-4241616-546085",
                      label: "2.4.3 尾款5%响应",
                    },
                  ],
                  id: "fontcompletion-1755073243354-2036236-8225132-7890306",
                  label: "2.4 付款方式响应",
                },
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-2945443-1197540-6185495",
                      label: "2.5.1 同类项目案例清单",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-7915150-2107261-4206951",
                      label: "2.5.2 典型项目证明材料",
                    },
                  ],
                  id: "fontcompletion-1755073243354-3337638-2990758-9715143",
                  label: "2.5 业绩证明",
                },
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-5312682-1876714-8533807",
                      label: "2.6.1 软件著作权证书",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-9869581-3165114-4582346",
                      label: "2.6.2 相关专利证书",
                    },
                  ],
                  id: "fontcompletion-1755073243354-2713270-4938543-2562994",
                  label: "2.6 知识产权",
                },
              ],
              id: "fontcompletion-1755073243354-8646883-6100095-5794579",
              label: "商务部分",
            },
            {
              children: [
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-1897926-4955528-5510163",
                      label: "3.1.1 项目需求理解",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-2193196-8344523-1319842",
                      label: "3.1.2 政务场景适配分析",
                    },
                  ],
                  id: "fontcompletion-1755073243354-9903167-2868457-9911693",
                  label: "3.1 技术应答总述",
                },
                {
                  children: [
                    {
                      children: [
                        {
                          children: [],
                          id: "fontcompletion-1755073243354-8013655-3072475-26833",
                          label: "3.2.1.1 国产化证明（非OEM）",
                        },
                        {
                          children: [],
                          id: "fontcompletion-1755073243354-3441395-9319374-2503700",
                          label: "3.2.1.2 关键参数响应（标▲项）",
                        },
                        {
                          children: [],
                          id: "fontcompletion-1755073243354-7926251-5514875-1788740",
                          label: "3.2.1.3 白皮书及内部结构图",
                        },
                      ],
                      id: "fontcompletion-1755073243354-9446508-2600115-6154206",
                      label: "3.2.1 AI节点服务器配置",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-4580534-7301180-3246179",
                      label: "3.2.2 应用服务器配置",
                    },
                  ],
                  id: "fontcompletion-1755073243354-3105880-5270115-1704442",
                  label: "3.2 硬件配置方案",
                },
                {
                  children: [
                    {
                      children: [
                        {
                          children: [],
                          id: "fontcompletion-1755073243354-2723581-2108618-9946933",
                          label: "3.3.1.1 核心功能实现（标▲项）",
                        },
                        {
                          children: [],
                          id: "fontcompletion-1755073243354-1176925-6294141-1788225",
                          label: "3.3.1.2 模型管理机制",
                        },
                      ],
                      id: "fontcompletion-1755073243354-2094097-661325-7424116",
                      label: "3.3.1 人工智能管理平台",
                    },
                    {
                      children: [
                        {
                          children: [],
                          id: "fontcompletion-1755073243354-9792318-8028973-119886",
                          label: "3.3.2.1 PPT生成助手实现",
                        },
                        {
                          children: [],
                          id: "fontcompletion-1755073243354-3952864-3437224-6484838",
                          label: "3.3.2.2 办公助手功能清单",
                        },
                      ],
                      id: "fontcompletion-1755073243354-2830012-4841367-3860162",
                      label: "3.3.2 AI应用模块开发",
                    },
                  ],
                  id: "fontcompletion-1755073243354-2996033-4905088-4066478",
                  label: "3.3 软件功能方案",
                },
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-7980964-3316378-1259117",
                      label: "3.4.1 湛江国资门户对接",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-7152486-3450081-9010484",
                      label: "3.4.2 数据交互标准",
                    },
                  ],
                  id: "fontcompletion-1755073243354-5631384-6703315-2217769",
                  label: "3.4 系统集成方案",
                },
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-3637664-1980381-1889574",
                      label: "3.5.1 30天实施路线图",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-8624051-8569948-587050",
                      label: "3.5.2 部署调试方案",
                    },
                  ],
                  id: "fontcompletion-1755073243354-6846351-563723-434662",
                  label: "3.5 实施计划",
                },
                {
                  children: [],
                  id: "fontcompletion-1755073243354-2125342-8904630-8948164",
                  label: "3.6 技术偏离表",
                },
              ],
              id: "fontcompletion-1755073243354-8482948-3678730-4207004",
              label: "技术部分",
            },
            {
              children: [
                {
                  children: [],
                  id: "fontcompletion-1755073243354-2928786-3914456-3469487",
                  label: "4.1 开标一览表（单独密封）",
                },
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-609355-6997133-6428209",
                      label: "4.2.1 硬件设备明细报价",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-9254721-3990615-431531",
                      label: "4.2.2 软件系统开发报价",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-602900-5871353-4734641",
                      label: "4.2.3 服务费用构成",
                    },
                  ],
                  id: "fontcompletion-1755073243354-2665626-4961244-6505292",
                  label: "4.2 分项报价明细",
                },
              ],
              id: "fontcompletion-1755073243354-5049464-4625483-8961920",
              label: "报价部分",
            },
            {
              children: [
                {
                  children: [],
                  id: "fontcompletion-1755073243354-7769334-5463668-5019368",
                  label: "5.1 投标文件签署页",
                },
                {
                  children: [],
                  id: "fontcompletion-1755073243354-9510235-9275487-9690858",
                  label: "5.2 投标保证金凭证",
                },
                {
                  children: [
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-367319-8904492-2486026",
                      label: "5.3.1 服务器检测报告",
                    },
                    {
                      children: [],
                      id: "fontcompletion-1755073243354-3522508-6480979-3966695",
                      label: "5.3.2 软件功能截图",
                    },
                  ],
                  id: "fontcompletion-1755073243354-8556915-9265630-4536267",
                  label: "5.3 技术证明文件",
                },
              ],
              id: "fontcompletion-1755073243354-5833532-7764631-1317799",
              label: "其他文件",
            },
            {
              children: [],
              id: "fontcompletion-1755073243354-5254341-5144088-4666864",
              label: "封装要求",
            },
          ],
          id: "fontcompletion-1755073243354-4037955-2230455-6781012",
          label: "封面与目录",
        },
      ],
      id: "fontcompletion-1755073243354-7971662-203564-3272916",
      label: "标书框架",
    },
  ],
});
export default pageData;
