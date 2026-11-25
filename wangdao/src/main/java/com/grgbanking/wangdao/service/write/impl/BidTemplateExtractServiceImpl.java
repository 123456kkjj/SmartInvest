package com.grgbanking.wangdao.service.write.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.domain.param.file.FileUploadResult;
import com.grgbanking.wangdao.domain.param.write.doc.BidTemplateExtractRequest;
import com.grgbanking.wangdao.domain.param.write.doc.BidTemplateExtractResult;
import com.grgbanking.wangdao.service.system.ISysFileInfoService;
import com.grgbanking.wangdao.service.write.IBidTemplateExtractService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.xmlbeans.XmlCursor;
import org.apache.xmlbeans.XmlObject;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 招标文件 - 投标文件模板抽取实现。
 * <p>
 * 基于 Apache POI：
 * <ul>
 *     <li>.docx 输入：按块元素(段落/表格)顺序定位"投标文件格式/模板"章节，在源文档上原地裁剪
 *     (删除范围外正文块)，样式、编号、图片、页眉页脚、页面设置等全部部件无损保留；</li>
 *     <li>.doc 输入：受二进制格式限制，以段落文本方式抽取并重建为 .docx(尽力保留文本内容，复杂格式可能丢失)。</li>
 * </ul>
 * 输出统一为 .docx。
 *
 * @author ryan
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BidTemplateExtractServiceImpl implements IBidTemplateExtractService {

    /** 文档最大 50MB */
    private static final long MAX_DOC_SIZE = 50 * 1024 * 1024L;

    /** 生成文件的 contentType */
    private static final String DOCX_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    private final ISysFileInfoService fileInfoService;

    /** 标题最大长度(超过则视为正文而非标题) */
    private static final int HEADING_MAX_LEN = 25;

    /** 章节标题匹配：第X章/第X部分/第X篇 */
    private static final Pattern CHAPTER_PATTERN =
            Pattern.compile("^第[0-9零一二三四五六七八九十百两]+[章部篇]");

    /** 目录行匹配：点线引导符 + 可选页码(如 "......24"、"……24") */
    private static final Pattern TOC_PATTERN =
            Pattern.compile("[.。…·]{3,}\\d{0,4}$");

    /** 列表项/小节编号行匹配：如 "4) "、"4、"、"(4)"、"5.2 " */
    private static final Pattern LIST_ITEM_PATTERN =
            Pattern.compile("^([0-9]{1,3}[)）、]|[（(][0-9]{1,3}[）)]|[0-9]{1,3}\\.[0-9]+)");

    /** 命中章节至少包含的块元素数(用于排除目录行的误命中) */
    private static final int MIN_RANGE_ELEMENTS = 2;

    @Override
    public BidTemplateExtractResult extractBidTemplate(BidTemplateExtractRequest request) {
        MultipartFile file = request.getFile();
        Assert.notNull(file, "招标文件不能为空");
        Assert.isTrue(!file.isEmpty(), "招标文件不能为空");
        Assert.isTrue(file.getSize() <= MAX_DOC_SIZE, "文档大小不能超过50MB");

        String originalFilename = file.getOriginalFilename();
        String ext = StrUtil.subAfter(originalFilename, '.', true).toLowerCase();
        Assert.isTrue("docx".equals(ext) || "doc".equals(ext), "仅支持 .docx、.doc 格式的招标文件");

        String docBaseName = StrUtil.blankToDefault(StrUtil.subBefore(originalFilename, '.', true), "招标文件");
        String outName = docBaseName + "_投标文件模板.docx";

        try {
            byte[] content = "docx".equals(ext)
                    ? extractFromDocx(file, request.getStartKeyword(), request.getEndKeyword())
                    : extractFromDoc(file, request.getStartKeyword(), request.getEndKeyword());

            // 按源文件名重命名后存入 MinIO
            FileUploadResult uploadResult = fileInfoService.uploadFile(
                    new ByteArrayMultipartFile("file", outName, DOCX_CONTENT_TYPE, content));
            log.info("[投标模板抽取] 已存入MinIO, fileId={}, fileName={}", uploadResult.getId(), outName);
            return new BidTemplateExtractResult(uploadResult.getId(), outName,
                    uploadResult.getFileUrl(), uploadResult.getFullUrl());
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            log.error("[投标模板抽取] 处理失败, fileName={}", originalFilename, e);
            throw new BaseException("招标文件解析失败，请确认文件未损坏或未加密，可尝试另存为 .docx 后重试");
        }
    }

    @Override
    public ResponseEntity<byte[]> getBidTemplate(Long fileId) {
        Assert.notNull(fileId, "文件id不能为空");
        return fileInfoService.getFileByteArrayById(fileId);
    }

    @Override
    public void deleteBidTemplate(Long fileId) {
        Assert.notNull(fileId, "文件id不能为空");
        fileInfoService.deleteFileById(fileId);
    }

    // ==================== .docx 抽取(保留格式) ====================

    private byte[] extractFromDocx(MultipartFile file, String startKeyword, String endKeyword) throws Exception {
        try (InputStream is = file.getInputStream();
             XWPFDocument doc = new XWPFDocument(is)) {

            List<IBodyElement> elements = doc.getBodyElements();
            // 与块元素一一对应的文本(表格用空串占位，标题判定只针对段落)
            List<String> texts = new ArrayList<>(elements.size());
            for (IBodyElement el : elements) {
                texts.add(el instanceof XWPFParagraph ? ((XWPFParagraph) el).getText() : "");
            }

            int[] range = locateRange(texts, startKeyword, endKeyword);
            if (range[0] < 0) {
                throw new BaseException("未能在招标文件中定位到\"投标文件格式/模板\"部分，请检查文档，或通过 startKeyword 指定起始标题关键字");
            }
            int start = range[0];
            int end = range[1];
            log.info("[投标模板抽取] 命中块元素范围 [{}, {})，共 {} 个", start, end, end - start);

            // 原地裁剪：删除命中范围之外的正文块(段落/表格)，不重建文档，
            // 源包内的样式、编号、图片、页眉页脚、页面设置等部件全部原样保留
            for (int i = 0; i < elements.size(); i++) {
                if (i >= start && i < end) {
                    continue;
                }
                XmlObject xml = bodyXml(elements.get(i));
                if (xml == null) {
                    continue;
                }
                XmlCursor cursor = xml.newCursor();
                try {
                    cursor.removeXml();
                } finally {
                    cursor.dispose();
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.write(out);
            return out.toByteArray();
        }
    }

    /** 取正文块元素(段落/表格)的底层 XML；其他元素类型返回 null，跳过删除 */
    private XmlObject bodyXml(IBodyElement element) {
        if (element instanceof XWPFParagraph) {
            return ((XWPFParagraph) element).getCTP();
        }
        if (element instanceof XWPFTable) {
            return ((XWPFTable) element).getCTTbl();
        }
        return null;
    }

    // ==================== .doc 抽取(文本重建为 .docx) ====================

    private byte[] extractFromDoc(MultipartFile file, String startKeyword, String endKeyword) throws Exception {
        try (InputStream is = file.getInputStream();
             HWPFDocument doc = new HWPFDocument(is)) {

            WordExtractor extractor = new WordExtractor(doc);
            String[] paragraphText = extractor.getParagraphText();
            List<String> lines = new ArrayList<>();
            if (paragraphText != null) {
                for (String p : paragraphText) {
                    // 去除段落结束符、单元格结束符等控制字符
                    lines.add(p == null ? "" : p.replaceAll("[\\r\\n\\u0007\\u000c\\u0013\\u0014\\u0015]+$", "")
                            .replaceAll("\\s+$", ""));
                }
            }

            int[] range = locateRange(lines, startKeyword, endKeyword);
            if (range[0] < 0) {
                throw new BaseException("未能在招标文件中定位到\"投标文件格式/模板\"部分，请检查文档，或通过 startKeyword 指定起始标题关键字");
            }
            int start = range[0];
            int end = range[1];
            log.info("[投标模板抽取] .doc 命中段落范围 [{}, {})，共 {} 段", start, end, end - start);

            try (XWPFDocument dest = new XWPFDocument();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                for (int i = start; i < end; i++) {
                    String text = lines.get(i);
                    XWPFParagraph paragraph = dest.createParagraph();
                    paragraph.createRun().setText(text);
                }
                dest.write(out);
                return out.toByteArray();
            }
        }
    }

    // ==================== 定位"投标文件模板"章节范围 ====================

    /**
     * 在给定的文本行中定位投标文件模板部分的 [起始, 结束) 范围。
     * 从文档末尾往前寻找候选起始标题(模板章节通常位于文档后部，可避开前置的目录/清单误命中)，
     * 先只认章节级标题，无结果再放宽到普通标题；若命中范围过小(通常是目录行)则继续往前找。
     *
     * @return int[]{startIndex, endIndex}；未命中时返回 {-1, -1}
     */
    private int[] locateRange(List<String> rawTexts, String startKeyword, String endKeyword) {
        String startHint = normalize(startKeyword);
        String endHint = normalize(endKeyword);
        // 优先只认章节级标题(第X章/部分/篇)，避免命中正文清单里的列表项(如"4) 响应文件格式")
        int[] range = locateRangeInternal(rawTexts, startHint, endHint, true);
        if (range[0] >= 0) {
            return range;
        }
        return locateRangeInternal(rawTexts, startHint, endHint, false);
    }

    private int[] locateRangeInternal(List<String> rawTexts, String startHint, String endHint, boolean chapterOnly) {
        int n = rawTexts.size();
        // 从后往前扫描：模板章节一般在文档后部，倒序可优先命中正文真标题
        for (int i = n - 1; i >= 0; i--) {
            String t = normalize(rawTexts.get(i));
            if (!isStartHeading(t, startHint, chapterOnly)) {
                continue;
            }
            int end = findEnd(rawTexts, i, t, endHint);
            if (end - i < MIN_RANGE_ELEMENTS) {
                // 命中范围过小，多为目录行，继续往前寻找真正的章节标题
                continue;
            }
            return new int[]{i, end};
        }
        return new int[]{-1, -1};
    }

    /** 从起始标题之后查找结束位置 */
    private int findEnd(List<String> rawTexts, int start, String startNorm, String endHint) {
        int n = rawTexts.size();
        for (int i = start + 1; i < n; i++) {
            String t = normalize(rawTexts.get(i));
            if (StrUtil.isBlank(t) || isTocEntry(t)) {
                continue;
            }
            if (StrUtil.isNotBlank(endHint)) {
                // 指定了结束关键字：命中即结束
                if (t.contains(endHint)) {
                    return i;
                }
            } else if (isChapterHeading(t) && !t.equals(startNorm)) {
                // 未指定结束关键字：截取到下一个不同的章节标题
                return i;
            }
        }
        return n;
    }

    /** 判定是否为投标文件模板部分的起始标题 */
    private boolean isStartHeading(String normText, String startHint, boolean chapterOnly) {
        if (StrUtil.isBlank(normText) || isTocEntry(normText) || isListItem(normText)) {
            return false;
        }
        if (chapterOnly && !isChapterHeading(normText)) {
            return false;
        }
        if (StrUtil.isNotBlank(startHint)) {
            return normText.contains(startHint);
        }
        // 自动识别：标题应较短，且同时包含"投标/响应文件"与"格式/模板"语义
        if (normText.length() > HEADING_MAX_LEN) {
            return false;
        }
        boolean bidWord = normText.contains("投标文件") || normText.contains("投标书")
                || normText.contains("响应文件") || normText.contains("投标申请");
        boolean fmtWord = normText.contains("格式") || normText.contains("模板") || normText.contains("范本");
        return bidWord && fmtWord;
    }

    /** 判定是否为目录行(带点线引导符+页码) */
    private boolean isTocEntry(String normText) {
        return TOC_PATTERN.matcher(normText).find();
    }

    /** 判定是否为列表项/小节编号行(如"4) xxx"、"(4) xxx"、"5.2 xxx")，这类行不作为起始标题 */
    private boolean isListItem(String normText) {
        return LIST_ITEM_PATTERN.matcher(normText).find();
    }

    /** 判定是否为章节级标题(第X章/第X部分/第X篇) */
    private boolean isChapterHeading(String normText) {
        return CHAPTER_PATTERN.matcher(normText).find();
    }

    /** 归一化：去除所有空白字符(含全角空格) */
    private String normalize(String s) {
        return s == null ? "" : s.replaceAll("[\\s\\u3000]+", "");
    }

    /** byte[] 适配 MultipartFile，复用已有 MinIO 上传逻辑 */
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
