package com.dyxiaojiazi.beggars.events;

import com.dyxiaojiazi.beggars.BeggarsMod;
import com.dyxiaojiazi.beggars.items.ModItems;
import com.dyxiaojiazi.beggars.network.Networking;
import com.dyxiaojiazi.beggars.network.packets.BeggingCancelPacket;
import com.dyxiaojiazi.beggars.network.packets.BeggingStartPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BeggarsMod.MODID, value = Dist.CLIENT)
public class ClientBeggingHandler {
    public static int chargeTicks = 0;  // 当前蓄力进度
    private static Entity targetedEntity = null;
    public static boolean hasStarted = false;
    private static final int CHARGE_TICKS = 60; // 3秒

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) return;

        boolean holdingBowl = player.getInventory().getSelected() != null &&
                player.getInventory().getSelected().getItem() == ModItems.BEGGING_BOWL.get();
        boolean sneaking = player.isCrouching();
        boolean rightClick = mc.options.keyUse.isDown();
        HitResult hit = mc.hitResult;
        Entity target = null;
        if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
            target = ((EntityHitResult) hit).getEntity();
        }
        boolean canStart = holdingBowl && sneaking && rightClick && target instanceof LivingEntity &&
                player.distanceTo(target) <= 6;

        if (hasStarted) {
            if (!sneaking || !rightClick || targetedEntity == null || !targetedEntity.isAlive() ||
                    player.distanceTo(targetedEntity) > 6) {
                Networking.CHANNEL.sendToServer(new BeggingCancelPacket());
                reset();
                return;
            }
            // 更新蓄力进度
            chargeTicks++;
            if (chargeTicks >= CHARGE_TICKS) {
                // 蓄力完成，客户端无需额外操作，等待服务端结果
                reset();
            }
            return;
        }

        if (canStart) {
            targetedEntity = target;
            Networking.CHANNEL.sendToServer(new BeggingStartPacket(target.getId()));
            hasStarted = true;
            chargeTicks = 0;
            BeggarsMod.LOGGER.debug("客户端发送开始乞讨包");
        } else {
            reset();
        }
    }

    private static void reset() {
        hasStarted = false;
        targetedEntity = null;
        chargeTicks = 0;
    }
}