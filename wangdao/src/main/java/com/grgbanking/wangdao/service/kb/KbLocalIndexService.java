package com.grgbanking.wangdao.service.kb;

import com.grgbanking.wangdao.base.exception.BaseException;
import com.grgbanking.wangdao.domain.model.EmbeddingModelConfig;
import com.grgbanking.wangdao.service.system.EmbeddingClient;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.IBodyElement;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 个人版本地知识库索引。
 * <p>
 * 文件文本切分后调用当前启用的 OpenAI 兼容 Embedding 接口，向量写入
 * {@code knowledge-index.db}，检索时做本地余弦相似度计算，不经过 Dify/Milvus。
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KbLocalIndexService {

    private static final int CHUNK_SIZE = 800;
    private static final int CHUNK_OVERLAP = 100;
    private static final int MIN_CHUNK_CHARS = 20;
    private static final int MAX_TEXT_CHARS = 2_000_000;
    private static final int MAX_CHUNKS = 2_000;
    private static final int EMBED_BATCH_SIZE = 16;
    private static final int SQL_IN_BATCH = 400;

    private final EmbeddingClient embeddingClient;

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    private volatile Path indexDbPath;
    private volatile boolean initialized;

    public boolean isEmbeddingConfigured() {
        return embeddingClient.isConfigured();
    }

    /**
     * 对单个文件建立本地索引，返回分段数。
     */
    public int index(Long nodeId, Long fileId, String fileName, byte[] bytes) {
        EmbeddingModelConfig config = embeddingClient.requireConfig();
        String text = normalizeText(extractText(fileName, bytes));
        if (!StringUtils.hasText(text)) {
            throw new BaseException("未能从文件中提取到可索引文本");
        }
        if (text.length() > MAX_TEXT_CHARS) {
            text = text.substring(0, MAX_TEXT_CHARS);
            log.info("[知识库-本地索引] 文本过长，已截断到 {} 字符，nodeId={}", MAX_TEXT_CHARS, nodeId);
        }
        List<String> chunks = splitChunks(text);
        if (chunks.isEmpty()) {
            throw new BaseException("文件内容过短，无法建立索引");
        }
        if (chunks.size() > MAX_CHUNKS) {
            chunks = chunks.subList(0, MAX_CHUNKS);
            log.info("[知识库-本地索引] 分段过多，已截断到 {} 段，nodeId={}", MAX_CHUNKS, nodeId);
        }

        List<float[]> vectors = new ArrayList<>(chunks.size());
        for (int start = 0; start < chunks.size(); start += EMBED_BATCH_SIZE) {
            int end = Math.min(start + EMBED_BATCH_SIZE, chunks.size());
            vectors.addAll(embeddingClient.embed(chunks.subList(start, end)));
        }
        if (vectors.size() != chunks.size()) {
            throw new BaseException("Embedding 返回向量数量与分段数量不一致");
        }
        int dim = vectors.get(0).length;
        if (config.getDimensions() != null && config.getDimensions() > 0
                && config.getDimensions() != dim) {
            throw new BaseException("Embedding 实际维度 " + dim + " 与配置维度 "
                    + config.getDimensions() + " 不一致");
        }
        for (float[] vector : vectors) {
            if (vector.length != dim) {
                throw new BaseException("Embedding 返回的向量维度不一致");
            }
        }

        ensureInitialized();
        try (Connection connection = open()) {
            connection.setAutoCommit(false);
            try {
                deleteByNodeId(connection, nodeId);
                String sql = "INSERT INTO kb_chunk(node_id, file_id, file_name, chunk_index, content, model, dim, embedding, created_at) "
                        + "VALUES(?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = connection.prepareStatement(sql)) {
                    for (int i = 0; i < chunks.size(); i++) {
                        ps.setLong(1, nodeId);
                        if (fileId == null) {
                            ps.setNull(2, java.sql.Types.INTEGER);
                        } else {
                            ps.setLong(2, fileId);
                        }
                        ps.setString(3, fileName);
                        ps.setInt(4, i);
                        ps.setString(5, chunks.get(i));
                        ps.setString(6, config.getModel());
                        ps.setInt(7, dim);
                        ps.setBytes(8, toBytes(vectors.get(i)));
                        ps.setString(9, LocalDateTime.now().toString());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                connection.commit();
            } catch (Exception e) {
                try {
                    connection.rollback();
                } catch (Exception ignored) {
                    // ignore
                }
                throw e;
            }
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new BaseException("写入本地知识库索引失败：" + e.getMessage(), e);
        }
        log.info("[知识库-本地索引] 完成，nodeId={}，文件={}，分段={}，维度={}",
                nodeId, fileName, chunks.size(), dim);
        return chunks.size();
    }

    /**
     * 在选定的文件节点范围内做本地向量检索。
     */
    public List<SearchHit> search(Collection<Long> nodeIds, String query, int topK) {
        if (nodeIds == null || nodeIds.isEmpty() || !StringUtils.hasText(query)) {
            return Collections.emptyList();
        }
        EmbeddingModelConfig config = embeddingClient.requireConfig();
        float[] queryVector = embeddingClient.embedOne(query);
        ensureInitialized();
        List<SearchHit> hits = new ArrayList<>();
        List<Long> ids = new ArrayList<>(nodeIds);
        try (Connection connection = open()) {
            for (int start = 0; start < ids.size(); start += SQL_IN_BATCH) {
                int end = Math.min(start + SQL_IN_BATCH, ids.size());
                loadHits(connection, ids.subList(start, end), config.getModel(), queryVector, hits);
            }
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new BaseException("本地知识库检索失败：" + e.getMessage(), e);
        }
        hits.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        if (hits.size() > topK) {
            return new ArrayList<>(hits.subList(0, topK));
        }
        return hits;
    }

    public int chunkCount(Long nodeId) {
        if (nodeId == null) {
            return 0;
        }
        ensureInitialized();
        try (Connection connection = open();
             PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM kb_chunk WHERE node_id=?")) {
            ps.setLong(1, nodeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (Exception e) {
            log.warn("[知识库-本地索引] 查询分段数失败，nodeId={}：{}", nodeId, e.getMessage());
            return 0;
        }
    }

    public void deleteByNodeIds(Collection<Long> nodeIds) {
        if (nodeIds == null || nodeIds.isEmpty()) {
            return;
        }
        ensureInitialized();
        List<Long> ids = new ArrayList<>(nodeIds);
        try (Connection connection = open()) {
            connection.setAutoCommit(false);
            try {
                for (int start = 0; start < ids.size(); start += SQL_IN_BATCH) {
                    int end = Math.min(start + SQL_IN_BATCH, ids.size());
                    deleteByIds(connection, ids.subList(start, end));
                }
                connection.commit();
            } catch (Exception e) {
                try {
                    connection.rollback();
                } catch (Exception ignored) {
                    // ignore
                }
                throw e;
            }
        } catch (Exception e) {
            log.warn("[知识库-本地索引] 删除索引失败：{}", e.getMessage());
        }
    }

    private void loadHits(Connection connection, List<Long> ids, String model, float[] queryVector,
                          List<SearchHit> hits) throws SQLException {
        String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));
        String sql = "SELECT node_id, file_id, file_name, content, embedding, dim FROM kb_chunk "
                + "WHERE model=? AND node_id IN (" + placeholders + ")";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            int idx = 1;
            ps.setString(idx++, model);
            for (Long id : ids) {
                ps.setLong(idx++, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    byte[] blob = rs.getBytes("embedding");
                    int dim = rs.getInt("dim");
                    if (blob == null || dim <= 0) {
                        continue;
                    }
                    float[] vector = fromBytes(blob, dim);
                    double score = cosine(queryVector, vector);
                    SearchHit hit = new SearchHit();
                    hit.setNodeId(rs.getLong("node_id"));
                    long fileId = rs.getLong("file_id");
                    hit.setFileId(rs.wasNull() ? null : fileId);
                    hit.setFileName(rs.getString("file_name"));
                    hit.setContent(rs.getString("content"));
                    hit.setScore(score);
                    hits.add(hit);
                }
            }
        }
    }

    private void deleteByIds(Connection connection, List<Long> ids) throws SQLException {
        String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM kb_chunk WHERE node_id IN (" + placeholders + ")")) {
            int idx = 1;
            for (Long id : ids) {
                ps.setLong(idx++, id);
            }
            ps.executeUpdate();
        }
    }

    private void deleteByNodeId(Connection connection, Long nodeId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM kb_chunk WHERE node_id=?")) {
            ps.setLong(1, nodeId);
            ps.executeUpdate();
        }
    }

    private double cosine(float[] a, float[] b) {
        if (a == null || b == null || a.length != b.length) {
            return 0D;
        }
        double dot = 0D;
        double na = 0D;
        double nb = 0D;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        if (na <= 0D || nb <= 0D) {
            return 0D;
        }
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }

    private byte[] toBytes(float[] vector) {
        ByteBuffer buffer = ByteBuffer.allocate(vector.length * Float.BYTES).order(ByteOrder.LITTLE_ENDIAN);
        for (float value : vector) {
            buffer.putFloat(value);
        }
        return buffer.array();
    }

    private float[] fromBytes(byte[] bytes, int dim) {
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        float[] vector = new float[dim];
        for (int i = 0; i < dim && buffer.remaining() >= Float.BYTES; i++) {
            vector[i] = buffer.getFloat();
        }
        return vector;
    }

    private String extractText(String fileName, byte[] bytes) {
        String extension = extensionOf(fileName);
        try {
            switch (extension) {
                case "txt":
                case "md":
                    return stripBom(new String(bytes, StandardCharsets.UTF_8));
                case "pdf":
                    try (PDDocument document = PDDocument.load(new ByteArrayInputStream(bytes))) {
                        PDFTextStripper stripper = new PDFTextStripper();
                        stripper.setSortByPosition(true);
                        return stripper.getText(document);
                    }
                case "docx":
                    return extractDocx(bytes);
                case "doc":
                    return extractDoc(bytes);
                default:
                    throw new BaseException("不支持的文件类型：" + extension);
            }
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            throw new BaseException("文件文本解析失败：" + e.getMessage(), e);
        }
    }

    private String extractDocx(byte[] bytes) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(bytes))) {
            for (IBodyElement element : document.getBodyElements()) {
                if (element instanceof XWPFParagraph) {
                    String line = ((XWPFParagraph) element).getText();
                    if (StringUtils.hasText(line)) {
                        sb.append(line).append('\n');
                    }
                } else if (element instanceof XWPFTable) {
                    for (XWPFTableRow row : ((XWPFTable) element).getRows()) {
                        for (XWPFTableCell cell : row.getTableCells()) {
                            if (StringUtils.hasText(cell.getText())) {
                                sb.append(cell.getText()).append('\t');
                            }
                        }
                        sb.append('\n');
                    }
                }
            }
        }
        return sb.toString();
    }

    private String extractDoc(byte[] bytes) throws Exception {
        try (HWPFDocument document = new HWPFDocument(new ByteArrayInputStream(bytes));
             WordExtractor extractor = new WordExtractor(document)) {
            return extractor.getText();
        }
    }

    private List<String> splitChunks(String text) {
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + CHUNK_SIZE, text.length());
            if (end < text.length()) {
                int boundary = findBoundary(text, start, end);
                if (boundary > start + CHUNK_SIZE / 2) {
                    end = boundary;
                }
            }
            String chunk = text.substring(start, end).trim();
            if (chunk.length() >= MIN_CHUNK_CHARS) {
                chunks.add(chunk);
            }
            if (end >= text.length()) {
                break;
            }
            int next = Math.max(start + 1, end - CHUNK_OVERLAP);
            start = next;
        }
        return chunks;
    }

    private int findBoundary(String text, int start, int end) {
        int floor = start + CHUNK_SIZE / 2;
        for (int i = end; i > floor; i--) {
            char c = text.charAt(i - 1);
            if (c == '\n' || c == '。' || c == '！' || c == '？' || c == ';' || c == '；') {
                return i;
            }
        }
        return end;
    }

    private String normalizeText(String text) {
        if (text == null) {
            return "";
        }
        String value = text.replace("\r\n", "\n")
                .replace('\r', '\n')
                .replace("\u0000", "")
                .replaceAll("[\\t\\x0B\\f]+", " ")
                .replaceAll(" *\\n *", "\n")
                .replaceAll("\\n{3,}", "\n\n");
        return value.trim();
    }

    private String stripBom(String value) {
        return value != null && value.startsWith("\uFEFF") ? value.substring(1) : value;
    }

    private String extensionOf(String fileName) {
        if (fileName == null) {
            return "";
        }
        int index = fileName.lastIndexOf('.');
        return index >= 0 ? fileName.substring(index + 1).toLowerCase() : "";
    }

    private synchronized void ensureInitialized() {
        if (initialized) {
            return;
        }
        indexDbPath = resolveIndexDbPath();
        try {
            Files.createDirectories(indexDbPath.getParent());
            try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + indexDbPath);
                 Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA busy_timeout=5000");
                statement.execute("PRAGMA journal_mode=WAL");
                statement.execute("CREATE TABLE IF NOT EXISTS kb_chunk ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                        + "node_id INTEGER NOT NULL,"
                        + "file_id INTEGER,"
                        + "file_name TEXT,"
                        + "chunk_index INTEGER NOT NULL,"
                        + "content TEXT NOT NULL,"
                        + "model TEXT NOT NULL,"
                        + "dim INTEGER NOT NULL,"
                        + "embedding BLOB NOT NULL,"
                        + "created_at TEXT NOT NULL)");
                statement.execute("CREATE INDEX IF NOT EXISTS idx_kb_chunk_node ON kb_chunk(node_id)");
                statement.execute("CREATE INDEX IF NOT EXISTS idx_kb_chunk_model ON kb_chunk(model)");
            }
            initialized = true;
            log.info("[知识库-本地索引] 索引库: {}", indexDbPath);
        } catch (Exception e) {
            throw new BaseException("初始化本地知识库索引失败：" + e.getMessage(), e);
        }
    }

    private Path resolveIndexDbPath() {
        String url = datasourceUrl == null ? "" : datasourceUrl.trim();
        if (url.startsWith("jdbc:sqlite:")) {
            String pathText = url.substring("jdbc:sqlite:".length());
            int queryIndex = pathText.indexOf('?');
            if (queryIndex >= 0) {
                pathText = pathText.substring(0, queryIndex);
            }
            try {
                Path appDb = Paths.get(pathText).toAbsolutePath().normalize();
                Path parent = appDb.getParent();
                if (parent != null) {
                    return parent.resolve("knowledge-index.db");
                }
            } catch (Exception e) {
                log.warn("[知识库-本地索引] 无法从数据源地址解析索引库路径：{}", e.getMessage());
            }
        }
        String localAppData = System.getenv("LOCALAPPDATA");
        Path base = StringUtils.hasText(localAppData)
                ? Paths.get(localAppData, "XingeSingle", "data")
                : Paths.get(System.getProperty("user.home"), "XingeSingle", "data");
        return base.resolve("knowledge-index.db").toAbsolutePath().normalize();
    }

    private Connection open() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + indexDbPath);
    }

    @Getter
    public static class SearchHit {
        private Long nodeId;
        private Long fileId;
        private String fileName;
        private String content;
        private double score;

        public void setNodeId(Long nodeId) {
            this.nodeId = nodeId;
        }

        public void setFileId(Long fileId) {
            this.fileId = fileId;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public void setScore(double score) {
            this.score = score;
        }
    }
}
