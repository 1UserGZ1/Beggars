package com.dyxiaojiazi.beggars.effects;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class GenerousEffect extends MobEffect {
    public GenerousEffect() {
        super(MobEffectCategory.NEUTRAL, 0xFFD700); // 金色
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        // 无实际效果，仅作为标记
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return false; // 不每tick执行
    }
}