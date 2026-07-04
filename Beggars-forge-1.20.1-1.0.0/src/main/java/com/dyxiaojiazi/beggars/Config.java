package com.dyxiaojiazi.beggars;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class Config {
    public static final CommonConfig COMMON;
    public static final ForgeConfigSpec SPEC;

    static {
        final Pair<CommonConfig, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(CommonConfig::new);
        COMMON = specPair.getLeft();
        SPEC = specPair.getRight();
    }

    public static class CommonConfig {
        public final ForgeConfigSpec.IntValue chargeTime;
        public final ForgeConfigSpec.IntValue minCooldown;
        public final ForgeConfigSpec.IntValue maxCooldown;
        public final ForgeConfigSpec.IntValue minTotal;
        public final ForgeConfigSpec.IntValue maxTotal;
        public final ForgeConfigSpec.DoubleValue randomReplaceChance;
        public final ForgeConfigSpec.IntValue replaceMinCount;
        public final ForgeConfigSpec.IntValue replaceMaxCount;
        public final ForgeConfigSpec.IntValue regenDuration;

        CommonConfig(ForgeConfigSpec.Builder builder) {
            builder.push("general");
            chargeTime = builder.comment("蓄力时长 (tick)").defineInRange("chargeTime", 40, 1, 200);
            minCooldown = builder.comment("生物冷却最短时间 (tick)").defineInRange("minCooldown", 12000, 0, Integer.MAX_VALUE);
            maxCooldown = builder.comment("生物冷却最长时间 (tick)").defineInRange("maxCooldown", 18000, 0, Integer.MAX_VALUE);
            minTotal = builder.comment("奖励总量下限").defineInRange("minTotal", 10, 1, 64);
            maxTotal = builder.comment("奖励总量上限").defineInRange("maxTotal", 30, 1, 64);
            randomReplaceChance = builder.comment("随机替换概率 (0-1)").defineInRange("randomReplaceChance", 0.5, 0, 1);
            replaceMinCount = builder.comment("替换后新物品最小数量").defineInRange("replaceMinCount", 2, 1, 64);
            replaceMaxCount = builder.comment("替换后新物品最大数量").defineInRange("replaceMaxCount", 5, 1, 64);
            regenDuration = builder.comment("生命恢复效果持续时间 (tick)").defineInRange("regenDuration", 100, 0, 1000);
            builder.pop();
        }
    }
}