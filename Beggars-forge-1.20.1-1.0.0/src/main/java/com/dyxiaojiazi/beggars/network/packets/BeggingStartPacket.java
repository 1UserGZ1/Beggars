package com.dyxiaojiazi.beggars.network.packets;

import com.dyxiaojiazi.beggars.events.BeggingHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BeggingStartPacket {
    private final int entityId;

    public BeggingStartPacket(int entityId) {
        this.entityId = entityId;
    }

    public static void encode(BeggingStartPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.entityId);
    }

    public static BeggingStartPacket decode(FriendlyByteBuf buf) {
        return new BeggingStartPacket(buf.readInt());
    }

    public static void handle(BeggingStartPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = ctx.get().getSender();
            if (player == null) return;
            ServerLevel level = (ServerLevel) player.level();
            Entity entity = level.getEntity(msg.entityId);
            if (entity instanceof Mob mob) {
                BeggingHandler.startBegging(player, mob);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}