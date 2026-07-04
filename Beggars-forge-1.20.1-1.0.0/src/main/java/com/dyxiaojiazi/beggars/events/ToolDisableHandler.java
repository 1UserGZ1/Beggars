package com.dyxiaojiazi.beggars.events;

import com.dyxiaojiazi.beggars.BeggarsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ToolDisableHandler {
    private static final TagKey<Item> DISABLED_TAG = TagKey.create(Registries.ITEM, BeggarsMod.id("disabled_tools"));

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        ItemStack stack = event.getPlayer().getMainHandItem();
        if (isDisabledTool(stack)) {
            event.setCanceled(true);
            event.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.translatable("message.beggars.tool_disabled"), true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onItemUse(PlayerInteractEvent.RightClickItem event) {
        if (isDisabledTool(event.getItemStack())) {
            event.setCanceled(true);
            event.getEntity().displayClientMessage(net.minecraft.network.chat.Component.translatable("message.beggars.tool_disabled"), true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onBlockInteract(PlayerInteractEvent.RightClickBlock event) {
        if (isDisabledTool(event.getItemStack())) {
            event.setCanceled(true);
            event.getEntity().displayClientMessage(net.minecraft.network.chat.Component.translatable("message.beggars.tool_disabled"), true);
        }
    }

    private boolean isDisabledTool(ItemStack stack) {
        return !stack.isEmpty() && stack.is(DISABLED_TAG);
    }
}