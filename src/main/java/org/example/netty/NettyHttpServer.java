package org.example.netty;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;

public class NettyHttpServer {
    public static void main(String[] args) throws InterruptedException {
        int port = getIntArg(args, 0, 8080);
        int workerThreads = getIntArg(args, 1, 1); // compare 1 vs 2
        long postDelayMs = getLongArg(args, 2, 2000L); // blocking delay for POST

        EventLoopGroup bossGroup = new NioEventLoopGroup(1);
        EventLoopGroup workerGroup = new NioEventLoopGroup(workerThreads);
        try {
            ServerBootstrap b = new ServerBootstrap();
            b.option(ChannelOption.SO_BACKLOG, 1024);
            b.childOption(ChannelOption.SO_KEEPALIVE, true);
            b.group(bossGroup, workerGroup)
             .channel(NioServerSocketChannel.class)
             .handler(new LoggingHandler(LogLevel.DEBUG))
             .childHandler(new ChannelInitializer<SocketChannel>() {
                 @Override
                 protected void initChannel(SocketChannel ch) {
                     ch.pipeline()
                       .addLast(new LoggingHandler(LogLevel.DEBUG))
                       .addLast(new HttpServerCodec())
                       .addLast(new HttpObjectAggregator(1_048_576))
                       .addLast(new BlockingPostHandler(postDelayMs))
                       .addLast(new GetRequestHandler());
                 }
             });

            ChannelFuture f = b.bind(port).sync();
            Channel serverChannel = f.channel();
            System.out.printf("Netty HTTP server started on port %d with %d worker thread(s), POST delay %d ms%n",
                    port, workerThreads, postDelayMs);
            serverChannel.closeFuture().sync();
        } finally {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }

    private static int getIntArg(String[] args, int index, int defaultValue) {
        if (args == null || args.length <= index) return defaultValue;
        try { return Integer.parseInt(args[index]); } catch (Exception ignored) { return defaultValue; }
    }

    private static long getLongArg(String[] args, int index, long defaultValue) {
        if (args == null || args.length <= index) return defaultValue;
        try { return Long.parseLong(args[index]); } catch (Exception ignored) { return defaultValue; }
    }
}


