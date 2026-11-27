package com.grgbanking.wangdao.agent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 智能体框架配置（对应 yml 中 agent.* 配置段）
 * <p>设计原则：所有可变项集中在配置文件，代码不写死，应用级配置可覆盖全局配置。</p>
 *
 * <pre>
 * agent:
 *   llm:        全局 LLM 配置(OpenAI 兼容协议)
 *   executor:   流式任务线程池
 *   task:       任务注册表(停止/过期)
 *   prompts-dir: 可选的外部 prompt 目录(优先于 classpath, 支持不改包热更)
 *   apps:       智能体应用注册表(key 与 handler Bean name 一致)
 * </pre>
 */
@Data
@Component
@ConfigurationProperties(prefix = "agent")
public class AgentProperties {

    /** 全局 LLM 配置 */
    private Llm llm = new Llm();

    /** 数据库模型通道管理配置 */
    private ModelAdmin modelAdmin = new ModelAdmin();

    /** 流式任务执行线程池 */
    private Executor executor = new Executor();

    /** 任务注册表 */
    private Task task = new Task();

    /** 多轮对话记忆(仅 chat 类应用使用) */
    private Chat chat = new Chat();

    /** 可选的外部 prompt 目录(目录下的 *.txt 覆盖 classpath 同名模板) */
    private String promptsDir;

    /** 智能体应用注册表: key = 应用名(与 AgentWorkflowHandler#name() 一致) */
    private Map<String, AppConfig> apps = new LinkedHashMap<>();

    @Data
    public static class Llm {
        /** OpenAI 兼容接口地址, 如 https://api.deepseek.com */
        private String baseUrl;
        /** API Key */
        private String apiKey;
        /** 默认模型名 */
        private String model;
        /** 连接超时(毫秒) */
        private int connectTimeoutMs = 10000;
        /** 读超时(毫秒), 流式生成较慢需放宽 */
        private int readTimeoutMs = 600000;
    }

    /**
     * 数据库模型通道管理配置
     */
    @Data
    public static class ModelAdmin {
        /** API Key 的 AES 密钥，必须为16位；生产环境通过环境变量注入 */
        private String apiKeySecret;
        /** 启用配置缓存时间(毫秒)，写操作会立即失效缓存 */
        private long enabledCacheTtlMs = 5000;
        /** 测试连接超时时间(毫秒) */
        private int testConnectTimeoutMs = 15000;
    }

    @Data
    public static class Executor {
        private int coreSize = 4;
        private int maxSize = 16;
        private int queueCapacity = 100;
        private int keepAliveSeconds = 60;
    }

    @Data
    public static class Task {
        /** 任务上下文过期时间(秒), 过期自动清理 */
        private long expireSeconds = 3600;
    }

    /**
     * 多轮对话记忆配置
     * <p>会话以「用户 + 标书文档」为边界: 关闭面板不失效, 换文档即新建会话。</p>
     */
    @Data
    public static class Chat {
        /** 参与上下文的历史轮数(1 轮 = 1 问 1 答) */
        private int historyTurns = 8;
        /** 标书正文快照最大字符数(超出按首尾比例截断) */
        private int tenderMaxChars = 50000;
        /** 超长截断时保留的首部比例(%) */
        private int tenderHeadPercent = 60;
        /** 超长截断时保留的尾部比例(%) */
        private int tenderTailPercent = 20;
        /** 会话保留天数(按最后活跃时间清理; 0 表示次日即清理, 等价"当天有效") */
        private int retentionDays = 7;
        /** Redis 热窗口缓存时间(分钟), 0 表示关闭缓存 */
        private int cacheTtlMinutes = 30;
        /** 同一会话生成互斥锁时间(秒), 防止多标签页并发打乱消息顺序 */
        private int lockSeconds = 30;
    }

    /**
     * 单个智能体应用配置
     */
    @Data
    public static class AppConfig {
        /** 应用显示名(供 /v1/info 返回, 前端作为 agentUser 使用) */
        private String name;
        /** 前端携带的 Bearer Key(沿用原 Dify App Key, 保证前端零改动) */
        private String apiKey;
        /** prompt 模板文件名(相对 classpath:agent/prompts/ 或外部 prompts-dir) */
        private String prompt;
        /** 输出字段名(workflow_finished.outputs 中的 key), 默认 text */
        private String outputKey = "text";
        /** 应用级模型参数(覆盖全局) */
        private ModelConfig model = new ModelConfig();
    }

    /**
     * 模型调用参数(应用级可覆盖全局缺省)
     */
    @Data
    public static class ModelConfig {
        /** 模型名(为空则使用全局 llm.model) */
        private String model;
        /** 温度 */
        private Double temperature;
        /** 最大生成 token 数 */
        private Integer maxTokens;
        /**
         * 其他透传参数(如思考型模型的 enable_thinking / reasoning_effort,
         * 不同端点参数名不同, 按所用 API 文档在 yml 中配置, 原样并入请求体)
         */
        private Map<String, Object> extra = new LinkedHashMap<>();
    }
}
