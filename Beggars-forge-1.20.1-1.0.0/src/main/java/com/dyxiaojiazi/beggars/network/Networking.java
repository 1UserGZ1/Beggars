package com.dyxiaojiazi.beggars.network;

import com.dyxiaojiazi.beggars.BeggarsMod;
import com.dyxiaojiazi.beggars.network.packets.BeggingCancelPacket;
import com.dyxiaojiazi.beggars.network.packets.BeggingStartPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class Networking {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BeggarsMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );
    private static int id = 0;

    public static void registerMessages() {
        CHANNEL.registerMessage(id++, BeggingStartPacket.class, BeggingStartPacket::encode, BeggingStartPacket::decode, BeggingStartPacket::handle);
        CHANNEL.registerMessage(id++, BeggingCancelPacket.class, BeggingCancelPacket::encode, BeggingCancelPacket::decode, BeggingCancelPacket::handle);
        BeggarsMod.LOGGER.info("网络包注册完成");
    }
}