package com.grgbanking.wangdao.utils;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HtmlUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.contentstream.operator.Operator;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.cos.COSDictionary;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.apache.pdfbox.util.Matrix;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * PDF 转 HTML 工具（本地转换，不依赖外部解析服务）
 * 文本按段落提取，图片按原始位置以 base64 内嵌，二者按垂直坐标合并输出
 *
 * @author wuzefan
 */
@Slf4j
public class PdfToHtmlUtils {

    /**
     * 小于该尺寸（pt）的图片视为噪点（项目符号、装饰线等），跳过
     */
    private static final float MIN_IMAGE_SIZE = 10f;

    /**
     * 同一视觉行的垂直坐标容差（pt）：同行混排字体的基线抖动一般小于1pt，真实行间距远大于此
     */
    private static final float SAME_LINE_TOLERANCE = 3f;

    /**
     * 页眉页脚可能存在的页顶/页底垂直带（占页高比例）
     */
    private static final float HEADER_FOOTER_BAND = 0.15f;

    /**
     * 文本行跨页重复比例达到该值即判定为页眉页脚
     */
    private static final float HEADER_FOOTER_RATIO = 0.6f;

    /**
     * PDF流转HTML：文本与图片按页面垂直位置合并输出，自动剔除跨页重复的页眉页脚
     *
     * @param inputStream PDF输入流
     * @return HTML内容
     */
    public static String pdfToHtml(InputStream inputStream) throws IOException {
        try (PDDocument document = PDDocument.load(inputStream)) {
            HtmlStripper stripper = new HtmlStripper();
            stripper.setSortByPosition(true);

            int pageCount = document.getNumberOfPages();
            List<PageData> pages = new ArrayList<>();
            for (int page = 1; page <= pageCount; page++) {
                stripper.beginPage(document.getPage(page - 1).getCropBox().getHeight());
                stripper.setStartPage(page);
                stripper.setEndPage(page);
                stripper.getText(document);
                pages.add(stripper.buildPageData());
            }

            // 先全文识别页眉页脚再逐页渲染，避免页码、页眉页脚文本混入正文
            Set<String> headerFooterKeys = detectHeaderFooter(pages);
            StringBuilder html = new StringBuilder();
            for (int i = 0; i < pages.size(); i++) {
                html.append("<div class=\"page\" data-page=\"").append(i + 1).append("\">");
                html.append(pages.get(i).render(headerFooterKeys));
                html.append("</div>");
            }
            return html.toString();
        }
    }

    /**
     * 识别页眉页脚：跨页在页顶/页底带内、相同相对垂直位置重复出现的文本行（数字归一化，页码同样命中）
     */
    private static Set<String> detectHeaderFooter(List<PageData> pages) {
        Set<String> result = new HashSet<>();
        if (pages.size() < 2) {
            return result;
        }
        Map<String, Integer> counts = new HashMap<>();
        for (PageData page : pages) {
            for (LineCluster line : page.lines) {
                String key = page.headerFooterKey(line);
                if (key != null) {
                    counts.merge(key, 1, Integer::sum);
                }
            }
        }
        int threshold = Math.max(2, (int) Math.ceil(pages.size() * HEADER_FOOTER_RATIO));
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() >= threshold) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    /**
     * 纯文本转HTML：保留原有行结构，空行分段；编码自动识别（兼容GBK/UTF-8）
     */
    public static String txtToHtml(byte[] bytes) {
        String text = StrUtil.str(bytes, detectCharset(bytes));
        if (text.startsWith("\uFEFF")) {
            // 去除UTF-8 BOM
            text = text.substring(1);
        }
        List<String> paragraphs = new ArrayList<>();
        StringBuilder current = null;
        for (String line : text.split("\\r?\\n")) {
            if (StrUtil.isBlank(line)) {
                if (current != null) {
                    paragraphs.add(current.toString());
                    current = null;
                }
                continue;
            }
            if (current == null) {
                current = new StringBuilder();
            } else {
                current.append("<br/>");
            }
            current.append(HtmlUtil.escape(line.trim()));
        }
        if (current != null) {
            paragraphs.add(current.toString());
        }
        StringBuilder html = new StringBuilder();
        for (String paragraph : paragraphs) {
            html.append("<p>").append(paragraph).append("</p>");
        }
        return html.toString();
    }

    /**
     * 图片转HTML：整图 base64 内嵌，宽度自适应容器
     */
    public static String imageToHtml(byte[] bytes, String extension) {
        String mime;
        switch (extension) {
            case "png":
                mime = "image/png";
                break;
            case "jpg":
            case "jpeg":
                mime = "image/jpeg";
                break;
            case "bmp":
                mime = "image/bmp";
                break;
            case "gif":
                mime = "image/gif";
                break;
            default:
                throw new IllegalArgumentException("不支持的图片类型：" + extension);
        }
        return "<p><img src=\"data:" + mime + ";base64," + Base64.getEncoder().encodeToString(bytes)
                + "\" style=\"max-width:100%;\"/></p>";
    }

    /**
     * 编码识别：严格UTF-8解码成功则为UTF-8，否则回退GBK
     */
    private static Charset detectCharset(byte[] bytes) {
        try {
            CharsetUtil.CHARSET_UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes));
            return CharsetUtil.CHARSET_UTF_8;
        } catch (CharacterCodingException e) {
            return CharsetUtil.CHARSET_GBK;
        }
    }

    /**
     * 自定义提取器：文本碎片先按垂直容差聚成视觉行，再与图片按 y 坐标排序输出，文本行之间以<br/>还原原文档行结构
     */
    private static class HtmlStripper extends PDFTextStripper {

        private final List<Node> nodes = new ArrayList<>();
        private final List<Fragment> fragments = new ArrayList<>();
        /**
         * 同一图片被多次绘制（页眉logo等）时复用 base64，避免重复膨胀
         */
        private final Map<COSDictionary, String> imageCache = new IdentityHashMap<>();

        private float pageHeight;

        HtmlStripper() throws IOException {
            super();
        }

        void beginPage(float pageHeight) {
            this.pageHeight = pageHeight;
            this.nodes.clear();
            this.fragments.clear();
            this.imageCache.clear();
        }

        PageData buildPageData() {
            return new PageData(pageHeight, clusterLines(), new ArrayList<>(nodes));
        }

        /**
         * 按垂直容差将文本碎片聚成视觉行（修复中英文混排基线抖动导致的同行碎片化）
         */
        private List<LineCluster> clusterLines() {
            fragments.sort((a, b) -> a.y != b.y ? Float.compare(a.y, b.y) : Float.compare(a.x, b.x));
            List<LineCluster> clusters = new ArrayList<>();
            for (Fragment fragment : fragments) {
                LineCluster last = clusters.isEmpty() ? null : clusters.get(clusters.size() - 1);
                if (last != null && Math.abs(fragment.y - last.y) <= SAME_LINE_TOLERANCE) {
                    last.fragments.add(fragment);
                } else {
                    clusters.add(new LineCluster(fragment));
                }
            }
            return clusters;
        }

        @Override
        protected void writeString(String text, List<TextPosition> textPositions) throws IOException {
            if (StrUtil.isBlank(text) || textPositions.isEmpty()) {
                return;
            }
            TextPosition first = textPositions.get(0);
            TextPosition last = textPositions.get(textPositions.size() - 1);
            fragments.add(new Fragment(first.getY(), first.getX(),
                    last.getX() + last.getWidth(), text.trim()));
        }

        @Override
        protected void processOperator(Operator operator, List<COSBase> operands) throws IOException {
            if ("Do".equals(operator.getName()) && !operands.isEmpty()) {
                try {
                    COSBase base = operands.get(0);
                    if (base instanceof COSName) {
                        PDXObject xobject = getResources().getXObject((COSName) base);
                        if (xobject instanceof PDImageXObject) {
                            addImage((PDImageXObject) xobject);
                        }
                    }
                } catch (Exception e) {
                    log.warn("[PDF转HTML] 图片提取失败，已跳过：{}", e.getMessage());
                }
            }
            super.processOperator(operator, operands);
        }

        private void addImage(PDImageXObject image) throws IOException {
            Matrix ctm = getGraphicsState().getCurrentTransformationMatrix();
            float width = ctm.getScalingFactorX();
            float height = ctm.getScalingFactorY();
            if (width < MIN_IMAGE_SIZE || height < MIN_IMAGE_SIZE) {
                return;
            }
            // CTM 平移量为图片左下角（y轴向上），换算为自上而下的顶边坐标
            float yTop = pageHeight - ctm.getTranslateY() - height;

            String src = imageCache.get(image.getCOSObject());
            if (src == null) {
                src = toDataUri(image);
                if (src == null) {
                    return;
                }
                imageCache.put(image.getCOSObject(), src);
            }
            String html = "<img src=\"" + src + "\" style=\"width:" + round(width) + "pt;max-width:100%;\"/>";
            nodes.add(new Node(yTop, html, false));
        }

        private String toDataUri(PDImageXObject image) {
            try {
                BufferedImage bufferedImage = image.getImage();
                String suffix = image.getSuffix();
                String format = "jpeg".equals(suffix) ? "jpeg" : "png";
                if ("jpeg".equals(format) && bufferedImage.getColorModel().hasAlpha()) {
                    // JPEG 不支持透明通道，先铺白底转 RGB
                    BufferedImage rgb = new BufferedImage(bufferedImage.getWidth(), bufferedImage.getHeight(),
                            BufferedImage.TYPE_INT_RGB);
                    rgb.createGraphics().drawImage(bufferedImage, 0, 0, Color.WHITE, null);
                    bufferedImage = rgb;
                }
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(bufferedImage, format, baos);
                String mime = "jpeg".equals(format) ? "image/jpeg" : "image/png";
                return "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
            } catch (Exception e) {
                log.warn("[PDF转HTML] 图片编码失败，已跳过：{}", e.getMessage());
                return null;
            }
        }

        private static float round(float value) {
            return Math.round(value * 10) / 10f;
        }
    }

    /**
     * 单页提取结果：视觉行 + 图片，待页眉页脚识别完成后渲染
     */
    private static class PageData {
        private final float pageHeight;
        private final List<LineCluster> lines;
        private final List<Node> images;

        private PageData(float pageHeight, List<LineCluster> lines, List<Node> images) {
            this.pageHeight = pageHeight;
            this.lines = lines;
            this.images = images;
        }

        /**
         * 文本行的页眉页脚候选键；不在页顶/页底带内返回 null
         */
        private String headerFooterKey(LineCluster line) {
            float relY = line.y / pageHeight;
            if (relY > HEADER_FOOTER_BAND && relY < 1 - HEADER_FOOTER_BAND) {
                return null;
            }
            String normalized = line.join().replaceAll("\\s+", "").replaceAll("\\d+", "#");
            if (normalized.isEmpty()) {
                return null;
            }
            return Math.round(relY * 100) + "|" + normalized;
        }

        private String render(Set<String> headerFooterKeys) {
            List<Node> all = new ArrayList<>();
            for (LineCluster cluster : lines) {
                String key = headerFooterKey(cluster);
                if (key != null && headerFooterKeys.contains(key)) {
                    continue;
                }
                all.add(new Node(cluster.y, HtmlUtil.escape(cluster.join()), true));
            }
            all.addAll(images);
            all.sort((a, b) -> Float.compare(a.y, b.y));
            StringBuilder sb = new StringBuilder();
            boolean prevText = false;
            for (Node node : all) {
                if (node.text && prevText) {
                    // 相邻文本行之间保留换行，还原原文档行结构
                    sb.append("<br/>");
                }
                sb.append(node.html);
                prevText = node.text;
            }
            return sb.length() == 0 ? "" : "<p>" + sb.toString() + "</p>";
        }
    }

    /**
     * 页面内容节点（文本行或图片），y 为顶边垂直坐标
     */
    private static class Node {
        private final float y;
        private final String html;
        /**
         * true=文本行，false=图片
         */
        private final boolean text;

        private Node(float y, String html, boolean text) {
            this.y = y;
            this.html = html;
            this.text = text;
        }
    }

    /**
     * 文本碎片（writeString 单次回调）
     */
    private static class Fragment {
        private final float y;
        private final float x;
        private final float endX;
        private final String text;

        private Fragment(float y, float x, float endX, String text) {
            this.y = y;
            this.x = x;
            this.endX = endX;
            this.text = text;
        }
    }

    /**
     * 视觉行：同一行的多个文本碎片按水平位置合并
     */
    private static class LineCluster {
        private final float y;
        private final List<Fragment> fragments = new ArrayList<>();

        private LineCluster(Fragment first) {
            this.y = first.y;
            this.fragments.add(first);
        }

        private String join() {
            StringBuilder sb = new StringBuilder();
            float prevEndX = 0f;
            for (Fragment fragment : fragments) {
                if (sb.length() > 0) {
                    boolean asciiBoundary = isAsciiAlnum(sb.charAt(sb.length() - 1))
                            && isAsciiAlnum(fragment.text.charAt(0));
                    if (asciiBoundary || fragment.x - prevEndX > 2f) {
                        sb.append(' ');
                    }
                }
                sb.append(fragment.text);
                prevEndX = fragment.endX;
            }
            return sb.toString();
        }

        private static boolean isAsciiAlnum(char c) {
            return c < 128 && Character.isLetterOrDigit(c);
        }
    }
}
