package com.dyxiaojiazi.beggars.rewards;

import com.dyxiaojiazi.beggars.BeggarsMod;
import com.dyxiaojiazi.beggars.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;

import java.util.*;

public class RewardManager {
    private static Map<ResourceLocation, RewardEntry> entityRewards = new HashMap<>();
    private static Map<ResourceLocation, RewardEntry> biomeRewards = new HashMap<>();
    private static boolean loaded = false;
    private static List<ItemStack> allVanillaItems = new ArrayList<>();

    public static void loadDefaults() {
        if (loaded) return;
        loaded = true;
        BeggarsMod.LOGGER.info("加载默认奖励配置");

        // ========== 生物奖励 ==========
        entityRewards.put(new ResourceLocation("minecraft:cow"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:beef", 3, 6),
                        new ItemEntry("minecraft:leather", 2, 4),
                        new ItemEntry("minecraft:milk_bucket", 1, 1),
                        new ItemEntry("minecraft:bone", 1, 2)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:sheep"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:mutton", 3, 5),
                        new ItemEntry("minecraft:white_wool", 2, 4),
                        new ItemEntry("minecraft:black_wool", 1, 2)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:pig"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:porkchop", 3, 5),
                        new ItemEntry("minecraft:leather", 1, 2),
                        new ItemEntry("minecraft:carrot", 2, 4)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:chicken"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:chicken", 3, 5),
                        new ItemEntry("minecraft:feather", 2, 4),
                        new ItemEntry("minecraft:egg", 2, 4)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:rabbit"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:rabbit", 2, 4),
                        new ItemEntry("minecraft:rabbit_foot", 1, 1),
                        new ItemEntry("minecraft:rabbit_hide", 2, 4)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:zombie"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:rotten_flesh", 4, 8),
                        new ItemEntry("minecraft:bone", 2, 4),
                        new ItemEntry("minecraft:iron_ingot", 1, 2),
                        new ItemEntry("minecraft:carrot", 1, 3)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:skeleton"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:bone", 3, 6),
                        new ItemEntry("minecraft:arrow", 4, 8),
                        new ItemEntry("minecraft:bow", 1, 1)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:creeper"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:gunpowder", 3, 6),
                        new ItemEntry("minecraft:tnt", 1, 1)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:spider"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:string", 3, 6),
                        new ItemEntry("minecraft:spider_eye", 2, 4)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:witch"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:glass_bottle", 2, 4),
                        new ItemEntry("minecraft:sugar", 2, 4),
                        new ItemEntry("minecraft:spider_eye", 2, 4),
                        new ItemEntry("minecraft:gunpowder", 2, 4),
                        new ItemEntry("minecraft:redstone", 2, 5)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:enderman"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:ender_pearl", 2, 4),
                        new ItemEntry("minecraft:chorus_fruit", 3, 6)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:zombified_piglin"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:gold_nugget", 4, 8),
                        new ItemEntry("minecraft:rotten_flesh", 3, 6),
                        new ItemEntry("minecraft:gold_ingot", 1, 2)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:blaze"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:blaze_rod", 2, 4),
                        new ItemEntry("minecraft:blaze_powder", 2, 5)
                )
        ));
        entityRewards.put(new ResourceLocation("minecraft:ghast"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:ghast_tear", 1, 1),
                        new ItemEntry("minecraft:gunpowder", 4, 8)
                )
        ));

        // ========== 群系特产 ==========
        biomeRewards.put(new ResourceLocation("minecraft:forest"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:apple", 3, 6),
                        new ItemEntry("minecraft:stick", 4, 8),
                        new ItemEntry("minecraft:oak_log", 2, 4)
                )
        ));
        biomeRewards.put(new ResourceLocation("minecraft:desert"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:sand", 6, 12),
                        new ItemEntry("minecraft:bone", 3, 6),
                        new ItemEntry("minecraft:cactus", 2, 4)
                )
        ));
        biomeRewards.put(new ResourceLocation("minecraft:plains"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:wheat_seeds", 4, 8),
                        new ItemEntry("minecraft:grass", 4, 8),
                        new ItemEntry("minecraft:poppy", 2, 4)
                )
        ));
        biomeRewards.put(new ResourceLocation("minecraft:taiga"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:spruce_log", 2, 4),
                        new ItemEntry("minecraft:sweet_berries", 3, 6)
                )
        ));
        biomeRewards.put(new ResourceLocation("minecraft:swamp"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:clay_ball", 3, 6),
                        new ItemEntry("minecraft:lily_pad", 2, 4),
                        new ItemEntry("minecraft:vine", 2, 4)
                )
        ));
        biomeRewards.put(new ResourceLocation("minecraft:ocean"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:cod", 3, 6),
                        new ItemEntry("minecraft:kelp", 4, 8)
                )
        ));
        biomeRewards.put(new ResourceLocation("minecraft:mountains"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:andesite", 3, 6),
                        new ItemEntry("minecraft:granite", 3, 6),
                        new ItemEntry("minecraft:iron_nugget", 2, 5)
                )
        ));
        biomeRewards.put(new ResourceLocation("minecraft:jungle"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:bamboo", 3, 6),
                        new ItemEntry("minecraft:cocoa_beans", 2, 4),
                        new ItemEntry("minecraft:melon_slice", 3, 6)
                )
        ));
        biomeRewards.put(new ResourceLocation("minecraft:badlands"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:red_sand", 4, 8),
                        new ItemEntry("minecraft:terracotta", 3, 6)
                )
        ));
        biomeRewards.put(new ResourceLocation("minecraft:snowy_plains"), new RewardEntry(
                Arrays.asList(
                        new ItemEntry("minecraft:snowball", 6, 12),
                        new ItemEntry("minecraft:ice", 3, 6)
                )
        ));

        // 保底物品池
        BuiltInRegistries.ITEM.forEach(item -> {
            if (item.builtInRegistryHolder().key().location().getNamespace().equals("minecraft")) {
                allVanillaItems.add(new ItemStack(item));
            }
        });
        BeggarsMod.LOGGER.info("奖励配置加载完成，实体: {}, 群系: {}, 保底物品池大小: {}",
                entityRewards.size(), biomeRewards.size(), allVanillaItems.size());
    }

    public static List<ItemStack> generateRewards(LivingEntity target, ServerLevel level, Player player) {
        loadDefaults();

        // 村民特殊处理
        if (target instanceof Villager villager) {
            return generateVillagerRewards(villager, level, player);
        }

        List<ItemStack> result = new ArrayList<>();
        ResourceLocation entityKey = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());
        RewardEntry entityEntry = entityRewards.get(entityKey);
        if (entityEntry == null) {
            BeggarsMod.LOGGER.warn("未找到实体 {} 的配置，使用保底", entityKey);
            return getFallbackRewards(player);
        }

        int count = 2 + player.getRandom().nextInt(3);
        result.addAll(pickRandomItems(entityEntry, count, player));

        if (player.getRandom().nextFloat() < 0.6) {
            BlockPos pos = target.blockPosition();
            ResourceKey<Biome> biomeKey = level.getBiome(pos).unwrapKey().orElse(null);
            if (biomeKey != null) {
                RewardEntry biomeEntry = biomeRewards.get(biomeKey.location());
                if (biomeEntry != null) {
                    result.addAll(pickRandomItems(biomeEntry, 1 + player.getRandom().nextInt(2), player));
                }
            }
        }

        if (level.dimension() == net.minecraft.world.level.Level.NETHER) {
            ItemStack goldNugget = new ItemStack(Items.GOLD_NUGGET);
            int nuggetCount = 2 + player.getRandom().nextInt(4);
            nuggetCount = Math.min(nuggetCount, goldNugget.getMaxStackSize());
            goldNugget.setCount(nuggetCount);
            result.add(goldNugget);

            ItemStack quartz = new ItemStack(Items.QUARTZ);
            int quartzCount = 1 + player.getRandom().nextInt(3);
            quartzCount = Math.min(quartzCount, quartz.getMaxStackSize());
            quartz.setCount(quartzCount);
            result.add(quartz);
        } else if (level.dimension() == net.minecraft.world.level.Level.END) {
            ItemStack pearl = new ItemStack(Items.ENDER_PEARL);
            int pearlCount = 1 + player.getRandom().nextInt(3);
            pearlCount = Math.min(pearlCount, pearl.getMaxStackSize());
            pearl.setCount(pearlCount);
            result.add(pearl);

            ItemStack chorus = new ItemStack(Items.CHORUS_FRUIT);
            int chorusCount = 2 + player.getRandom().nextInt(4);
            chorusCount = Math.min(chorusCount, chorus.getMaxStackSize());
            chorus.setCount(chorusCount);
            result.add(chorus);
        }

        adjustTotal(result, player);

        // 限制所有物品的堆叠数
        for (ItemStack stack : result) {
            if (stack.getCount() > stack.getMaxStackSize()) {
                stack.setCount(stack.getMaxStackSize());
            }
        }
        return result;
    }

    // ========== 村民职业奖励（优化，不再给过多工具） ==========
    private static List<ItemStack> generateVillagerRewards(Villager villager, ServerLevel level, Player player) {
        VillagerProfession profession = villager.getVillagerData().getProfession();
        List<ItemStack> result = new ArrayList<>();

        Map<VillagerProfession, List<ItemEntry>> professionRewards = new HashMap<>();

        // 农民
        professionRewards.put(VillagerProfession.FARMER, Arrays.asList(
                new ItemEntry("minecraft:wheat", 4, 8),
                new ItemEntry("minecraft:carrot", 3, 6),
                new ItemEntry("minecraft:potato", 3, 6),
                new ItemEntry("minecraft:bread", 2, 5),
                new ItemEntry("minecraft:melon_slice", 2, 5),
                new ItemEntry("minecraft:pumpkin", 1, 2)
        ));
        // 渔夫
        professionRewards.put(VillagerProfession.FISHERMAN, Arrays.asList(
                new ItemEntry("minecraft:cod", 3, 6),
                new ItemEntry("minecraft:salmon", 2, 5),
                new ItemEntry("minecraft:tropical_fish", 1, 3),
                new ItemEntry("minecraft:pufferfish", 1, 2),
                new ItemEntry("minecraft:nautilus_shell", 1, 1)
        ));
        // 牧羊人
        professionRewards.put(VillagerProfession.SHEPHERD, Arrays.asList(
                new ItemEntry("minecraft:white_wool", 3, 6),
                new ItemEntry("minecraft:black_wool", 2, 4),
                new ItemEntry("minecraft:brown_wool", 2, 4)
        ));
        // 制箭师
        professionRewards.put(VillagerProfession.FLETCHER, Arrays.asList(
                new ItemEntry("minecraft:stick", 4, 8),
                new ItemEntry("minecraft:feather", 3, 6),
                new ItemEntry("minecraft:arrow", 5, 10)
        ));
        // 牧师
        professionRewards.put(VillagerProfession.CLERIC, Arrays.asList(
                new ItemEntry("minecraft:redstone", 2, 5),
                new ItemEntry("minecraft:glowstone_dust", 2, 5),
                new ItemEntry("minecraft:ender_pearl", 1, 2),
                new ItemEntry("minecraft:experience_bottle", 1, 2)
        ));
        // 武器匠（减少铁锭和钻石的数量，不再给铁剑等工具）
        professionRewards.put(VillagerProfession.WEAPONSMITH, Arrays.asList(
                new ItemEntry("minecraft:iron_ingot", 2, 4),
                new ItemEntry("minecraft:diamond", 1, 1),
                new ItemEntry("minecraft:obsidian", 1, 2)
        ));
        // 工具匠（减少铁锭，不再给工具）
        professionRewards.put(VillagerProfession.TOOLSMITH, Arrays.asList(
                new ItemEntry("minecraft:iron_ingot", 2, 4),
                new ItemEntry("minecraft:diamond", 1, 1)
        ));
        // 盔甲匠（减少铁锭，不再给盔甲）
        professionRewards.put(VillagerProfession.ARMORER, Arrays.asList(
                new ItemEntry("minecraft:iron_ingot", 2, 4),
                new ItemEntry("minecraft:diamond", 1, 1)
        ));
        // 图书管理员
        professionRewards.put(VillagerProfession.LIBRARIAN, Arrays.asList(
                new ItemEntry("minecraft:paper", 3, 6),
                new ItemEntry("minecraft:book", 2, 4),
                new ItemEntry("minecraft:bookshelf", 1, 2),
                new ItemEntry("minecraft:enchanted_book", 1, 1)
        ));
        // 制图师
        professionRewards.put(VillagerProfession.CARTOGRAPHER, Arrays.asList(
                new ItemEntry("minecraft:paper", 3, 6),
                new ItemEntry("minecraft:compass", 1, 2),
                new ItemEntry("minecraft:map", 1, 2)
        ));

        if (profession == VillagerProfession.NONE) {
            // 无职业村民：面包 + 普通作物
            result.add(new ItemStack(Items.BREAD, 3 + player.getRandom().nextInt(3)));
            List<ItemEntry> common = Arrays.asList(
                    new ItemEntry("minecraft:wheat", 2, 4),
                    new ItemEntry("minecraft:carrot", 2, 4),
                    new ItemEntry("minecraft:potato", 2, 4),
                    new ItemEntry("minecraft:apple", 2, 4)
            );
            int count = 1 + player.getRandom().nextInt(2);
            Collections.shuffle(common, new Random(player.getRandom().nextLong()));
            for (int i = 0; i < Math.min(count, common.size()); i++) {
                ItemEntry e = common.get(i);
                int amount = e.minAmount + player.getRandom().nextInt(e.maxAmount - e.minAmount + 1);
                result.add(new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(e.itemId)), amount));
            }
            // 限制堆叠并返回
            for (ItemStack stack : result) {
                if (stack.getCount() > stack.getMaxStackSize()) {
                    stack.setCount(stack.getMaxStackSize());
                }
            }
            return result;
        }

        List<ItemEntry> entries = professionRewards.get(profession);
        if (entries == null) {
            result.add(new ItemStack(Items.BREAD, 3));
            return result;
        }

        int pickCount = 2 + player.getRandom().nextInt(3);
        List<ItemEntry> shuffled = new ArrayList<>(entries);
        Collections.shuffle(shuffled, new Random(player.getRandom().nextLong()));
        for (int i = 0; i < Math.min(pickCount, shuffled.size()); i++) {
            ItemEntry e = shuffled.get(i);
            int amount = e.minAmount + player.getRandom().nextInt(e.maxAmount - e.minAmount + 1);
            result.add(new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(e.itemId)), amount));
        }

        // 有概率获得额外稀有物品（不是钻石，而是经验瓶等）
        if (player.getRandom().nextFloat() < 0.2) {
            List<ItemEntry> rare = Arrays.asList(
                    new ItemEntry("minecraft:emerald", 1, 2),
                    new ItemEntry("minecraft:enchanted_book", 1, 1)
            );
            ItemEntry e = rare.get(player.getRandom().nextInt(rare.size()));
            int amount = e.minAmount + player.getRandom().nextInt(e.maxAmount - e.minAmount + 1);
            result.add(new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(e.itemId)), amount));
        }

        adjustTotal(result, player);

        // 限制堆叠
        for (ItemStack stack : result) {
            if (stack.getCount() > stack.getMaxStackSize()) {
                stack.setCount(stack.getMaxStackSize());
            }
        }
        return result;
    }

    // ========== 辅助方法 ==========
    private static List<ItemStack> getFallbackRewards(Player player) {
        List<ItemStack> result = new ArrayList<>();
        result.add(new ItemStack(Items.BREAD, 5));
        result.add(new ItemStack(Items.APPLE, 3));
        if (!allVanillaItems.isEmpty()) {
            List<ItemStack> pool = new ArrayList<>(allVanillaItems);
            Collections.shuffle(pool, new Random(player.getRandom().nextLong()));
            int count = Math.min(5, pool.size());
            for (int i = 0; i < count; i++) {
                ItemStack stack = pool.get(i).copy();
                int amount = 1 + player.getRandom().nextInt(4);
                int maxStack = stack.getMaxStackSize();
                amount = Math.min(amount, maxStack);
                stack.setCount(amount);
                result.add(stack);
            }
        }
        return result;
    }

    private static List<ItemStack> pickRandomItems(RewardEntry entry, int count, Player player) {
        List<ItemStack> picked = new ArrayList<>();
        if (entry == null || entry.items.isEmpty()) return picked;
        List<ItemEntry> candidates = new ArrayList<>(entry.items);
        Collections.shuffle(candidates, new Random(player.getRandom().nextLong()));
        int toPick = Math.min(count, candidates.size());
        for (int i = 0; i < toPick; i++) {
            ItemEntry itemEntry = candidates.get(i);
            int amount = itemEntry.minAmount + player.getRandom().nextInt(itemEntry.maxAmount - itemEntry.minAmount + 1);
            ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(itemEntry.itemId)));
            int maxStack = stack.getMaxStackSize();
            amount = Math.min(amount, maxStack);
            stack.setCount(amount);
            picked.add(stack);
        }
        return picked;
    }

    private static void adjustTotal(List<ItemStack> stacks, Player player) {
        int min = Config.COMMON.minTotal.get();
        int max = Config.COMMON.maxTotal.get();
        int total = stacks.stream().mapToInt(ItemStack::getCount).sum();
        if (total < min) {
            int diff = min - total;
            while (diff > 0) {
                for (ItemStack stack : stacks) {
                    if (diff <= 0) break;
                    int maxStack = stack.getMaxStackSize();
                    if (stack.getCount() < maxStack) {
                        stack.setCount(stack.getCount() + 1);
                        diff--;
                    }
                }
                // 如果所有物品都满了，退出循环
                if (stacks.stream().allMatch(s -> s.getCount() >= s.getMaxStackSize())) break;
            }
        } else if (total > max) {
            int diff = total - max;
            while (diff > 0) {
                for (int i = stacks.size()-1; i >= 0; i--) {
                    ItemStack stack = stacks.get(i);
                    if (diff <= 0) break;
                    if (stack.getCount() > 1) {
                        stack.setCount(stack.getCount() - 1);
                        diff--;
                    } else {
                        stacks.remove(i);
                        diff--;
                    }
                }
                if (stacks.isEmpty()) break;
            }
        }
    }

    public static class RewardEntry {
        public List<ItemEntry> items;
        public RewardEntry(List<ItemEntry> items) { this.items = items; }
    }

    public static class ItemEntry {
        public String itemId;
        public int minAmount, maxAmount;
        public ItemEntry(String id, int min, int max) {
            this.itemId = id;
            this.minAmount = min;
            this.maxAmount = max;
        }
    }
}