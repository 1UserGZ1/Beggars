package com.dyxiaojiazi.beggars.events;

import com.dyxiaojiazi.beggars.BeggarsMod;
import com.dyxiaojiazi.beggars.Config;
import com.dyxiaojiazi.beggars.effects.ModEffects;
import com.dyxiaojiazi.beggars.items.ModItems;
import com.dyxiaojiazi.beggars.rewards.RewardManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;
import java.util.concurrent.*;

public class BeggingHandler {
    private static final Map<UUID, ScheduledFuture<?>> pendingTasks = new ConcurrentHashMap<>();
    private static final Map<UUID, UUID> playerToTarget = new ConcurrentHashMap<>();
    private static final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    private static final int COOLDOWN_MIN = 12000;
    private static final int COOLDOWN_MAX = 18000;
    private static final int CHARGE_TICKS = 60; // 3秒

    // 保底计数 NBT 键名
    private static final String KEY_TOTAL_BEGS = "beggar_total_begs";
    private static final String KEY_COMMON_COUNT = "beggar_common_count";
    private static final String KEY_RARE_COUNT   = "beggar_rare_count";
    private static final String KEY_EPIC_COUNT   = "beggar_epic_count";
    private static final String KEY_LEGEND_COUNT = "beggar_legend_count";

    // 保底阈值
    private static final int THRESHOLD_COMMON_TO_RARE = 10;
    private static final int THRESHOLD_RARE_TO_EPIC   = 10;
    private static final int THRESHOLD_EPIC_TO_LEGEND = 5;
    private static final int THRESHOLD_LEGEND_TO_MYTHIC = 3;

    // ===== 物品池（普通~神话） =====
    private static final List<ItemStack> commonPool = Arrays.asList(
            new ItemStack(Items.IRON_INGOT),
            new ItemStack(Items.GOLD_INGOT),
            new ItemStack(Items.REDSTONE),
            new ItemStack(Items.LAPIS_LAZULI),
            new ItemStack(Items.QUARTZ),
            new ItemStack(Items.COAL),
            new ItemStack(Items.COPPER_INGOT),
            new ItemStack(Items.AMETHYST_SHARD)
    );
    private static final List<ItemStack> rarePool = Arrays.asList(
            new ItemStack(Items.ENDER_PEARL),
            new ItemStack(Items.BLAZE_ROD),
            new ItemStack(Items.GHAST_TEAR),
            new ItemStack(Items.ENCHANTED_BOOK),
            new ItemStack(Items.DIAMOND),
            new ItemStack(Items.EMERALD)
    );
    private static final List<ItemStack> epicPool = Arrays.asList(
            new ItemStack(Items.NETHERITE_SCRAP),
            new ItemStack(Items.NETHER_STAR),
            new ItemStack(Items.DRAGON_HEAD),
            new ItemStack(Items.ELYTRA),
            new ItemStack(Items.HEART_OF_THE_SEA)
    );
    private static final List<ItemStack> legendPool = Arrays.asList(
            new ItemStack(Items.NETHERITE_INGOT),
            new ItemStack(Items.BEACON)
    );
    private static final List<ItemStack> mythicPool = Arrays.asList(
            new ItemStack(Items.ENCHANTED_GOLDEN_APPLE)
    );

    // ========== 主入口 ==========
    public static void startBegging(Player player, Mob target) {
        BeggarsMod.LOGGER.info("收到乞讨请求，玩家: {}, 目标: {}", player.getName().getString(), target.getName().getString());

        if (player.level().isClientSide) return;
        UUID playerId = player.getUUID();

        cancelBegging(player);

        String failReason = checkValid(player, target);
        if (failReason != null) {
            player.displayClientMessage(Component.literal("§c乞讨失败: " + failReason), true);
            return;
        }

        if (hasGenerousEffect(target)) {
            String name = target.getName().getString();
            player.displayClientMessage(Component.literal("§c" + name + " 已经慷慨解囊了，暂时不想再给。"), true);
            return;
        }

        MobProtectionHandler.protectMob(target.getUUID(), playerId);
        target.lookAt(player, 30.0F, 30.0F);
        target.getNavigation().stop();
        target.setGlowingTag(true);
        playerToTarget.put(playerId, target.getUUID());

        long delayMs = CHARGE_TICKS * 50L;
        player.displayClientMessage(Component.literal("§b乞讨中... 3秒... 请持续按住右键和蹲下"), true);

        ScheduledFuture<?> future = executor.schedule(() -> {
            ((ServerLevel) player.level()).getServer().execute(() -> {
                try {
                    if (!player.isAlive() || !target.isAlive()) {
                        closeGlowAndCleanup(playerId, target);
                        return;
                    }

                    String check = checkValid(player, target);
                    if (check != null) {
                        player.displayClientMessage(Component.literal("§c乞讨中断: " + check), true);
                        closeGlowAndCleanup(playerId, target);
                        return;
                    }

                    if (hasGenerousEffect(target)) {
                        String name = target.getName().getString();
                        player.displayClientMessage(Component.literal("§c" + name + " 已经慷慨解囊了，暂时不想再给。"), true);
                        closeGlowAndCleanup(playerId, target);
                        return;
                    }

                    processBegging(player, target);
                    closeGlowAndCleanup(playerId, target);
                } catch (Exception e) {
                    BeggarsMod.LOGGER.error("乞讨任务执行异常", e);
                    closeGlowAndCleanup(playerId, target);
                }
            });
        }, delayMs, TimeUnit.MILLISECONDS);

        pendingTasks.put(playerId, future);
    }

    public static void cancelBegging(Player player) {
        UUID playerId = player.getUUID();
        ScheduledFuture<?> future = pendingTasks.remove(playerId);
        if (future != null) {
            future.cancel(false);
            BeggarsMod.LOGGER.debug("取消乞讨任务");
            player.displayClientMessage(Component.literal("§e乞讨已取消"), true);
        }
        UUID targetId = playerToTarget.remove(playerId);
        if (targetId != null && player.level() instanceof ServerLevel level) {
            net.minecraft.world.entity.Entity entity = level.getEntity(targetId);
            if (entity != null) entity.setGlowingTag(false);
        }
    }

    private static void closeGlowAndCleanup(UUID playerId, LivingEntity target) {
        if (target != null) target.setGlowingTag(false);
        playerToTarget.remove(playerId);
        pendingTasks.remove(playerId);
    }

    private static String checkValid(Player player, LivingEntity target) {
        if (player.distanceTo(target) > 6.0) return "距离过远（需要 ≤6 格）";
        if (!player.isCrouching()) return "未蹲下（请按住 Shift）";
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();
        boolean hasBowl = (!mainHand.isEmpty() && mainHand.getItem() == ModItems.BEGGING_BOWL.get()) ||
                (!offHand.isEmpty() && offHand.getItem() == ModItems.BEGGING_BOWL.get());
        if (!hasBowl) return "未手持乞讨碗（请选中第一格）";
        return null;
    }

    private static boolean hasGenerousEffect(LivingEntity entity) {
        if (entity.hasEffect(ModEffects.GENEROUS.get())) return true;
        CompoundTag tag = entity.getPersistentData();
        if (tag.contains("BeggarsGenerousEnd")) {
            long endTime = tag.getLong("BeggarsGenerousEnd");
            if (entity.level().getGameTime() < endTime) return true;
            else tag.remove("BeggarsGenerousEnd");
        }
        return false;
    }

    // ========== 乞讨成功处理 ==========
    private static void processBegging(Player player, LivingEntity target) {
        closeGlowAndCleanup(player.getUUID(), target);
        BeggarsMod.LOGGER.info("执行乞讨逻辑，玩家: {}, 目标: {}", player.getName().getString(), target.getName().getString());

        pendingTasks.remove(player.getUUID());
        MobProtectionHandler.unprotectMob(target.getUUID());

        boolean isSpecial = false;
        List<ItemStack> rewards; // 只声明一次

        if (player.getRandom().nextFloat() < Config.COMMON.randomReplaceChance.get()) {
            rewards = generateSpecialRewards(player);
            isSpecial = true;
        } else {
            rewards = RewardManager.generateRewards(target, (ServerLevel) player.level(), player);
            if (rewards.isEmpty()) rewards.add(new ItemStack(Items.BREAD, 3));
            incrementPlayerCounter(player, KEY_COMMON_COUNT, 1);
        }

        // 限制所有物品的堆叠数（防止工具、牛奶桶等超过最大堆叠）
        for (int i = 0; i < rewards.size(); i++) {
            ItemStack stack = rewards.get(i);
            int maxStack = stack.getMaxStackSize();
            if (stack.getCount() > maxStack) {
                stack.setCount(maxStack);
            }
        }

        // 特殊奖励提示
        if (isSpecial) {
            player.displayClientMessage(
                    Component.literal("§6你获得了意外的恩赐！"),
                    false
            );
            SoundEvent bonusSound = ForgeRegistries.SOUND_EVENTS.getValue(BeggarsMod.id("random_bonus"));
            if (bonusSound == null) bonusSound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.levelup"));
            if (bonusSound != null) {
                player.level().playSound(null, player.blockPosition(), bonusSound, SoundSource.PLAYERS, 1.0f, 1.0f);
            }
        }

        int totalCount = 0;
        for (ItemStack stack : rewards) {
            if (!player.getInventory().add(stack)) player.drop(stack, false);
            totalCount += stack.getCount();
        }

        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, Config.COMMON.regenDuration.get(), 1));

        SoundEvent successSound = ForgeRegistries.SOUND_EVENTS.getValue(BeggarsMod.id("begging_success"));
        if (successSound == null) successSound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.note_block.chime"));
        if (successSound != null) {
            player.level().playSound(null, player.blockPosition(), successSound, SoundSource.PLAYERS, 1.0f, 1.0f);
        }

        player.displayClientMessage(Component.literal("§a乞讨成功！获得了施舍！"), true);
        BeggarsMod.LOGGER.info("成功给予 {} 个物品", totalCount);

        applyGenerousEffect(target, (ServerLevel) player.level());
        startGazePeriod(target, player);

        incrementPlayerCounter(player, KEY_TOTAL_BEGS, 1);
    }

    // ===== 特殊奖励生成（权重优化，开局史诗以上为0） =====
    private static List<ItemStack> generateSpecialRewards(Player player) {
        // 各池子
        List<ItemStack> poolCommon = new ArrayList<>(commonPool);
        List<ItemStack> poolRare = new ArrayList<>(rarePool);
        List<ItemStack> poolEpic = new ArrayList<>(epicPool);
        List<ItemStack> poolLegend = new ArrayList<>(legendPool);
        List<ItemStack> poolMythic = new ArrayList<>(mythicPool);

        long gameTime = player.level().getGameTime();
        int totalBegs = player.getPersistentData().getInt(KEY_TOTAL_BEGS);

        // 权重：普通初始极高，稀有中等，史诗开局为0，传奇神话为0
        int wCommon = 150 + (int)(gameTime / 12000) * 2 + totalBegs / 5;
        int wRare   = 25  + (int)(gameTime / 6000) + totalBegs / 10;
        int wEpic   = Math.max(0, (int)(gameTime / 12000) - 1 + totalBegs / 50);
        int wLegend = Math.max(0, (int)(gameTime / 24000) - 2 + totalBegs / 100);
        int wMythic = Math.max(0, (int)(gameTime / 48000) - 3 + totalBegs / 200);

        int types = 3 + player.getRandom().nextInt(3);
        Set<String> usedKeys = new HashSet<>();
        List<ItemStack> selectedTypes = new ArrayList<>();

        for (int i = 0; i < types; i++) {
            int totalWeight = wCommon + wRare + wEpic + wLegend + wMythic;
            if (totalWeight <= 0) { totalWeight = 1; wCommon = 1; }
            int roll = player.getRandom().nextInt(totalWeight);
            List<ItemStack> chosenPool = null;
            if (roll < wCommon) {
                chosenPool = poolCommon;
            } else if (roll < wCommon + wRare) {
                chosenPool = poolRare;
            } else if (roll < wCommon + wRare + wEpic) {
                chosenPool = poolEpic;
            } else if (roll < wCommon + wRare + wEpic + wLegend) {
                chosenPool = poolLegend;
            } else {
                chosenPool = poolMythic;
            }
            if (chosenPool == null || chosenPool.isEmpty()) {
                chosenPool = poolCommon;
                if (chosenPool.isEmpty()) {
                    chosenPool = new ArrayList<>(Arrays.asList(new ItemStack(Items.IRON_INGOT)));
                }
            }
            List<ItemStack> available = new ArrayList<>();
            for (ItemStack stack : chosenPool) {
                String key = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                if (!usedKeys.contains(key)) {
                    available.add(stack);
                }
            }
            if (available.isEmpty()) {
                available = new ArrayList<>(chosenPool);
            }
            ItemStack chosen = available.get(player.getRandom().nextInt(available.size()));
            usedKeys.add(BuiltInRegistries.ITEM.getKey(chosen.getItem()).toString());
            ItemStack copy = chosen.copy();
            if (copy.getItem() == Items.ENCHANTED_BOOK) {
                copy = getRandomEnchantedBook();
            }
            selectedTypes.add(copy);
        }

        int totalMin = 10, totalMax = 30;
        int total = totalMin + player.getRandom().nextInt(totalMax - totalMin + 1);
        int[] counts = new int[selectedTypes.size()];
        for (int i = 0; i < counts.length; i++) {
            counts[i] = 1;
            total--;
        }
        while (total > 0) {
            counts[player.getRandom().nextInt(counts.length)]++;
            total--;
        }

        List<ItemStack> rewards = new ArrayList<>();
        for (int i = 0; i < selectedTypes.size(); i++) {
            ItemStack stack = selectedTypes.get(i);
            int count = counts[i];
            int maxStack = stack.getMaxStackSize();
            count = Math.min(count, maxStack);
            stack.setCount(count);
            rewards.add(stack);
        }
        return rewards;
    }

    private static ItemStack getRandomEnchantedBook() {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        List<Enchantment> enchantments = new ArrayList<>();
        for (Enchantment enchant : BuiltInRegistries.ENCHANTMENT) {
            if (!enchant.isTreasureOnly() && !enchant.isCurse()) {
                enchantments.add(enchant);
            }
        }
        if (!enchantments.isEmpty()) {
            Enchantment chosen = enchantments.get(new Random().nextInt(enchantments.size()));
            int level = chosen.getMinLevel() + new Random().nextInt(chosen.getMaxLevel() - chosen.getMinLevel() + 1);
            EnchantedBookItem.addEnchantment(book, new EnchantmentInstance(chosen, level));
        }
        return book;
    }

    // ===== 玩家计数器工具 =====
    private static void incrementPlayerCounter(Player player, String key, int amount) {
        CompoundTag data = player.getPersistentData();
        int current = data.getInt(key);
        data.putInt(key, current + amount);
    }

    // ===== 冷却和注视 =====
    private static void applyGenerousEffect(LivingEntity entity, ServerLevel level) {
        int duration = COOLDOWN_MIN + level.random.nextInt(COOLDOWN_MAX - COOLDOWN_MIN + 1);
        entity.addEffect(new MobEffectInstance(ModEffects.GENEROUS.get(), duration, 0, false, true, true));
        entity.getPersistentData().putLong("BeggarsGenerousEnd", level.getGameTime() + duration);
    }

    private static void startGazePeriod(LivingEntity entity, Player player) {
        if (entity instanceof Mob mob) {
            LivingEntity oldTarget = mob.getTarget();
            mob.lookAt(player, 30.0F, 30.0F);
            mob.getNavigation().stop();
            mob.setNoAi(true);
            executor.schedule(() -> {
                if (mob.isAlive()) {
                    mob.setNoAi(false);
                    if (oldTarget != null && oldTarget.isAlive()) mob.setTarget(oldTarget);
                }
            }, 40 * 50L, TimeUnit.MILLISECONDS);
        }
    }
}