package com.dyxiaojiazi.beggars.network.packets;

import com.dyxiaojiazi.beggars.events.BeggingHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BeggingCancelPacket {
    public static void encode(BeggingCancelPacket msg, FriendlyByteBuf buf) {}

    public static BeggingCancelPacket decode(FriendlyByteBuf buf) { return new BeggingCancelPacket(); }

    public static void handle(BeggingCancelPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = ctx.get().getSender();
            if (player != null) {
                BeggingHandler.cancelBegging(player);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}