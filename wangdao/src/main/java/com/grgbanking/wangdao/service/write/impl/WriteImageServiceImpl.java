package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.domain.model.WriteImage;
import com.grgbanking.wangdao.domain.model.WriteImageLibrary;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.domain.param.write.common.WriteDeleteRequest;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageExtractRequest;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageQueryRequest;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageResponse;
import com.grgbanking.wangdao.domain.param.write.image.WriteImageUploadRequest;
import com.grgbanking.wangdao.mapper.WriteImageMapper;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import com.grgbanking.wangdao.service.write.IWriteImageLibraryService;
import com.grgbanking.wangdao.service.write.IWriteImageService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.model.PicturesTable;
import org.apache.poi.hwpf.usermodel.Picture;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFPictureData;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class WriteImageServiceImpl extends ServiceImpl<WriteImageMapper, WriteImage> implements IWriteImageService {

    /** 单个文件最大 5MB */
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024L;
    /** 每次最多上传 5 张 */
    private static final int MAX_FILE_COUNT = 5;
    /** 允许的格式 */
    private static final Set<String> ALLOW_EXT = CollUtil.newHashSet("png", "jpg", "jpeg");
    /** 文档最大 50MB */
    private static final long MAX_DOC_SIZE = 50 * 1024 * 1024L;
    /** 支持抽取的文档格式 */
    private static final Set<String> DOC_EXT = CollUtil.newHashSet("docx", "doc");

    private final IWriteImageLibraryService libraryService;
    private final ISysFileInfoService fileInfoService;

    @Override
    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public void upload(WriteImageUploadRequest req) {
        Long libraryId = req.getLibraryId();
        MultipartFile[] files = req.getFiles();
        Assert.notNull(libraryId, "图库id不能为空");
        Assert.notEmpty(files, "上传图片不能为空");
        Assert.isTrue(files.length <= MAX_FILE_COUNT, "每次最多上传{}张图片", MAX_FILE_COUNT);

        // 校验图库存在且归属当前用户
        WriteImageLibrary library = libraryService.getById(libraryId);
        Assert.notNull(library, "图库不存在");
        Long userId = AuthenticationContextHolder.getUserId();
        Assert.isTrue(library.getCreateId().equals(userId), "无权操作该图库");

        for (MultipartFile file : files) {
            String originalFilename = file.getOriginalFilename();
            String ext = StrUtil.subAfter(originalFilename, '.', true);
            Assert.isTrue(StrUtil.isNotBlank(ext) && ALLOW_EXT.contains(ext.toLowerCase()),
                    "仅支持PNG、JPG、JPEG格式：{}", originalFilename);
            Assert.isTrue(file.getSize() <= MAX_FILE_SIZE, "单个文件大小不能超过5MB：{}", originalFilename);

            FileUploadResult uploadResult = fileInfoService.uploadFile(file);

            WriteImage image = new WriteImage();
            image.setLibraryId(libraryId);
            image.setImageName(originalFilename);
            image.setFileId(uploadResult.getId());
            image.setUrl(uploadResult.getFileUrl());
            image.setImageSize(file.getSize());
            this.save(image);
        }
    }

    @Override
    public IPage<WriteImageResponse> pageQuery(WriteImageQueryRequest req) {
        Page<WriteImage> page = new Page<>(req.getPageNo(), req.getPageSize());
        IPage<WriteImage> entityPage = this.page(page, Wrappers.<WriteImage>lambdaQuery()
                .eq(WriteImage::getLibraryId, req.getLibraryId())
                .orderByDesc(WriteImage::getCreateTime)
        );

        Page<WriteImageResponse> result = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        result.setRecords(BeanUtil.copyToList(entityPage.getRecords(), WriteImageResponse.class));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void del(WriteDeleteRequest req) {
        List<Long> ids = req.getIds();
        if (CollectionUtil.isEmpty(ids)) {
            return;
        }
        Long userId = AuthenticationContextHolder.getUserId();
        List<WriteImage> images = this.listByIds(ids);
        Assert.isTrue(images.size() == ids.size(), "图片不存在");
        for (WriteImage image : images) {
            Assert.isTrue(image.getCreateId().equals(userId), "无权删除该图片");
        }

        this.removeByIds(ids);
        for (WriteImage image : images) {
            if (Objects.nonNull(image.getFileId())) {
                try {
                    fileInfoService.deleteFileById(image.getFileId());
                } catch (Exception e) {
                    log.error("[图片库] 删除物理文件失败, fileId={}", image.getFileId(), e);
                }
            }
        }
    }

    // ==================== 文档抽图 ====================

    @Override
    @SneakyThrows
    @Transactional(rollbackFor = Exception.class)
    public int extractFromDoc(WriteImageExtractRequest req) {
        Long libraryId = req.getLibraryId();
        MultipartFile file = req.getFile();
        Assert.notNull(file, "文档不能为空");
        Assert.isTrue(!file.isEmpty(), "文档不能为空");
        Assert.isTrue(file.getSize() <= MAX_DOC_SIZE, "文档大小不能超过50MB");

        // 校验图库存在且归属当前用户
        WriteImageLibrary library = libraryService.getById(libraryId);
        Assert.notNull(library, "图库不存在");
        Long userId = AuthenticationContextHolder.getUserId();
        Assert.isTrue(library.getCreateId().equals(userId), "无权操作该图库");

        String originalFilename = file.getOriginalFilename();
        String ext = StrUtil.subAfter(originalFilename, '.', true).toLowerCase();
        Assert.isTrue(DOC_EXT.contains(ext), "仅支持 .docx、.doc 格式的文档");
        String docBaseName = StrUtil.blankToDefault(StrUtil.subBefore(originalFilename, '.', true), "doc");

        // 解析文档中的图片
        List<RawImage> rawImages;
        try {
            rawImages = "docx".equals(ext) ? extractDocx(file) : extractDoc(file);
        } catch (Exception e) {
            log.error("[文档抽图] 解析失败, fileName={}", originalFilename, e);
            throw new BaseException("文档解析失败，请确认文件未损坏或未加密，可尝试另存为 .docx 后重试");
        }
        Assert.notEmpty(rawImages, "文档中未找到可提取的图片");

        // 过滤(格式/大小) + MD5去重 + 入库
        Set<String> seenMd5 = new HashSet<>();
        int seq = 1;
        int saved = 0;
        for (RawImage raw : rawImages) {
            byte[] data = raw.data;
            if (data == null || data.length == 0 || data.length > MAX_FILE_SIZE) {
                continue;
            }
            if (!ALLOW_EXT.contains(raw.ext)) {
                continue;
            }
            if (!seenMd5.add(DigestUtils.md5Hex(data))) {
                continue;
            }
            String imageName = docBaseName + "_" + (seq++) + "." + raw.ext;
            String contentType = "png".equals(raw.ext) ? "image/png" : "image/jpeg";
            FileUploadResult uploadResult = fileInfoService.uploadFile(
                    new ByteArrayMultipartFile("file", imageName, contentType, data));

            WriteImage image = new WriteImage();
            image.setLibraryId(libraryId);
            image.setImageName(imageName);
            image.setFileId(uploadResult.getId());
            image.setUrl(uploadResult.getFileUrl());
            image.setImageSize((long) data.length);
            this.save(image);
            saved++;
        }
        Assert.isTrue(saved > 0, "文档中未找到符合要求的图片(仅支持PNG/JPG/JPEG，单张不超过5MB)");
        return saved;
    }

    /** 解析 .docx（OOXML）中的图片 */
    private List<RawImage> extractDocx(MultipartFile file) throws IOException {
        List<RawImage> list = new ArrayList<>();
        try (InputStream is = file.getInputStream();
             XWPFDocument doc = new XWPFDocument(is)) {
            for (XWPFPictureData pic : doc.getAllPictures()) {
                list.add(new RawImage(pic.getData(), resolveExt(pic.getFileName(), pic.suggestFileExtension())));
            }
        }
        return list;
    }

    /** 解析 .doc（OLE2）中的图片，依赖 poi-scratchpad */
    private List<RawImage> extractDoc(MultipartFile file) throws IOException {
        List<RawImage> list = new ArrayList<>();
        try (InputStream is = file.getInputStream();
             HWPFDocument doc = new HWPFDocument(is)) {
            PicturesTable table = doc.getPicturesTable();
            for (Picture pic : table.getAllPictures()) {
                list.add(new RawImage(pic.getContent(), resolveExt(pic.suggestFullFileName(), null)));
            }
        }
        return list;
    }

    /** 从文件名/后缀解析出小写扩展名 */
    private String resolveExt(String fileName, String fallbackExt) {
        String ext = StrUtil.subAfter(fileName, '.', true);
        if (StrUtil.isBlank(ext)) {
            ext = fallbackExt;
        }
        return StrUtil.isBlank(ext) ? "" : ext.toLowerCase();
    }

    /** 抽取到的原始图片 */
    private static class RawImage {
        private final byte[] data;
        private final String ext;

        RawImage(byte[] data, String ext) {
            this.data = data;
            this.ext = ext;
        }
    }

    /** byte[] 适配 MultipartFile，复用已有文件上传逻辑 */
    private static class ByteArrayMultipartFile implements MultipartFile {
        private final String name;
        private final String originalFilename;
        private final String contentType;
        private final byte[] content;

        ByteArrayMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
            this.name = name;
            this.originalFilename = originalFilename;
            this.contentType = contentType;
            this.content = content != null ? content : new byte[0];
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getOriginalFilename() {
            return originalFilename;
        }

        @Override
        public String getContentType() {
            return contentType;
        }

        @Override
        public boolean isEmpty() {
            return content.length == 0;
        }

        @Override
        public long getSize() {
            return content.length;
        }

        @Override
        public byte[] getBytes() {
            return content;
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(content);
        }

        @Override
        public void transferTo(File dest) throws IOException, IllegalStateException {
            try (FileOutputStream fos = new FileOutputStream(dest)) {
                fos.write(content);
            }
        }
    }

}