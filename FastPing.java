package net.vansen.fastserverpings.pipeline;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import net.vansen.fastserverpings.pipeline.srv.Resolved;
import net.vansen.fastserverpings.pipeline.srv.SrvResolver;
import net.vansen.fastserverpings.pipeline.status.Status;
import net.vansen.fastserverpings.pipeline.status.StatusType;
import net.vansen.fastserverpings.pipeline.utils.VarIntUtils;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

public class FastPing {
    private static final int PROTOCOL_VERSION_1_8_9 = 47;
    private final SrvResolver srvResolver = new SrvResolver();

    public CompletableFuture<Status> ping(String rawAddress) {
        CompletableFuture<Status> future = new CompletableFuture<>();
        NioEventLoopGroup group = new NioEventLoopGroup(1);

        try {
            String host = rawAddress;
            int port = 25565;
            if (rawAddress.contains(":")) {
                String[] split = rawAddress.split(":", 2);
                host = split[0];
                port = Integer.parseInt(split[1]);
            }

            Resolved resolved = srvResolver.resolve(host, port);
            String targetHost = resolved.getHost();
            int targetPort = resolved.getPort();

            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(group)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 2000)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new PingHandler(targetHost, targetPort, future));
                        }
                    });

            ChannelFuture connectFuture = bootstrap.connect(targetHost, targetPort);
            connectFuture.addListener(f -> {
                if (!f.isSuccess()) {
                    group.shutdownGracefully();
                    future.complete(new Status(StatusType.OFFLINE, rawAddress, -1L, "Connection failed"));
                }
            });
        } catch (Exception e) {
            group.shutdownGracefully();
            future.complete(new Status(StatusType.OFFLINE, rawAddress, -1L, e.getMessage()));
        }

        future.whenComplete((status, err) -> group.shutdownGracefully());
        return future;
    }

    private static class PingHandler extends SimpleChannelInboundHandler<ByteBuf> {
        private final String host;
        private final int port;
        private final CompletableFuture<Status> future;
        private long startTimeNs;
        private boolean statusRequestSent = false;

        PingHandler(String host, int port, CompletableFuture<Status> future) {
            this.host = host;
            this.port = port;
            this.future = future;
        }

        @Override
        public void channelActive(ChannelHandlerContext ctx) {
            Channel ch = ctx.channel();
            startTimeNs = System.nanoTime();

            ByteBuf handshakePayload = Unpooled.buffer();
            VarIntUtils.writeVarInt(handshakePayload, 0x00);
            VarIntUtils.writeVarInt(handshakePayload, PROTOCOL_VERSION_1_8_9);
            byte[] hostBytes = host.getBytes(StandardCharsets.UTF_8);
            VarIntUtils.writeVarInt(handshakePayload, hostBytes.length);
            handshakePayload.writeBytes(hostBytes);
            handshakePayload.writeShort(port);
            VarIntUtils.writeVarInt(handshakePayload, 1);

            writeFramedPacket(ch, handshakePayload);
            handshakePayload.release();

            ByteBuf statusReq = Unpooled.buffer();
            VarIntUtils.writeVarInt(statusReq, 0x00);
            writeFramedPacket(ch, statusReq);
            statusReq.release();
            statusRequestSent = true;
        }

        private void writeFramedPacket(Channel ch, ByteBuf payload) {
            ByteBuf frame = Unpooled.buffer(5 + payload.readableBytes());
            VarIntUtils.writeVarInt(frame, payload.readableBytes());
            frame.writeBytes(payload, payload.readerIndex(), payload.readableBytes());
            ch.writeAndFlush(frame);
        }

        @Override
        protected void channelRead0(ChannelHandlerContext ctx, ByteBuf msg) {
            if (statusRequestSent && msg.readableBytes() > 0) {
                long elapsedMs = (System.nanoTime() - startTimeNs) / 1_000_000L;
                ctx.close();
                if (!future.isDone()) {
                    future.complete(new Status(StatusType.ONLINE, host + ":" + port, elapsedMs, "Status received"));
                }
            }
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            ctx.close();
            if (!future.isDone()) {
                future.complete(new Status(StatusType.OFFLINE, host + ":" + port, -1L, cause.getMessage()));
            }
        }
    }
}
