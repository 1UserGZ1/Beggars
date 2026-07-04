package com.dyxiaojiazi.beggars.events;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CraftingDisableHandler {
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().getBlockState(event.getPos()).getBlock() == net.minecraft.world.level.block.Blocks.CRAFTING_TABLE) {
            event.setCanceled(true);
            event.getEntity().displayClientMessage(net.minecraft.network.chat.Component.literal("你不能使用工作台！"), true);
        }
    }
    // 移除了合成事件监听，保留2x2合成
}