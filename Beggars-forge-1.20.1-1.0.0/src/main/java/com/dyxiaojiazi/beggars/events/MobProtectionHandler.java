package com.dyxiaojiazi.beggars.events;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MobProtectionHandler {
    private static final Map<UUID, UUID> protectedMobs = new ConcurrentHashMap<>();

    public static void protectMob(UUID mobUUID, UUID playerUUID) {
        protectedMobs.put(mobUUID, playerUUID);
    }

    public static void unprotectMob(UUID mobUUID) {
        protectedMobs.remove(mobUUID);
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        LivingEntity target = event.getEntity();
        if (target == null) return;
        UUID targetUUID = target.getUUID();
        if (protectedMobs.containsKey(targetUUID)) {
            if (event.getSource().getEntity() instanceof Player player) {
                if (player.getUUID().equals(protectedMobs.get(targetUUID))) {
                    event.setCanceled(true);
                }
            }
        }
    }
}