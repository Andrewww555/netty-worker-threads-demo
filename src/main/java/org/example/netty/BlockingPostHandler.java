package org.example.netty;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.handler.codec.http.HttpUtil;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

/**
 * Intentionally BLOCKING handler for POST requests, simulating heavy work via sleep.
 * This is to demonstrate how worker thread count influences parallel handling.
 */
public class BlockingPostHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
    private final long delayMs;
    private static final Logger log = LoggerFactory.getLogger(BlockingPostHandler.class);

    public BlockingPostHandler(long delayMs) {
        this.delayMs = delayMs;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest msg) throws Exception {
        if (msg.method() != HttpMethod.POST) {
            ctx.fireChannelRead(msg.retain());
            return;
        }
        String uri = msg.uri();
        if (!"/post".equals(uri)) {
            ctx.fireChannelRead(msg.retain());
            return;
        }

        log.debug("POST received on thread={} uri={} delayMs={}", Thread.currentThread().getName(), uri, delayMs);
        Instant start = Instant.now();
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        long tookMs = Duration.between(start, Instant.now()).toMillis();
        log.debug("POST done in {} ms on thread={}", tookMs, Thread.currentThread().getName());

        String body = "POST OK after " + tookMs + " ms";
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        FullHttpResponse response = new io.netty.handler.codec.http.DefaultFullHttpResponse(
                HttpVersion.HTTP_1_1,
                HttpResponseStatus.OK,
                Unpooled.wrappedBuffer(bytes)
        );
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain; charset=UTF-8");
        response.headers().setInt(HttpHeaderNames.CONTENT_LENGTH, bytes.length);
        boolean keepAlive = HttpUtil.isKeepAlive(msg);
        HttpUtil.setKeepAlive(response, keepAlive);
        if (keepAlive) {
            ctx.writeAndFlush(response);
        } else {
            ctx.writeAndFlush(response).addListener(f -> ctx.close());
        }
    }
}


