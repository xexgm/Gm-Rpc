package com.gm.rpcdemo;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;

/**
 * @Author: xexgm
 * desc: 远程方法计算的提供者
 *       这里 Provider 启动 Netty 服务端，接收连接，并把计算结果返回给 Consumer
 */
public class Provider {
    public static void main(String[] args) throws InterruptedException {
        ServerBootstrap serverBootstrap = new ServerBootstrap();
        serverBootstrap.group(new NioEventLoopGroup(1), new NioEventLoopGroup(4))
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<NioSocketChannel>() { // serverBootStrap 有两层channel，父channel（接受连接），子channel（处理数据）
                                                                            // 这里用childHandler配置每个客户端连接的channel处理器
                    @Override
                    protected void initChannel(NioSocketChannel nioSocketChannel) throws Exception {
                        nioSocketChannel.pipeline()
                                .addLast(new LineBasedFrameDecoder(1024)) // 基于行的解码器，一行的最大长度1024
                                .addLast(new StringDecoder())
                                .addLast(new StringEncoder())
                                .addLast(new SimpleChannelInboundHandler<String>() {
                                    @Override
                                    protected void channelRead0(ChannelHandlerContext channelHandlerContext, String s) throws Exception {
                                        // add,1,2
                                        String[] split = s.split(",");
                                        if (split[0].equals("add")) {
                                            int a = Integer.parseInt(split[1]);
                                            int b = Integer.parseInt(split[2]);
                                            int res = add(a, b);
                                            channelHandlerContext.writeAndFlush(res+"\n");
                                        }
                                    }
                                });
                    }
                });
        // 绑定端口
        ChannelFuture bind = serverBootstrap.bind(8888);
        // 等待绑定成功
        bind.sync();
    }

    private static int add(int a, int b) {
        return a+b;
    }
}
