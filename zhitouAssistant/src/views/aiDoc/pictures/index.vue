<template>
    <page>
        <div class="pictures-page">
            <!-- 左侧图库列表 -->
            <div class="lib-sidebar">
                <div class="lib-sidebar-content">
                    <div class="sidebar-header">
                        <span class="tit">图库</span>
                    </div>
                    <div class="lib-list" v-loading="page.libLoading" element-loading-background="transparent">
                        <template v-if="page.libList.length">
                            <div class="lib-item" v-for="lib in page.libList" :key="lib.id"
                                :class="[page.currentLibraryId === lib.id && 'active']"
                                @click="selectLibrary(lib)">
                                <img class="lib-folder" src="@/assets/img/brand/folder-pigeon.svg" alt="" />
                                <div class="lib-info">
                                    <div class="name">{{ lib.libraryName }}</div>
                                    <div class="time">{{ lib.createTime || '' }}</div>
                                </div>
                                <el-dropdown trigger="click" @command="(cmd) => onLibCommand(cmd, lib)">
                                    <span class="more" @click.stop><el-icon><MoreFilled /></el-icon></span>
                                    <template #dropdown>
                                        <el-dropdown-menu>
                                            <el-dropdown-item command="rename">重命名</el-dropdown-item>
                                            <el-dropdown-item command="delete">删除</el-dropdown-item>
                                        </el-dropdown-menu>
                                    </template>
                                </el-dropdown>
                            </div>
                            <div class="list-end">--没有更多数据了--</div>
                        </template>
                        <div class="lib-empty" v-else-if="!page.libLoading">
                            <img src="@/assets/img/brand/empty-pigeon.svg" alt="" />
                            <p>暂无数据</p>
                        </div>
                    </div>
                    <div class="sidebar-footer">
                        <div class="btn-create" @click="openLibraryModal('create')">
                            <span class="plus">+</span>新建图库
                        </div>
                    </div>
                </div>
            </div>

            <!-- 右侧图片区 -->
            <div class="lib-content no-lib" v-if="!page.currentLibraryId">
                <img class="empty-img" src="@/assets/img/brand/empty-pigeon.svg" alt="" />
                <p>{{ page.libList.length ? '暂无图片，请先选择图库' : '暂无图片，请先创建图库' }}</p>
            </div>
            <div class="lib-content" v-else>
                <div class="upload-row">
                    <!-- 卡片1：点击上传图片 -->
                    <div class="upload-card card-img" @click="fileInputRef?.click()">
                        <img class="up-icon" src="@/assets/img/brand/pic-upload-icon.svg" alt="" />
                        <div class="up-texts">
                            <div class="up-main">点击上传图片</div>
                            <div class="up-tip">单个文件大小不超过5MB，支持以下文件格式：PNG、JPG、JPEG，每次上传5个</div>
                        </div>
                        <img class="up-arrow" src="@/assets/img/brand/arrow-jade.svg" alt="" />
                    </div>
                    <!-- 卡片2：文档抽图 -->
                    <div class="upload-card card-doc" :class="[page.docBusy && 'busy']" @click="!page.docBusy && docInputRef?.click()">
                        <img class="up-icon" src="@/assets/img/brand/pic-doc-icon.svg" alt="" />
                        <div class="up-texts">
                            <div class="up-main">{{ page.docBusy ? '正在抽取中…' : '文档抽图' }}</div>
                            <div class="up-tip">文件大小不超过50MB，支持以下文件格式：.docx、.doc</div>
                        </div>
                        <img class="up-arrow" src="@/assets/img/brand/arrow-gold.svg" alt="" />
                    </div>
                </div>

                <input type="file" ref="fileInputRef" accept=".png,.jpg,.jpeg" multiple style="display:none" @change="handleFiles" />
                <input type="file" ref="docInputRef" accept=".doc,.docx" style="display:none" @change="handleDocFile" />

                <div class="img-list-part">
                    <!-- 图片工具栏：全选 / 批量删除 -->
                    <div class="img-toolbar" v-if="page.imgList.length">
                        <el-checkbox :model-value="isAllChecked" @change="toggleSelectAll">全选</el-checkbox>
                        <span class="divider"></span>
                        <span class="sel-count">已选{{ page.selectedIds.length }}张</span>
                        <div class="toolbar-btns">
                            <el-button type="primary" @click="deleteSelected">
                                <img class="btn-icon" src="@/assets/img/aiDoc/pictures/icon_trash_white.png" alt="" />删除选中项
                            </el-button>
                            <el-button class="btn-del-fail" @click="deleteFailed">
                                <img class="btn-icon" src="@/assets/img/aiDoc/pictures/icon_warn_blue.png" alt="" />删除失败项
                            </el-button>
                        </div>
                    </div>

                    <div class="img-area" v-loading="page.imgLoading" element-loading-background="transparent">
                        <div class="img-grid" v-if="page.imgList.length">
                            <div class="img-card" v-for="(img, fi) in page.imgList" :key="img.id"
                                :class="[isSelected(img.id) && 'selected']"
                                @click="previewImage(fi)">
                                <img class="img-thumb" :src="imgSrc(img.url)" :alt="img.imageName"
                                    @error="markFailed(img.id)" @load="unmarkFailed(img.id)" />
                                <span class="img-check" :class="[isSelected(img.id) && 'checked']" @click.stop="toggleSelect(img)"></span>
                                <div class="img-foot">
                                    <span class="img-name" :title="img.imageName">{{ img.imageName }}</span>
                                    <el-icon class="dl-icon" @click.stop="downloadImage(img)"><Download /></el-icon>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <!-- 图片预览 -->
                <el-image-viewer v-if="page.previewVisible" :url-list="previewList"
                    :initial-index="page.previewIndex" teleported
                    @close="page.previewVisible = false"
                    @switch="(i) => page.previewIndex = i" />
            </div>
        
        </div>

        <!-- 新增/编辑图库弹窗（沿用知识库弹窗样式） -->
        <el-dialog v-model="page.modalVisible" :title="page.editingLibraryId ? '编辑图库' : '新增图库'"
            :width="600" class="lib-dialog" :close-on-click-modal="false">
            <div class="modal-card">
                <el-form label-position="left" label-width="90px">
                    <el-form-item required label="图库名称:">
                        <el-input v-model="form.libraryName" placeholder="请输入图库名称" maxlength="100" show-word-limit @keydown.enter="submitLibrary" />
                    </el-form-item>
                    <el-form-item label="图库描述:">
                        <el-input v-model="form.libraryDesc" type="textarea" placeholder="请输入图库描述" maxlength="500" show-word-limit :rows="4" />
                    </el-form-item>
                </el-form>
            </div>
            <template #footer>
                <div class="modal-footer">
                    <el-button type="primary" :loading="page.modalLoading" @click="submitLibrary">保存</el-button>
                    <el-button @click="page.modalVisible = false">取消</el-button>
                </div>
            </template>
        </el-dialog>
    </page>
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, ref, toRefs } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
    imageLibraryPageQuery,
    imageLibraryCreate,
    imageLibraryUpdate,
    imageLibraryDel,
    imageLibraryImagePageQuery,
    imageLibraryImageUpload,
    imageLibraryImageExtract,
    imageLibraryImageDel,
} from './service/api'

const MAX_FILE_SIZE = 5 * 1024 * 1024 // 单张图片 5MB
const MAX_FILE_COUNT = 5 // 每次最多 5 张
const ALLOW_EXT = ['png', 'jpg', 'jpeg']
const MAX_DOC_SIZE = 50 * 1024 * 1024 // 文档 50MB
const ALLOW_DOC_EXT = ['doc', 'docx']

export default defineComponent({
    name: 'pictures',
    setup() {
        const fileInputRef = ref<HTMLInputElement>()
        const docInputRef = ref<HTMLInputElement>()
        const state = reactive({
            page: {
                libLoading: false,
                libList: [] as any[],
                libTotal: 0,
                currentLibraryId: null as any,
                currentLibraryName: '',
                imgLoading: false,
                imgList: [] as any[],
                docBusy: false,
                modalVisible: false,
                modalLoading: false,
                editingLibraryId: null as any,
                selectedIds: [] as any[], // 已选中的图片 id
                failedIds: [] as any[], // 加载失败的图片 id
                previewVisible: false, // 图片预览弹层
                previewIndex: 0,
            },
            form: {
                libraryName: '',
                libraryDesc: '',
            },
        })

        // ====== 图库列表 ======
        const loadLibraries = () => {
            state.page.libLoading = true
            imageLibraryPageQuery({ pageNo: 1, pageSize: 100, keyword: '' }).then((res?: any) => {
                state.page.libList = res?.records || []
                state.page.libTotal = res?.total || state.page.libList.length
            }).catch(() => {
                state.page.libList = []
            }).finally(() => {
                state.page.libLoading = false
            })
        }
        const selectLibrary = (lib) => {
            state.page.currentLibraryId = lib.id
            state.page.currentLibraryName = lib.libraryName
            state.page.selectedIds = []
            state.page.failedIds = []
            loadImages()
        }
        // 图库条目右侧"..."操作
        const onLibCommand = (cmd, lib) => {
            if (cmd === 'rename') openLibraryModal('edit', lib)
            else if (cmd === 'delete') deleteLibrary(lib)
        }

        // ====== 新增/编辑图库 ======
        const openLibraryModal = (mode, lib?: any) => {
            state.page.editingLibraryId = mode === 'edit' ? lib.id : null
            state.form.libraryName = mode === 'edit' ? lib.libraryName : ''
            state.form.libraryDesc = mode === 'edit' ? (lib.libraryDesc || '') : ''
            state.page.modalVisible = true
        }
        const submitLibrary = () => {
            const name = state.form.libraryName.trim()
            if (!name) {
                ElMessage.warning('请输入图库名称')
                return
            }
            const body = { libraryName: name, libraryDesc: state.form.libraryDesc.trim() }
            state.page.modalLoading = true
            const req = state.page.editingLibraryId
                ? imageLibraryUpdate(state.page.editingLibraryId, body)
                : imageLibraryCreate(body)
            req.then((res?: any) => {
                if (res?.code === 200) {
                    ElMessage.success(state.page.editingLibraryId ? '修改成功' : '新建成功')
                    state.page.modalVisible = false
                    loadLibraries()
                }
                else {
                    ElMessage.error(res?.msg || '操作失败')
                }
            }).finally(() => {
                state.page.modalLoading = false
            })
        }
        const deleteLibrary = (lib) => {
            ElMessageBox.confirm('确认删除该图库及其所有图片？', '提示').then(() => {
                imageLibraryDel({ ids: [lib.id] }).then((res?: any) => {
                    if (res?.code === 200) {
                        if (state.page.currentLibraryId === lib.id) {
                            state.page.currentLibraryId = null
                            state.page.currentLibraryName = ''
                            state.page.imgList = []
                        }
                        ElMessage.success('删除成功')
                        loadLibraries()
                    }
                    else {
                        ElMessage.error(res?.msg || '删除失败')
                    }
                })
            }).catch(() => {})
        }

        // ====== 图片列表 ======
        const loadImages = () => {
            if (!state.page.currentLibraryId) return
            state.page.imgLoading = true
            imageLibraryImagePageQuery({ libraryId: state.page.currentLibraryId, pageNo: 1, pageSize: 100 }).then((res?: any) => {
                state.page.imgList = res?.records || []
                state.page.selectedIds = []
                state.page.failedIds = []
            }).catch(() => {
                state.page.imgList = []
            }).finally(() => {
                state.page.imgLoading = false
            })
        }
        const imgSrc = (url = '') => {
            if (!url) return ''
            if (url.startsWith('http')) return url
            const host = process.env.VUE_APP_APIHOST || ''
            // 接口地址为绝对路径时，图片地址拼接服务源
            if (host.startsWith('http')) {
                try {
                    return new URL(host).origin + url
                }
                catch (e) {
                    return url
                }
            }
            return url
        }

        // ====== 上传图片 ======
        const handleFiles = (e) => {
            const files = Array.from(e.target.files || []) as File[]
            e.target.value = '' // 允许重复选择同一文件
            if (!state.page.currentLibraryId) {
                ElMessage.warning('请先选择图库')
                return
            }
            if (!files.length) return
            if (files.length > MAX_FILE_COUNT) {
                ElMessage.warning(`每次最多上传 ${MAX_FILE_COUNT} 张图片`)
                return
            }
            for (const f of files) {
                const ext = (f.name.split('.').pop() || '').toLowerCase()
                if (!ALLOW_EXT.includes(ext)) {
                    ElMessage.warning(`仅支持 PNG/JPG/JPEG：${f.name}`)
                    return
                }
                if (f.size > MAX_FILE_SIZE) {
                    ElMessage.warning(`单个文件不能超过 5MB：${f.name}`)
                    return
                }
            }
            const fd = new FormData()
            fd.append('libraryId', state.page.currentLibraryId)
            files.forEach(f => fd.append('files', f))
            imageLibraryImageUpload(fd).then((res?: any) => {
                if (res?.code === 200) {
                    ElMessage.success('上传成功')
                    loadImages()
                }
                else {
                    ElMessage.error(res?.msg || '上传失败')
                }
            })
        }

        // ====== 文档抽图 ======
        const handleDocFile = (e) => {
            const file = e.target.files && e.target.files[0]
            e.target.value = '' // 允许重复选择同一文件
            if (!state.page.currentLibraryId) {
                ElMessage.warning('请先选择图库')
                return
            }
            if (!file) return
            if (state.page.docBusy) {
                ElMessage.warning('正在抽取中，请稍候…')
                return
            }
            const ext = (file.name.split('.').pop() || '').toLowerCase()
            if (!ALLOW_DOC_EXT.includes(ext)) {
                ElMessage.warning(`仅支持 .docx / .doc 文档：${file.name}`)
                return
            }
            if (file.size > MAX_DOC_SIZE) {
                ElMessage.warning('文档大小不能超过 50MB')
                return
            }
            const fd = new FormData()
            fd.append('libraryId', state.page.currentLibraryId)
            fd.append('file', file)
            state.page.docBusy = true
            ElMessage.info('正在抽取文档图片，请稍候…')
            imageLibraryImageExtract(fd).then((res?: any) => {
                if (res?.code === 200) {
                    ElMessage.success(res.data || res.msg || '抽取成功')
                    loadImages()
                }
                else {
                    ElMessage.error(res?.msg || '抽取失败')
                }
            }).finally(() => {
                state.page.docBusy = false
            })
        }

        // ====== 图片选择 / 批量删除 ======
        const isSelected = (id) => state.page.selectedIds.includes(id)
        const toggleSelect = (img) => {
            const idx = state.page.selectedIds.indexOf(img.id)
            if (idx > -1) state.page.selectedIds.splice(idx, 1)
            else state.page.selectedIds.push(img.id)
        }
        const isAllChecked = computed(() => {
            return state.page.imgList.length > 0 && state.page.selectedIds.length === state.page.imgList.length
        })
        const toggleSelectAll = (checked) => {
            state.page.selectedIds = checked ? state.page.imgList.map(img => img.id) : []
        }
        // 图片加载失败标记（用于"删除失败项"）
        const markFailed = (id) => {
            if (!state.page.failedIds.includes(id)) state.page.failedIds.push(id)
        }
        const unmarkFailed = (id) => {
            const idx = state.page.failedIds.indexOf(id)
            if (idx > -1) state.page.failedIds.splice(idx, 1)
        }
        const deleteImages = (ids, confirmText) => {
            ElMessageBox.confirm(confirmText, '提示').then(() => {
                imageLibraryImageDel({ ids }).then((res?: any) => {
                    if (res?.code === 200) {
                        ElMessage.success('删除成功')
                        loadImages()
                    }
                    else {
                        ElMessage.error(res?.msg || '删除失败')
                    }
                })
            }).catch(() => {})
        }
        const deleteSelected = () => {
            const ids = state.page.selectedIds
            if (!ids.length) {
                ElMessage.warning('请先勾选要删除的图片')
                return
            }
            deleteImages([...ids], `确认删除选中的 ${ids.length} 张图片？`)
        }
        const deleteFailed = () => {
            const ids = state.page.failedIds
            if (!ids.length) {
                ElMessage.info('暂无加载失败的图片')
                return
            }
            deleteImages([...ids], `确认删除 ${ids.length} 张加载失败的图片？`)
        }
        // 下载图片
        const downloadImage = (img) => {
            const a = document.createElement('a')
            a.href = imgSrc(img.url)
            a.download = img.imageName || 'image'
            a.target = '_blank'
            document.body.appendChild(a)
            a.click()
            a.remove()
        }
        // 点击图片预览（可左右切换、缩放）
        const previewList = computed(() => state.page.imgList.map(img => imgSrc(img.url)))
        const previewImage = (index) => {
            state.page.previewIndex = index
            state.page.previewVisible = true
        }

        onMounted(() => {
            loadLibraries()
        })
        return {
            ...toRefs(state),
            fileInputRef,
            docInputRef,
            loadLibraries,
            selectLibrary,
            onLibCommand,
            openLibraryModal,
            submitLibrary,
            deleteLibrary,
            loadImages,
            imgSrc,
            handleFiles,
            handleDocFile,
            isSelected,
            toggleSelect,
            isAllChecked,
            toggleSelectAll,
            markFailed,
            unmarkFailed,
            deleteSelected,
            deleteFailed,
            downloadImage,
            previewList,
            previewImage,
        }
    },
})
</script>
<style lang="scss" scoped>
.pictures-page {
    display: flex;
    gap: 12px;
    height: 100%;
    margin: 0 16px;
    box-sizing: border-box;
    background: rgba(241,245,251,0.8);
    border-radius: 12px;
    overflow: hidden;
}
// 左侧图库
.lib-sidebar {
    display: flex;
    flex-direction: column;
    width: 400px;
    min-width: 320px;
    background: #FBFCFE;;
    box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
    border: 1px solid #E0E6F9;
    border-radius: 12px;
    overflow: hidden;
    .lib-sidebar-content {
        position: relative;
        isolation: isolate;
        flex: 1;
        min-height: 0;
        display: flex;
        flex-direction: column;
        padding: 7px;
        box-sizing: border-box;
        &::before {
            content: '';
            position: absolute;
            inset: 0;
            z-index: -1;
            background: #F4F8FF;
            border-radius: 12px;
            filter: blur(10px);
        }
    }
    .sidebar-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 22px 24px 14px 12px;
        .tit {
            position: relative;
            padding-left: 14px;
            font-size: 18px;
            font-weight: 600;
            color: #1D2B4F;
            &::before {
                content: '';
                position: absolute;
                left: 0;
                top: 50%;
                transform: translateY(-50%);
                width: 5px;
                height: 18px;
                background: #2B6CF6;
            }
        }
    }
    .lib-list {
        flex: 1;
        overflow-y: auto;
        overflow-x: hidden;
        padding: 0 12px 12px;
        .lib-empty {
            height: 100%;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            img {
                width: 420px;
                max-width: none;
            }
            p {
                margin: -80px 0 0;
                font-size: 16px;
                color: #475F84;
            }
        }
        .lib-item {
            position: relative;
            display: flex;
            align-items: center;
            margin-bottom: 10px;
            padding: 7px 14px;
            border-radius: 6px;
            background: #FFF;
            cursor: pointer;
            transition: background .15s ease;
            &:hover {
                background: #F8FAFF;
            }
            &.active {
                background: #E7F0FE;
                &::before {
                    content: '';
                    position: absolute;
                    left: 0;
                    top: 50%;
                    transform: translateY(-50%);
                    width: 4px;
                    height: 56px;
                    border-radius: 6px 0 0 6px;
                    background: #2B6CF6;
                }
            }
            .lib-folder {
                width: 40px;
                margin-right: 10px;
            }
            .lib-info {
                flex: 1;
                min-width: 0;
            }
            .name {
                font-size: 15px;
                font-weight: 600;
                color: #1D2129;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
            }
            .time {
                margin-top: 4px;
                font-size: 13px;
                color: #B0B3B8;
            }
            .more {
                display: flex;
                align-items: center;
                padding: 4px;
                color: #86909C;
                outline: none;
                &:hover {
                    color: #2B6CF6;
                }
            }
        }
        .list-end {
            padding: 12px 0;
            text-align: center;
            font-size: 13px;
            color: #B0B3B8;
        }
    }
    .sidebar-footer {
        padding: 12px 0 32px;
        .btn-create {
            margin: 0 auto;
            width: 258px;
            height: 52px;
            display: flex;
            align-items: center;
            justify-content: center;
            background: url('@/assets/img/aiDoc/pictures/create_btn_bg.png') no-repeat center center;
            background-size: 100% 100%;
            color: #FFFFFF;
            font-size: 16px;
            cursor: pointer;
            transition: opacity 0.3s ease;
            &:hover {
                opacity: 0.85;
            }
            .plus {
                margin-right: 8px;
                font-size: 20px;
                font-weight: 600;
                line-height: 1;
            }
        }
    }
}
// 右侧内容
.lib-content {
    flex: 1;
    overflow-y: auto;
    padding: 22px 24px;
    background: #FBFCFF;
    border: 1px solid #E0E6F9;
    border-radius: 12px;
    &.no-lib {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        .empty-img {
            width: 560px;
            max-width: none;
        }
        p {
            margin: -90px 0 0;
            font-size: 16px;
            color: #475F84;
        }
    }
    .upload-row {
        display: flex;
        flex-wrap: wrap;
        gap: 16px;
        margin-bottom: 16px;
        .upload-card {
            flex: 1 1 0%;
            display: flex;
            align-items: center;
            // 允许收缩，保证窄屏下两张卡片始终同一行
            min-width: 0;
            min-height: 156px;
            padding: 22px 28px;
            box-sizing: border-box;
            border-radius: 12px;
            background-repeat: no-repeat;
            background-position: center center;
            background-size: 100% 100%;
            cursor: pointer;
            transition: box-shadow .2s ease;
            &.busy {
                opacity: .6;
                pointer-events: none;
            }
            .up-icon {
                width: 64px;
                height: 64px;
                margin-right: 16px;
            }
            .up-texts {
                flex: 1;
                min-width: 0;
            }
            .up-main {
                font-size: 17px;
                font-weight: 600;
            }
            .up-tip {
                margin-top: 8px;
                font-size: 13px;
                color: #86909C;
                line-height: 1.7;
                overflow: hidden;
                display: -webkit-box;
                -webkit-line-clamp: 2;
                -webkit-box-orient: vertical;
            }
            .up-arrow {
                width: 10px;
                height: auto;
                flex-shrink: 0;
                margin-left: 16px;
            }
        }
        // 窄屏下缩小卡片内边距与图标，避免内容拥挤
        @media (max-width: 1500px) {
            .upload-card {
                padding: 16px 18px;
                .up-icon {
                    width: 48px;
                    height: 48px;
                    margin-right: 10px;
                    flex-shrink: 0;
                }
                .up-arrow {
                    margin-left: 8px;
                }
            }
        }
        .card-img {
            background-image: url('@/assets/img/aiDoc/pictures/pic_upload_bg.png');
            &:hover {
                box-shadow: 0 4px 14px rgba(43, 108, 246, 0.14);
            }
            .up-main {
                color: #2B6CF6;
            }
        }
        .card-doc {
            background-image: url('@/assets/img/aiDoc/pictures/pic_doc_bg.png');
            &:hover {
                box-shadow: 0 4px 14px rgba(123, 93, 199, 0.14);
            }
            .up-main {
                color: #7B5DC7;
            }
        }
    }
    .img-list-part {
        background: #FFFFFF;
        border-radius: 12px 12px 12px 12px;
        border: 1px solid #E0E6F9;
        min-height: 600px;
    }
    // 图片工具栏：全选 / 已选数量 / 批量操作
    .img-toolbar {
        display: flex;
        align-items: center;
        margin-bottom: 16px;
        padding: 14px 16px;
        background: #EFF4FE;
        border-radius: 8px 8px 0 0;
        .divider {
            width: 1px;
            height: 14px;
            margin: 0 14px;
            background: #D5DCE8;
        }
        .sel-count {
            font-size: 14px;
            color: #4E5969;
        }
        .toolbar-btns {
            margin-left: auto;
            display: flex;
            gap: 12px;
            .el-button + .el-button {
                margin-left: 0;
            }
            .btn-icon {
                width: 14px;
                height: 14px;
                margin-right: 4px;
                vertical-align: -2px;
            }
            .btn-del-fail {
                background: #FFF;
                border-color: #2B6CF6;
                color: #2B6CF6;
                &:hover {
                    background: #F0F5FF;
                    color: #2B6CF6;
                }
            }
        }
    }
    .img-area {
        min-height: 200px;
        padding: 0 16px;
    }
    .img-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
        gap: 16px;
        .img-card {
            position: relative;
            border-radius: 10px;
            overflow: hidden;
            background: #F2F3F5;
            aspect-ratio: 16 / 9;
            cursor: pointer;
            &.selected {
                box-shadow: 0 0 0 2px #2B6CF6;
            }
            .img-thumb {
                display: block;
                width: 100%;
                height: 100%;
                object-fit: cover;
            }
            // 右上角选择框：未选白底，选中蓝色对勾
            .img-check {
                position: absolute;
                top: 8px;
                right: 8px;
                width: 18px;
                height: 18px;
                border-radius: 4px;
                background: rgba(255, 255, 255, 0.95);
                border: 1px solid #D5DBE8;
                box-sizing: border-box;
                &.checked {
                    border-color: transparent;
                    background: url('@/assets/img/aiDoc/pictures/checkbox_checked.png') no-repeat center center;
                    background-size: 100% 100%;
                }
            }
            // 底部文件名 + 下载
            .img-foot {
                position: absolute;
                left: 0;
                right: 0;
                bottom: 0;
                display: flex;
                align-items: center;
                padding: 16px 10px 6px;
                background: linear-gradient(180deg, transparent 0%, rgba(0, 0, 0, 0.55) 100%);
                .img-name {
                    flex: 1;
                    min-width: 0;
                    font-size: 13px;
                    color: #FFF;
                    overflow: hidden;
                    text-overflow: ellipsis;
                    white-space: nowrap;
                }
                .dl-icon {
                    margin-left: 8px;
                    font-size: 15px;
                    color: #FFF;
                    cursor: pointer;
                    &:hover {
                        opacity: 0.8;
                    }
                }
            }
        }
    }
}
// 新增/编辑图库弹窗的白色表单面板与居中按钮（沿用知识库弹窗模式）
.modal-card {
    background: #FFF;
    border-radius: 8px;
    padding: 32px 24px 8px;
}
.modal-footer {
    display: flex;
    justify-content: center;
}
/* ===== 信鸽智投 · 图片库 ===== */
.pictures-page {
    background: transparent;
    gap: 14px;
}
.lib-sidebar {
    background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
    border-color: #D8EEE7;
    border-radius: 18px;
    box-shadow: 0 28px 50px -40px rgba(7, 86, 66, .45);
    .lib-sidebar-content::before {
        background: #F2FDF9;
    }
    .sidebar-header .tit {
        color: #0B2A24;
        &::before {
            border-radius: 3px;
            background: linear-gradient(180deg, #00795C, #00A97F 55%, #C9A227);
        }
    }
    .lib-item {
        border-radius: 12px;
        border: 1px solid transparent;
        box-shadow: 0 8px 18px -22px rgba(7, 86, 66, .4);
        &:hover {
            background: #F2FDF9;
        }
        &.active {
            background: #ECFDF7;
            border-color: #B9ECDC;
            box-shadow: 0 0 0 3px rgba(0, 169, 127, .08);
            &::before {
                width: 4px;
                height: 42px;
                border-radius: 4px;
                background: linear-gradient(180deg, #00795C, #00A97F 55%, #19C6C6);
            }
        }
        .lib-folder {
            width: 38px;
        }
        .name { color: #123A32; }
        .time { color: #8AA9A0; }
        .more:hover { color: #00795C; }
    }
    .list-end { color: #A0BDB4; }
    .lib-empty p { color: #5A7B73; }
    .lib-empty {
        img { width: 240px; max-width: 80%; }
        p { margin: 8px 0 0; color: #5A7B73; }
    }
    .sidebar-footer .btn-create {
        width: 100%;
        max-width: 300px;
        height: 48px;
        border-radius: 12px;
        background: linear-gradient(120deg, #00795C 0%, #00A97F 48%, #19C6C6 100%);
        box-shadow: inset 0 1px 0 rgba(255, 255, 255, .45), inset 0 0 0 1px rgba(232, 195, 106, .22), 0 16px 28px -16px rgba(0, 121, 92, .6);
        font-weight: 600;
        letter-spacing: .06em;
    }
}
.lib-content {
    background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
    border-color: #D8EEE7;
    border-radius: 18px;
    box-shadow: 0 28px 50px -40px rgba(7, 86, 66, .45);
    &.no-lib {
        .empty-img {
            width: 420px;
            max-width: 70%;
        }
        p {
            margin-top: -40px;
            color: #5A7B73;
        }
    }
    .upload-card {
        border-radius: 16px;
        border: 1px solid #D8EEE7;
        background-size: cover;
        box-shadow: 0 18px 32px -30px rgba(7, 86, 66, .45);
        &:hover {
            border-color: #B9ECDC;
        }
        .up-icon {
            width: 58px;
            height: 58px;
        }
        .up-main { color: #00795C; }
        .up-tip { color: #5A7B73; }
    }
    .card-img {
        background-image: url('@/assets/img/brand/pic-upload-bg.svg');
        &:hover { box-shadow: 0 18px 32px -24px rgba(0, 121, 92, .4); }
    }
    .card-doc {
        background-image: url('@/assets/img/brand/pic-doc-bg.svg');
        &:hover { box-shadow: 0 18px 32px -24px rgba(201, 162, 39, .35); }
        .up-main { color: #C08A1E; }
    }
    .img-list-part {
        background: #FFFFFF;
        border-color: #D8EEE7;
        border-radius: 18px;
        box-shadow: 0 18px 34px -34px rgba(7, 86, 66, .4);
    }
    .img-toolbar {
        background: #F2FDF9;
        border-radius: 16px 16px 0 0;
        .divider { background: #D8EEE7; }
        .sel-count { color: #5A7B73; }
        .btn-del-fail {
            border-color: #00A97F;
            color: #00795C;
            &:hover { background: #ECFDF7; color: #00795C; }
        }
    }
    .img-grid .img-card {
        background: #F2FDF9;
        border-radius: 12px;
        &.selected { box-shadow: 0 0 0 2px #00A97F, 0 12px 24px -18px rgba(0, 121, 92, .5); }
        .img-check.checked {
            background: #00A97F;
            &::after {
                content: "";
                position: absolute;
                left: 5px;
                top: 4px;
                width: 7px;
                height: 4px;
                border-left: 2px solid #FFFFFF;
                border-bottom: 2px solid #FFFFFF;
                transform: rotate(-45deg);
            }
        }
    }
}
.modal-card { background: transparent; }
</style>
<style lang="scss">
.el-dialog.lib-dialog {
    border-radius: 18px;
    overflow: hidden;
    background: linear-gradient(180deg, #FFFFFF 0%, #F2FDF8 100%);
    border: 1px solid #D8EEE7;
    box-shadow: 0 30px 60px -34px rgba(7, 86, 66, .38);

    .el-dialog__header {
        padding: 16px 20px 12px;
        margin-right: 0;
    }

    .el-dialog__title {
        font-size: 16px;
        font-weight: 600;
        color: #1D2129;
    }

    .el-dialog__body {
        padding: 0 16px 16px;
    }

    .el-dialog__footer {
        padding: 4px 16px 20px;
    }

    // 底部常规按钮背景透明
    .el-button--default {
        background: transparent;
    }
}
</style>

