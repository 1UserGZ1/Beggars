package com.dyxiaojiazi.beggars.events;

import com.dyxiaojiazi.beggars.items.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ItemLockHandler {
    // 每 tick 强制第一格为碗，并清理背包中其他碗
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player == null || player.level().isClientSide) return;

        ItemStack first = player.getInventory().getItem(0);
        if (first.isEmpty() || first.getItem() != ModItems.BEGGING_BOWL.get()) {
            int bowlSlot = -1;
            for (int i = 1; i < player.getInventory().getContainerSize(); i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (!stack.isEmpty() && stack.getItem() == ModItems.BEGGING_BOWL.get()) {
                    bowlSlot = i;
                    break;
                }
            }
            ItemStack oldFirst = first.copy();
            if (bowlSlot != -1) {
                player.getInventory().setItem(0, player.getInventory().getItem(bowlSlot));
                player.getInventory().setItem(bowlSlot, ItemStack.EMPTY);
            } else {
                player.getInventory().setItem(0, new ItemStack(ModItems.BEGGING_BOWL.get()));
            }
            if (!oldFirst.isEmpty()) {
                if (!player.getInventory().add(oldFirst)) {
                    player.drop(oldFirst, false);
                }
            }
        } else {
            for (int i = 1; i < player.getInventory().getContainerSize(); i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (!stack.isEmpty() && stack.getItem() == ModItems.BEGGING_BOWL.get()) {
                    player.getInventory().setItem(i, ItemStack.EMPTY);
                }
            }
        }
    }

    // 禁止丢弃碗
    @SubscribeEvent
    public void onItemToss(ItemTossEvent event) {
        ItemStack stack = event.getEntity().getItem();
        if (!stack.isEmpty() && stack.getItem() == ModItems.BEGGING_BOWL.get()) {
            event.setCanceled(true);
            event.getPlayer().displayClientMessage(Component.literal("你不能丢弃乞讨碗！"), true);
        }
    }

    // 阻止所有右键交互（方块、实体、物品），包括骑马、开箱子、交易等
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (isHoldingBowl(event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (isHoldingBowl(event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (isHoldingBowl(event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    // 当玩家关闭容器时，清理容器中的碗（防止碗被放入箱子）
    @SubscribeEvent
    public void onContainerClose(PlayerContainerEvent.Close event) {
        Player player = event.getEntity();
        if (player == null || player.level().isClientSide) return;
        AbstractContainerMenu container = event.getContainer();
        if (container == null) return;
        // 遍历容器中的所有槽位，移除碗
        for (int i = 0; i < container.slots.size(); i++) {
            Slot slot = container.getSlot(i);
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty() && stack.getItem() == ModItems.BEGGING_BOWL.get()) {
                slot.set(ItemStack.EMPTY);
                // 提示玩家
                player.displayClientMessage(Component.literal("乞讨碗已被移除！"), true);
            }
        }
    }

    // 死亡不掉落
    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player) {
            event.getDrops().removeIf(itemEntity -> {
                ItemStack stack = itemEntity.getItem();
                return !stack.isEmpty() && stack.getItem() == ModItems.BEGGING_BOWL.get();
            });
        }
    }

    private boolean isHoldingBowl(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == ModItems.BEGGING_BOWL.get();
    }
}