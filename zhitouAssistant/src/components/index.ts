/*
 * @Copyright: 广电运通 版权所有
 *
 *  警告：
 * 本源代码所有权归广电运通(下称“运通公司”)所有，已采取保密措施加以保护。  受《中华人民共和国刑法》、《反不正当竞争法》和《国家工商行政管理局关于禁止侵犯商业秘密行为的若干规定》等相关法律法规的保护。未经本公司书面许可，任何人披露、使用或者允许他人使用本源代码，必将受到相关法律的严厉惩罚。
 *
 *  Warning:
 *  The ownership of this source code belongs to GRG banking Co., Ltd.(GRG banking referred to as 'the company'),which is protected by the criminal law of the People's Republic of China, the anti unfair competition law and theprovisions of the State Administration for Industry and Commerce on prohibiting the infringement of business secrets, etc.Without the written permission of the company, anyone who discloses, uses or allows others to use this source codewill be severely punished by the relevant laws.
 */

import SystemMenus from '@/components/layout/SystemMenus.vue'  
import selectDict from '@/components/select/selectDict.vue'  
import searcher from '@/components/page/searcher.vue'
import scroller from '@/components/page/scroller.vue'
import titler from '@/components/page/titler.vue'
import page from '@/components/page/index.vue'
import list from '@/components/page/list.vue'
import pager from '@/components/page/pager.vue'
import gTable from '@/components/gTable/table.vue'
import gTableColumn from '@/components/gTable/tableColumn.vue'
import gSimpleForm from '@/components/simpleForm/index.vue' /** 全局表单 用于新增编辑*/ 
import gCard from '@/components/gCard/gCard.vue'
import gSimpleSelectTable from '@/components/gSimpleSelectTable/index.vue'
import gSelectionTable from '@/components/gSelectionTable/index.vue'
import gBtnUpload from '@/components/gBtnUpload.vue' //按钮上传
import gAnalysisFiles from '@/components/gAnalysisUpload/components/analysisFiles.vue'
import gAnalysisUpload from '@/components/gAnalysisUpload/index.vue'
import gFileInfo from '@/components/gAnalysisUpload/components/fileInfo.vue'
import gAvatarUpload from '@/components/gAvatarUpload.vue' //图片上传
import gPreviewPDF from '@/components/previewDialog/previewPDF.vue'
import gPreviewMD from '@/components/previewDialog/previewMD.vue'
import gLeftMenu from '@/components/gLeftMenu/leftMenu.vue'
import gMinioUpload from '@/components/gMinioUpload.vue' //minio前端直传
import gButtonList from '@/components/gTable/buttonList.vue' //操作列按钮列表
import gFormText from '@/components/gFormText.vue' //详情展示
import gImgPage from '@/components/gImgPage.vue' //图片分页，并且查看大图
import gVideoPage from '@/components/gVideoPage.vue'
import gPie from '@/components/statistics/pie/pie.vue' //饼形图
import gBar from '@/components/statistics/bar/bar.vue' //柱状图
import gIconSelect from '@/components/gIconSelect.vue'
import gCheckbox from '@/components/simpleForm/checkbox.vue'; // 复选框
import gMdRender from '@/components/gMdRender/index.vue';
import gStep from '@/components/gStep.vue'
import gCustomCheckbox from '@/components/simpleForm/customCheckbox.vue'
import gPictureCheckbox from '@/components/simpleForm/pictureCheckbox.vue'
import gLineCheckbox from '@/components/simpleForm/lineCheckbox.vue'
import gSegmented from '@/components/segmented.vue'
import gPageBack from '@/components/page/pageBack.vue';
import gRichText from '@/components/gRichText/index.vue';
import gPageBrand from '@/components/gPageBrand.vue'
import gIcon from '@/components/icon/index.vue'
import gTabs from '@/components/gTabs/index.vue'
import gLoadingDialog from '@/components/gLoadingDialog/index.vue'
import gRichTextView from '@/components/gRichTextView/index.vue'
import gEditorTinymce from '@/components/gEditorTinymce/index.vue'
export default { 
    gTable,
    searcher,
    scroller,
    titler,
    list,
    pager,
    page,
    gTableColumn,
    selectDict,
    gSimpleForm,
    gCard,
    gSimpleSelectTable,
    gSelectionTable,
    gBtnUpload,
    gPreviewPDF,
    gPreviewMD,
    gLeftMenu,
    gMinioUpload,
    gButtonList,
    gAvatarUpload,
    gFormText,
    gImgPage,
    gVideoPage,
    gPie,
    gBar,
    gIconSelect,
    SystemMenus,
    gCheckbox,
    gMdRender,
    gStep,
    gCustomCheckbox,
    gPictureCheckbox,
    gSegmented,
    gPageBack,
    gRichText,
    gAnalysisUpload,
    gPageBrand,
    gIcon,
    gLineCheckbox,
    gAnalysisFiles,
    gFileInfo,
    gTabs,
    gLoadingDialog,
    gRichTextView,
    gEditorTinymce,
};