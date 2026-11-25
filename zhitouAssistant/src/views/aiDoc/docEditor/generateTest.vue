<template>
    <el-button type="primary" class="test" @click="onTest">test</el-button>
</template>
<script lang="ts" setup>
import { defineProps } from 'vue'

const props = defineProps({
    streamArticle: Function,
})

function onTest() {
    const data = {
        "category": 2,
        "scene": "集会演讲",
        "title": "先进人员表彰",
        "keywords": [
            "表彰"
        ],
        "summary": "在今天的集会上，我们将隆重表彰在高速公路管理与服务工作中表现卓越的先进个人。这些同仁以高度的责任感和专业精神，为提升高速公路的安全性和通行效率做出了突出贡献。他们不仅在日常工作中勤勉尽责，面对突发情况时更是临危不乱，展现了极高的职业素养和个人能力。此次表彰旨在激励全体员工向先进学习，进一步弘扬爱岗敬业、勇于奉献的精神，推动整个团队向着更高的目标迈进。通过分享这些先进个人的事迹，我们希望能够在全行业内树立典范，促进服务水平的整体提升，确保广大司乘人员能够享受到更加安全、便捷、舒适的出行体验。同时，这也是对所有辛勤工作在一线员工的认可和支持，感谢他们在保障高速公路顺畅运行中的不懈努力。",
        "outline": [
            {
                "data": {
                    "content": [],
                    "id": "9d1aa77a-85f3-407a-a3c7-bb431f90f5b5",
                    "label": "先进人员表彰",
                    "text": "先进人员表彰",
                    "expand": true,
                    "isActive": false,
                    "uid": "ecb334f7-7cef-40c2-a351-c7e7d0928732"
                },
                "children": [
                    {
                        "data": {
                            "content": [],
                            "id": "475a3bee-4305-45d5-af6d-86fd265f404e",
                            "label": "一、 表彰背景与目的",
                            "text": "一、 表彰背景与目的",
                            "expand": true,
                            "isActive": false,
                            "uid": "8ca3d5fe-86cb-4fa0-a57d-26f5a8a75122"
                        },
                        "children": [
                            {
                                "data": {
                                    "content": [],
                                    "id": "68a9cb9e-6af8-4191-8225-498417f6d290",
                                    "label": "（一） 高速公路管理与服务的重要性",
                                    "text": "（一） 高速公路管理与服务的重要性",
                                    "expand": true,
                                    "isActive": false,
                                    "uid": "3104a367-82dd-46ea-8a61-fd99ef0bdd12"
                                },
                                "children": []
                            },
                            {
                                "data": {
                                    "content": [],
                                    "id": "aeb09a39-d5b8-4726-b5da-3981edd7932d",
                                    "label": "（二） 表彰活动的意义",
                                    "text": "（二） 表彰活动的意义",
                                    "expand": true,
                                    "isActive": false,
                                    "uid": "abd20606-51ad-47e7-b766-32eee60fb26f"
                                },
                                "children": []
                            }
                        ]
                    },
                    {
                        "data": {
                            "content": [],
                            "id": "44d90507-bbf2-47b9-bf8d-19ca14051b4d",
                            "label": "二、 先进个人的事迹介绍",
                            "text": "二、 先进个人的事迹介绍",
                            "expand": true,
                            "isActive": false,
                            "uid": "ccbff0b0-0998-4847-b496-d02bedc3146b"
                        },
                        "children": [
                            {
                                "data": {
                                    "content": [],
                                    "id": "4db37a91-c43c-45d2-8eed-3acddfffa16d",
                                    "label": "（一） 日常工作中的表现",
                                    "text": "（一） 日常工作中的表现",
                                    "expand": true,
                                    "isActive": false,
                                    "uid": "791fdf9f-4e24-4dc8-8cb0-506bb0f73881"
                                },
                                "children": []
                            },
                            {
                                "data": {
                                    "content": [],
                                    "id": "da8be30d-0b92-4b4d-b6ba-1f9b9171391b",
                                    "label": "（二） 应对突发事件的能力",
                                    "text": "（二） 应对突发事件的能力",
                                    "expand": true,
                                    "isActive": false,
                                    "uid": "b7cba652-6e6d-4b89-9a19-0688ad4b9485"
                                },
                                "children": []
                            }
                        ]
                    },
                    {
                        "data": {
                            "content": [],
                            "id": "c98d1e27-da8c-4886-bb83-4eb040dd0057",
                            "label": "三、 职业素养与个人品质",
                            "text": "三、 职业素养与个人品质",
                            "expand": true,
                            "isActive": false,
                            "uid": "3697f369-ee72-48ba-841e-5df377f6224f"
                        },
                        "children": [
                            {
                                "data": {
                                    "content": [],
                                    "id": "07217f9f-b932-4078-a32d-b8f5d7a56518",
                                    "label": "（一） 责任感与专业精神",
                                    "text": "（一） 责任感与专业精神",
                                    "expand": true,
                                    "isActive": false,
                                    "uid": "5e759299-6ee9-4909-bd68-7a798fa2b2f9"
                                },
                                "children": []
                            },
                            {
                                "data": {
                                    "content": [],
                                    "id": "a5a45bb6-b210-4695-8378-6520a99eea1b",
                                    "label": "（二） 爱岗敬业、勇于奉献的精神",
                                    "text": "（二） 爱岗敬业、勇于奉献的精神",
                                    "expand": true,
                                    "isActive": false,
                                    "uid": "f2651d47-5274-4d18-a2df-13454294152b"
                                },
                                "children": []
                            }
                        ]
                    },
                    {
                        "data": {
                            "content": [],
                            "id": "8bb511f6-d279-4353-9428-d7a1777e144c",
                            "label": "四、 表彰对团队的影响",
                            "text": "四、 表彰对团队的影响",
                            "expand": true,
                            "isActive": false,
                            "uid": "58e9a437-4c3e-4f5a-9c33-00e84de5f1d0"
                        },
                        "children": [
                            {
                                "data": {
                                    "content": [],
                                    "id": "304a2cd3-d271-40f4-a4e4-902b74377960",
                                    "label": "（一） 激励作用",
                                    "text": "（一） 激励作用",
                                    "expand": true,
                                    "isActive": false,
                                    "uid": "7a16a10a-a636-441f-8422-49002578293b"
                                },
                                "children": []
                            },
                            {
                                "data": {
                                    "content": [],
                                    "id": "21684ffd-4826-429f-94f6-889a6f0327a1",
                                    "label": "（二） 团队目标的提升",
                                    "text": "（二） 团队目标的提升",
                                    "expand": true,
                                    "isActive": false,
                                    "uid": "202a6608-011b-4f21-a468-5fdf7fb52755"
                                },
                                "children": []
                            }
                        ]
                    },
                    {
                        "data": {
                            "content": [],
                            "id": "f1c1c506-f87e-4254-b037-1e7e0f049e37",
                            "label": "五、 行业示范与未来展望",
                            "text": "五、 行业示范与未来展望",
                            "expand": true,
                            "isActive": false,
                            "uid": "f6a25715-928c-4c0e-a8e5-b568073ac4e3"
                        },
                        "children": [
                            {
                                "data": {
                                    "content": [],
                                    "id": "c6a1c1e3-0fb1-48a9-9e12-3d085db61c8f",
                                    "label": "（一） 树立行业典范",
                                    "text": "（一） 树立行业典范",
                                    "expand": true,
                                    "isActive": false,
                                    "uid": "5744f7b4-ea21-4362-9d16-e62b7a35567f"
                                },
                                "children": []
                            },
                            {
                                "data": {
                                    "content": [],
                                    "id": "4aac0f41-039d-4a9f-9165-decd3c17ee5f",
                                    "label": "（二） 促进服务水平整体提升",
                                    "text": "（二） 促进服务水平整体提升",
                                    "expand": true,
                                    "isActive": false,
                                    "uid": "4d19f34d-8cba-435e-a008-ab7e30e58c94"
                                },
                                "children": []
                            },
                            {
                                "data": {
                                    "content": [],
                                    "id": "22f705d1-9ac6-4dda-8263-e327e4ba90da",
                                    "label": "（三） 确保司乘人员的出行体验",
                                    "text": "（三） 确保司乘人员的出行体验",
                                    "expand": true,
                                    "isActive": false,
                                    "uid": "dd3daf35-cb33-4990-b908-d07e4900074d"
                                },
                                "children": []
                            }
                        ]
                    }
                ]
            }
        ]
    }
    sessionStorage.setItem('aiDocForm', JSON.stringify(data))
    props?.streamArticle()
}
</script>
<style lang="scss" scoped>
.test {
    position: absolute;
    right: 16px;
    top: 16px;
}
</style>
