package com.dyxiaojiazi.beggars.effects;

import com.dyxiaojiazi.beggars.BeggarsMod;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, BeggarsMod.MODID);

    public static final RegistryObject<MobEffect> GENEROUS = EFFECTS.register("generous",
            GenerousEffect::new);
}