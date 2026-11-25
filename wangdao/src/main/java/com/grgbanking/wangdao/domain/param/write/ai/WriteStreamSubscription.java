package com.grgbanking.wangdao.domain.param.write.ai;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.reactivestreams.Subscription;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.Disposable;
import reactor.core.publisher.Sinks;

@Data
@ApiModel("写作 - 流式订阅")
public class WriteStreamSubscription {

    private Disposable disposable;
    private Subscription subscription;
    private long createTime;
    private boolean cancelled;
    Sinks.Many<ServerSentEvent<String>> sink = null;

    public WriteStreamSubscription(Subscription subscription, Sinks.Many<ServerSentEvent<String>> sink) {
        this.subscription = subscription;
        this.createTime = System.currentTimeMillis();
        this.cancelled = false;
        this.sink = sink;
    }

    public WriteStreamSubscription(Disposable subscription, Sinks.Many<ServerSentEvent<String>> sink) {
        this.disposable = subscription;
        this.createTime = System.currentTimeMillis();
        this.cancelled = false;
        this.sink = sink;
    }

    public void cancel() {
        if (!isCancelled()) {
            // 然后取消订阅
            disposable.dispose();
        }
    }

    public boolean isCancelled() {
        return disposable.isDisposed();
    }
}
