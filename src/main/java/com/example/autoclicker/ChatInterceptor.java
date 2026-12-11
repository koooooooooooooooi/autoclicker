package com.example.autoclicker;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C01PacketChatMessage;

/**
 * Sits in the outgoing packet pipeline. Chat messages that start with "~autoclicker"
 * are handled locally and never sent to the server.
 */
public class ChatInterceptor extends ChannelDuplexHandler {
    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if (msg instanceof C01PacketChatMessage) {
            final String text = ((C01PacketChatMessage) msg).getMessage();
            if (CommandHandler.isOurCommand(text)) {
                Minecraft.getMinecraft().addScheduledTask(new Runnable() {
                    @Override
                    public void run() {
                        CommandHandler.handle(text);
                    }
                });
                return; // swallow the packet
            }
        }
        super.write(ctx, msg, promise);
    }
}
